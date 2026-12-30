package com.abegyi.Letter_Allocation.service;

import com.abegyi.Letter_Allocation.entity.Letter;
import com.abegyi.Letter_Allocation.entity.Person;
import com.abegyi.Letter_Allocation.entity.ReferenceCounter;
import com.abegyi.Letter_Allocation.enums.Gender;
import com.abegyi.Letter_Allocation.enums.LetterType;
import com.abegyi.Letter_Allocation.repository.LetterRepository;
import com.abegyi.Letter_Allocation.repository.PersonRepository;
import com.abegyi.Letter_Allocation.repository.ReferenceCounterRepository;
import com.deepoove.poi.XWPFTemplate;
import com.ibm.icu.text.RuleBasedNumberFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class LetterService {
    private final LetterRepository letterRepository;
    private final PersonRepository personRepository;
    private final ReferenceCounterRepository counterRepository;

    public LetterService(LetterRepository letterRepository,
                         PersonRepository personRepository,
                         ReferenceCounterRepository counterRepository) {
        this.letterRepository = letterRepository;
        this.personRepository = personRepository;
        this.counterRepository = counterRepository;
    }

    ///// ======= GENERATE AND SAVE A LETTER ======= /////
    @Transactional(rollbackFor = Exception.class)
    public Letter generateLetter(Integer personId, LetterType type) throws IOException {
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new IllegalArgumentException("Person not found"));

        String refType = referenceType(person);
        String reference = referenceFor(person, type, refType);

        Map<String, Object> data = buildData(person);
        data.put("reference", reference);

        byte[] content = fillTemplate(getTemplatePath(type), data);

        Letter letter = new Letter();
        letter.setPerson(person);
        letter.setLetterType(type);
        letter.setFileName(buildFileName(person, type));
        letter.setFileContent(content);
        letter.setReferenceType(refType);
        letter.setReferenceCode(reference);

        return letterRepository.save(letter);
    }

    ///// ======= TEMPLATE FOR EACH LETTER ======= /////
    private String getTemplatePath(LetterType type) {
        return switch (type) {
            case Allocation -> "templates/ALLOCATION.docx";
            case Acknowledgement -> "templates/ACKNOWLEDGMENT.docx";
        };
    }

    ///// ======= VALUES FOR THE TAGS ======= /////
    private Map<String, Object> buildData(Person person) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.UK);

        String salutation;
        if (person.getGender() == Gender.Male) {
            salutation = "Sir";
        } else if (person.getGender() == Gender.Female) {
            salutation = "Ma";
        } else {
            salutation = "Sir/Ma";
        }

        Map<String, Object> data = new HashMap<>();
        data.put("letterDate", LocalDate.now().format(formatter));
        data.put("fullName", person.getFirstName() + " " + person.getLastName());
        data.put("salutation", salutation);
        data.put("contactAddress", person.getContactAddress() == null ? "" : person.getContactAddress());
        data.put("state", person.getState() == null ? "" : person.getState());
        data.put("houseNumber", person.getHouseNumberAllocated());
        data.put("fullAmount", person.getFullAmount() == null
                ? ""
                : new DecimalFormat("#,##0.00").format(person.getFullAmount()));
        data.put("amountInWords", amountInWords(person.getFullAmount()));
        return data;
    }

    ///// ======= LAND, BUILDING OR FORMWORK ======= /////
    private String referenceType(Person person) {
        if (person.getReferenceType() == null || person.getReferenceType().isBlank()) {
            throw new IllegalArgumentException("Choose a reference (Land, Building or Formwork) first");
        }
        return person.getReferenceType().toUpperCase();
    }

    ///// ======= REFERENCE NUMBER ======= /////
    private String referenceFor(Person person, LetterType letterType, String refType) {
        // reprint: reuse the reference already given
        return letterRepository
                .findFirstByPersonPersonIdAndLetterTypeAndReferenceType(
                        person.getPersonId(), letterType, refType)
                .map(Letter::getReferenceCode)
                .orElseGet(() -> newReference(letterType, refType));
    }

    private String newReference(LetterType letterType, String refType) {
        String key = letterType.name() + "_" + refType;   // one counter each
        ReferenceCounter counter = counterRepository.findById(key)
                .orElseGet(() -> new ReferenceCounter(key));
        int number = counter.next();
        counterRepository.save(counter);

        String prefix = switch (letterType) {
            case Allocation -> "AB/OFFER/ALTN";
            case Acknowledgement -> "AB/PAYMENT/ACKN";
        };
        return String.format("%s/%03d/%s/%d", prefix, number, refType, LocalDate.now().getYear());
    }

    ///// ======= FILE NAME ======= /////
    private String buildFileName(Person person, LetterType type) {
        return type.name().toLowerCase() + "-" + person.getFirstName() + "-" + person.getLastName() + ".docx";
    }

    ///// ======= FILL THE WORD TEMPLATE ======= /////
    private byte[] fillTemplate(String templatePath, Map<String, Object> data) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (XWPFTemplate template = XWPFTemplate.compile(templatePath)) {
            template.render(data);
            template.write(output);
        }
        return output.toByteArray();
    }

    ///// ======= AMOUNT IN WORDS ======= /////
    private String amountInWords(BigDecimal amount) {
        if (amount == null) {
            return "";
        }

        RuleBasedNumberFormat words =
                new RuleBasedNumberFormat(Locale.UK, RuleBasedNumberFormat.SPELLOUT);
        String rule = "%spellout-numbering-verbose";

        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_UP);
        long naira = rounded.longValue();
        int kobo = rounded.remainder(BigDecimal.ONE).movePointRight(2).intValue();

        String result = words.format(naira, rule) + " naira";
        if (kobo > 0) {
            result += ", " + words.format(kobo, rule) + " kobo";
        }
        result += " only";

        return Character.toUpperCase(result.charAt(0)) + result.substring(1);
    }
}