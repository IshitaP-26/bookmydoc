package com.bookmydoc.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "patients")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String phone;
    private String email;

    protected Patient() {
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}