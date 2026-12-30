package com.abegyi.Letter_Allocation.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class ReferenceCounter {
    @Id
    private String type;
    private int lastNumber;

    protected ReferenceCounter() {}
    public ReferenceCounter(String type) { this.type = type; }

    public int next() { return ++lastNumber; }
}