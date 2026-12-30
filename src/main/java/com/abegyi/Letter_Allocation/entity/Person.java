package com.abegyi.Letter_Allocation.entity;

import com.abegyi.Letter_Allocation.enums.Gender;
import com.abegyi.Letter_Allocation.enums.Verification;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer personId;

    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    @NotBlank
    private String phoneNumber;
    @Email
    private String email;
    private String contactAddress;

    private String state;
    @Enumerated(EnumType.STRING)
    private Gender gender;

    private Integer houseType;
    @Column(unique = true, nullable = false)
    private String houseNumberAllocated;
    private String oldAllocatedNumber;
    @Column(unique = true, nullable = false)
    private Integer approvedNumber;

    private BigDecimal fullAmount;
    private BigDecimal amountPaid;

    @Enumerated(EnumType.STRING)
    private Verification verification;
    private String levelOfWork;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "person")
    private List<Letter> letter;

    private String referenceType;

    public Person(){}

    public Person(String firstName, String lastName, String phoneNumber, String email, String contactAddress, Gender gender, String state, Integer houseType, String houseNumberAllocated, String oldAllocatedNumber, Integer approvedNumber, BigDecimal fullAmount, BigDecimal amountPaid,  Verification verification, String levelOfWork, String referenceType) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.contactAddress = contactAddress;
        this.gender = gender;
        this.state = state;
        this.houseType = houseType;
        this.houseNumberAllocated = houseNumberAllocated;
        this.oldAllocatedNumber = oldAllocatedNumber;
        this.approvedNumber = approvedNumber;
        this.fullAmount = fullAmount;
        this.amountPaid = amountPaid;
        this.verification = verification;
        this.levelOfWork = levelOfWork;
        this.referenceType = referenceType;
   }


    public Integer getPersonId() {
        return personId;
    }

    public void setPersonId(Integer personId) {
        this.personId = personId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContactAddress() {
        return contactAddress;
    }

    public void setContactAddress(String contactAddress) {
        this.contactAddress = contactAddress;
    }

    public Gender getGender(){
        return gender;
    }

    public void setGender(Gender gender){
        this.gender = gender;
    }

    public String getState(){
        return state;
    }

    public void setState(String state){
        this.state = state;
    }

    public Integer getHouseType() {
        return houseType;
    }

    public void setHouseType(Integer houseType) {
        this.houseType = houseType;
    }

    public String getHouseNumberAllocated() {
        return houseNumberAllocated;
    }

    public void setHouseNumberAllocated(String houseNumberAllocated) {
        this.houseNumberAllocated = houseNumberAllocated;
    }

    public String getOldAllocatedNumber() {
        return oldAllocatedNumber;
    }

    public void setOldAllocatedNumber(String oldAllocatedNumber) {
        this.oldAllocatedNumber = oldAllocatedNumber;
    }

    public Integer getApprovedNumber() {
        return approvedNumber;
    }

    public void setApprovedNumber(Integer approvedNumber) {
        this.approvedNumber = approvedNumber;
    }

    public BigDecimal getFullAmount() {
        return fullAmount;
    }

    public void setFullAmount(BigDecimal fullAmount) {
        this.fullAmount = fullAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public BigDecimal getBalance() {
        BigDecimal full = fullAmount == null ? BigDecimal.ZERO : fullAmount;
        BigDecimal paid = amountPaid == null ? BigDecimal.ZERO : amountPaid;
        return full.subtract(paid);
    }

    public Verification getVerification() {
        return verification;
    }

    public void setVerification(Verification verification) {
        this.verification = verification;
    }

    public String getLevelOfWork() {
        return levelOfWork;
    }

    public void setLevelOfWork(String levelOfWork) {
        this.levelOfWork = levelOfWork;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Letter> getLetter() {
        return letter;
    }

    public void setLetter(List<Letter> letter) {
        this.letter = letter;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }
}
