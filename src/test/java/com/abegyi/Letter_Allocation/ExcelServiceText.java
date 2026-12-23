package com.abegyi.Letter_Allocation;

import com.abegyi.Letter_Allocation.service.ExcelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:excel")
class ExcelServiceTest {

    @Autowired
    private ExcelService excelService;

    @Test
    void importsSampleSheet() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", Files.readAllBytes(Path.of("sample_people.xlsx")));

        System.out.println(excelService.importPeople(file));
        Files.write(Path.of("test-export.xlsx"), excelService.exportPeople());
    }
}