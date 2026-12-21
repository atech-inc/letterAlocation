package com.abegyi.Letter_Allocation;

import com.deepoove.poi.XWPFTemplate;
import java.io.IOException;
import java.util.Map;

public class LetterTest {
    public static void main(String[] args) throws IOException {
        Map<String, Object> data = Map.of(
                "letterDate", "21 December 2026",
                "name", "Sample Person 1",
                "allocationNumber", "AL-001"
        );

        try (XWPFTemplate template = XWPFTemplate.compile("templates/allocation.docx")) {
            template.render(data).writeToFile("test-letter.docx");
        }
        System.out.println(new java.io.File("test-letter.docx").getAbsolutePath());
    }
}