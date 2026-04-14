package com.example.sl_erp.models;

public class Student {
    private int studentId;
    private String name;
    private String rollNumber;
    private String classSection;
    private int age;
    private String gender;
    private String contact;

    public Student() {}

    public Student(String name, String rollNumber, String classSection,
                   int age, String gender, String contact) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.classSection = classSection;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
    }

    public Student(int studentId, String name, String rollNumber, String classSection,
                   int age, String gender, String contact) {
        this.studentId = studentId;
        this.name = name;
        this.rollNumber = rollNumber;
        this.classSection = classSection;
        this.age = age;
        this.gender = gender;
        this.contact = contact;
    }

    // Getters
    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getClassSection() { return classSection; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getContact() { return contact; }

    // Setters
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setName(String name) { this.name = name; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setClassSection(String classSection) { this.classSection = classSection; }
    public void setAge(int age) { this.age = age; }
    public void setGender(String gender) { this.gender = gender; }
    public void setContact(String contact) { this.contact = contact; }
}
