package com.abegyi.Letter_Allocation.service;

import com.abegyi.Letter_Allocation.entity.Person;
import com.abegyi.Letter_Allocation.enums.Gender;
import com.abegyi.Letter_Allocation.enums.Verification;
import com.abegyi.Letter_Allocation.repository.PersonRepository;
import jakarta.validation.Validator;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ExcelService {
    private static final List<String> HEADINGS = List.of(
            "full name", "phone number", "house type", "house number allocation","state",
            "approved number", "emails", "contact address", "full amount",
            "amount paid", "verified status", "level of work", "old allocation", "sex", "reference");

    private final PersonRepository personRepository;
    private final Validator validator;
    private final DataFormatter formatter = new DataFormatter();

    public ExcelService(PersonRepository personRepository, Validator validator) {
        this.personRepository = personRepository;
        this.validator = validator;
    }

    public record ImportResult(int added, int updated, List<String> problems) {}

    public ImportResult importPeople(MultipartFile file) throws IOException {
        int added = 0;
        int updated = 0;
        List<String> problems = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Map<String, Integer> columns = findColumns(sheet.getRow(0));

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (isEmpty(row)) {
                    continue;
                }
                try {
                    Person person = rowToPerson(row, columns);
                    if (!seen.add(person.getApprovedNumber())) {
                        throw new IllegalArgumentException("Approved number appears twice in the file");
                    }

                    Optional<Person> existing =
                            personRepository.findByApprovedNumber(person.getApprovedNumber());
                    existing.ifPresent(p -> person.setPersonId(p.getPersonId()));
                    check(person);
                    personRepository.save(person);

                    if (existing.isPresent()) {
                        updated++;
                    } else {
                        added++;
                    }
                } catch (IllegalArgumentException e) {
                    problems.add("Row " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
        return new ImportResult(added, updated, problems);
    }

    public byte[] exportPeople() throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("People");

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADINGS.size(); i++) {
                header.createCell(i).setCellValue(HEADINGS.get(i));
            }

            int rowNumber = 1;
            for (Person p : personRepository.findAll()) {
                // same order as HEADINGS
                Object[] values = {
                        p.getFirstName() + " " + p.getLastName(), p.getPhoneNumber(),
                        p.getHouseType(), p.getHouseNumberAllocated(), p.getState(), p.getApprovedNumber(),
                        p.getEmail(), p.getContactAddress(), p.getFullAmount(), p.getAmountPaid(),
                        p.getVerification() == Verification.Verified ? "Verified" : "Not verified",
                        p.getLevelOfWork(), p.getOldAllocatedNumber(), p.getGender(), p.getReferenceType()
                };

                Row row = sheet.createRow(rowNumber++);
                for (int i = 0; i < values.length; i++) {
                    if (values[i] instanceof Number number) {
                        row.createCell(i).setCellValue(number.doubleValue());
                    } else if (values[i] != null) {
                        row.createCell(i).setCellValue(values[i].toString());
                    }
                }
            }

            workbook.write(output);
            return output.toByteArray();
        }
    }

    private Map<String, Integer> findColumns(Row header) {
        if (header == null) {
            throw new IllegalArgumentException("The first row must contain the headings");
        }
        Map<String, Integer> columns = new HashMap<>();
        for (Cell cell : header) {
            String name = formatter.formatCellValue(cell)
                    .trim().toLowerCase().replaceAll("\\s+", " ");
            columns.put(name, cell.getColumnIndex());
        }
        List<String> missing = HEADINGS.stream()
                .filter(h -> !columns.containsKey(h)).toList();
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Missing columns: " + String.join(", ", missing));
        }
        return columns;
    }

    private Person rowToPerson(Row row, Map<String, Integer> columns) {
        Person p = new Person();

        String[] name = readCell(row, columns.get("full name")).split("\\s+", 2);
        p.setFirstName(name[0]);
        p.setLastName(name.length > 1 ? name[1] : "");

        String phone = readCell(row, columns.get("phone number"));
        if (phone.matches("[789]\\d{9}")) {
            phone = "0" + phone;   // Excel dropped the leading zero
        }
        p.setPhoneNumber(phone);

        String houseType = readCell(row, columns.get("house type")).replaceAll("\\D", "");
        p.setHouseType(houseType.isEmpty() ? null : toNumber(houseType, "house type"));

        p.setHouseNumberAllocated(readCell(row, columns.get("house number allocation")));
        p.setApprovedNumber(toNumber(readCell(row, columns.get("approved number")), "approved number"));
        p.setEmail(readCell(row, columns.get("emails")));
        p.setState(readCell(row, columns.get("state")));
        p.setContactAddress(readCell(row, columns.get("contact address")));
        p.setFullAmount(readAmount(row, columns.get("full amount")));
        p.setAmountPaid(readAmount(row, columns.get("amount paid")));
        p.setLevelOfWork(readCell(row, columns.get("level of work")));
        p.setOldAllocatedNumber(readCell(row, columns.get("old allocation")));

        String status = readCell(row, columns.get("verified status")).toLowerCase();
        p.setVerification(switch (status) {
            case "verified", "yes" -> Verification.Verified;
            case "not verified", "no", "" -> Verification.Not_verified;
            default -> throw new IllegalArgumentException("Unknown verified status: " + status);
        });

        String sex = readCell(row, columns.get("sex")).toLowerCase();
        p.setGender(switch (sex) {
            case "m", "male" -> Gender.Male;
            case "f", "female" -> Gender.Female;
            case "" -> null;
            default -> throw new IllegalArgumentException("Unknown sex: " + sex);
        });

        String reference = readCell(row, columns.get("reference")).toLowerCase();

// reference is blank: work it out from level of work
        if (reference.isEmpty()) {
            String work = readCell(row, columns.get("level of work")).toLowerCase();
            reference = switch (work) {
                case "land" -> "land";
                case "building", "roofing", "plastering" -> "building";   // examples only
                case "formwork" -> "formwork";
                default -> "";   // unknown: leave it for her to choose
            };
        }

        p.setReferenceType(switch (reference) {
            case "land" -> "Land";
            case "building" -> "Building";
            case "formwork" -> "Formwork";
            case "" -> null;
            default -> throw new IllegalArgumentException("Unknown reference: " + reference);
        });

        return p;
    }

    private String readCell(Row row, int column) {
        Cell cell = row.getCell(column);
        if (cell == null) {
            return "";
        }
        FormulaEvaluator evaluator = row.getSheet().getWorkbook()
                .getCreationHelper().createFormulaEvaluator();
        return formatter.formatCellValue(cell, evaluator).trim();
    }

    private BigDecimal readAmount(Row row, int column) {
        Cell cell = row.getCell(column);
        if (cell != null && cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String text = readCell(row, column).replaceAll("[^0-9.\\-]", "");
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Amount is missing or not a number");
        }
    }

    private Integer toNumber(String text, String field) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("The " + field + " is missing or not a whole number");
        }
    }

    private void check(Person p) {
        var errors = validator.validate(p);
        if (!errors.isEmpty()) {
            var first = errors.iterator().next();
            throw new IllegalArgumentException(first.getPropertyPath() + " " + first.getMessage());
        }
        if (p.getAmountPaid().compareTo(p.getFullAmount()) > 0) {
            throw new IllegalArgumentException("Amount paid is more than full amount");
        }
        boolean houseTaken = p.getPersonId() == null
                ? personRepository.existsByHouseNumberAllocated(p.getHouseNumberAllocated())
                : personRepository.existsByHouseNumberAllocatedAndPersonIdNot(
                p.getHouseNumberAllocated(), p.getPersonId());
        if (houseTaken) {
            throw new IllegalArgumentException("House number is already in use");
        }
    }

    private boolean isEmpty(Row row) {
        if (row == null) {
            return true;
        }
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell).isBlank()) {
                return false;
            }
        }
        return true;
    }
}