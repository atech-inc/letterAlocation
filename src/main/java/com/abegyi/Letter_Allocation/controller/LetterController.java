package com.abegyi.Letter_Allocation.controller;

import com.abegyi.Letter_Allocation.entity.Letter;
import com.abegyi.Letter_Allocation.enums.LetterType;
import com.abegyi.Letter_Allocation.service.LetterService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/letters")
public class LetterController {
    private final LetterService letterService;

    public LetterController(LetterService letterService){
        this.letterService = letterService;
    }

    @PostMapping("/{personId}/{type}")
    public ResponseEntity<byte[]> download(@PathVariable Integer personId,
                                           @PathVariable LetterType type) throws IOException {
        Letter letter = letterService.generateLetter(personId, type);

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(letter.getFileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(letter.getFileContent());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handle(IllegalArgumentException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", e.getMessage());
        return "redirect:/people";
    }
}