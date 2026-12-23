package com.abegyi.Letter_Allocation.controller;

import com.abegyi.Letter_Allocation.service.ExcelService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/excel")
public class ExcelController {
    private final ExcelService excelService;

    public ExcelController(ExcelService excelService) {
        this.excelService = excelService;
    }

    @GetMapping("/import")
    public String importPage() {
        return "excel/import";
    }

    @PostMapping("/import")
    public String importFile(@RequestParam("file") MultipartFile file, Model model) {
        if (file.isEmpty()) {
            model.addAttribute("error", "Choose an Excel file first");
            return "excel/import";
        }
        try {
            model.addAttribute("result", excelService.importPeople(file));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("error", "Could not read that file. Is it an .xlsx file?");
        }
        return "excel/import";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export() throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"people.xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelService.exportPeople());
    }
}