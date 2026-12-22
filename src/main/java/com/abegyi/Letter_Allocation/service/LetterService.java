package com.abegyi.Letter_Allocation.service;

import com.abegyi.Letter_Allocation.entity.Letter;
import com.abegyi.Letter_Allocation.entity.Person;
import com.abegyi.Letter_Allocation.enums.LetterType;
import com.abegyi.Letter_Allocation.repository.LetterRepository;
import com.abegyi.Letter_Allocation.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

import com.deepoove.poi.XWPFTemplate;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class LetterService {
    private final LetterRepository letterRepository;
    private final PersonRepository personRepository;

    public LetterService(LetterRepository letterRepository, PersonRepository personRepository){
        this.letterRepository = letterRepository;
        this.personRepository = personRepository;
    }

    private String getTemplatePath(LetterType type){
       return switch (type){
            case Allocation -> "templates/ALLOCATION.docx";
           case Acknowledgement -> null;
        };
    }

    private Map<String, Object> buildData(Person person){
        Map<String, Object> data = new HashMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.UK);
        String today = LocalDate.now().format(formatter);

        String fullName = person.getFirstName() + " " +person.getLastName();

        String address = person.getContactAddress() == null ? "" : person.getContactAddress();

        data.put("letterDate", today);
        data.put("fullName", fullName);
        data.put("contactAddress", address);
        data.put("houseNumber", person.getHouseNumberAllocated());

        return data;
    }

    private String buildFileName(Person person, LetterType type){
        return type.name().toLowerCase()+ "-" + person.getFirstName() + "-" + person.getLastName() + ".docx";
    }

    private byte[] fillTemplate(String templatePath, Map<String, Object> data) throws IOException {
        // holds the finished letter in memory
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        // open the template; it closes itself after the block
        try (XWPFTemplate template = XWPFTemplate.compile(templatePath)) {
            template.render(data);      // swap the tags for the values
            template.write(output);     // write the result into memory
        }

        return output.toByteArray();
    }

    public byte[] generateLetter(Integer personId, LetterType type) throws IOException {
        // 1. find the person
        Person exist = personRepository.findById(personId)
                .orElseThrow(() -> new IllegalArgumentException("Person not found"));

        // 2 and 3. keep the results in variables
        String templatePath = getTemplatePath(type);
        Map<String, Object> data = buildData(exist);

        // 4. fill the template
        byte[] content = fillTemplate(templatePath, data);

        // 5. describe the letter being issued
        Letter letter = new Letter();
        letter.setPerson(exist);
        letter.setLetterType(type);
        letter.setFileName(buildFileName(exist, type));
        letter.setFileContent(content);

        // 6. save it
        letterRepository.save(letter);

        // 7. return the file
        return content;
    }
}
