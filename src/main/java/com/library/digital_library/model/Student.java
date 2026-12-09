package com.library.digital_library.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Student name is required.")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "USN is required.")
    @Pattern(regexp = "[A-Z0-9-]{5,20}", message = "Enter a valid USN.")
    @Column(nullable = false, unique = true)
    private String usn;

    @NotBlank(message = "Department is required.")
    @Column(nullable = false)
    private String department;

    public Student() {
    }

    public Student(String name, String usn, String department) {
        this.name = name;
        this.usn = usn;
        this.department = department;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUsn() { return usn; }
    public void setUsn(String usn) { this.usn = usn; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) {
        this.department = department;
    }
}