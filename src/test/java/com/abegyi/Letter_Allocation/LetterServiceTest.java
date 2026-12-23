package com.abegyi.Letter_Allocation;

import com.abegyi.Letter_Allocation.entity.Letter;
import com.abegyi.Letter_Allocation.entity.Person;
import com.abegyi.Letter_Allocation.enums.Gender;
import com.abegyi.Letter_Allocation.enums.LetterType;
import com.abegyi.Letter_Allocation.service.LetterService;
import com.abegyi.Letter_Allocation.service.PersonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

// uses a temporary database, so your real one isn't touched
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test")
class LetterServiceTest {

    @Autowired
    private PersonService personService;

    @Autowired
    private LetterService letterService;

    @Test
    void generatesAllocationLetter() throws Exception {
        Person person = new Person("Auta", "Awyetu", "08000000000",
                "sample@example.com", "Old government house, Rayfield", Gender.Female, "Niger", 2, "45B", null, 1,
                new BigDecimal("2550750.50"), new BigDecimal("50"), null, "Foundation");
        Person saved = personService.createPerson(person);

        Letter letter = letterService.generateLetter(saved.getPersonId(), LetterType.Acknowledgement);

        Files.write(Path.of("test-letter.docx"), letter.getFileContent());
    }
}