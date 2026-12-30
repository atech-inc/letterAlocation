package com.abegyi.Letter_Allocation.entity;

import com.abegyi.Letter_Allocation.enums.LetterType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Entity
public class Letter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer letterId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "personId")
    private Person person;

    @Enumerated(EnumType.STRING)
    private LetterType letterType;

    @Column(updatable = false)
    @CreationTimestamp
    private LocalDate createdAt;

    @NotBlank
    private String fileName;

    @Lob
    @Column(length = 16777215)
    private byte[] fileContent;


    private String referenceType;
    private String referenceCode;

    public Letter(){}

    public Letter(Person person, LetterType letterType, String fileName, byte[] fileContent, String referenceType, String referenceCode) {
        this.person = person;
        this.letterType = letterType;
        this.fileName = fileName;
        this.fileContent = fileContent;
        this.referenceType = referenceType;
        this.referenceCode = referenceCode;
    }

    public Integer getLetterId() {
        return letterId;
    }

    public void setLetterId(Integer letterId) {
        this.letterId = letterId;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public LetterType getLetterType() {
        return letterType;
    }

    public void setLetterType(LetterType letterType) {
        this.letterType = letterType;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public byte[] getFileContent() {
        return fileContent;
    }

    public void setFileContent(byte[] fileContent) {
        this.fileContent = fileContent;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }
}
