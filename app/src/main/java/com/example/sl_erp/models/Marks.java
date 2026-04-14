package com.example.sl_erp.models;

public class Marks {
    private int markId;
    private int studentId;
    private int subject1;
    private int subject2;
    private int subject3;
    private int subject4;
    private int subject5;
    private int attendance;
    private int total;
    private double average;
    private String grade;
    private String resultStatus; // "PASS" or "FAIL"
    private String remarks;

    public Marks() {}

    public Marks(int studentId, int subject1, int subject2, int subject3,
                 int subject4, int subject5, int attendance, String remarks) {
        this.studentId = studentId;
        this.subject1 = subject1;
        this.subject2 = subject2;
        this.subject3 = subject3;
        this.subject4 = subject4;
        this.subject5 = subject5;
        this.attendance = attendance;
        this.remarks = remarks;
        calculateResults();
    }

    public void calculateResults() {
        this.total = subject1 + subject2 + subject3 + subject4 + subject5;
        this.average = total / 5.0;
        this.grade = calculateGrade(this.average);
        this.resultStatus = calculateResultStatus();
    }

    private String calculateGrade(double avg) {
        if (avg >= 90) return "A+";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B";
        if (avg >= 60) return "C";
        if (avg >= 50) return "D";
        return "F";
    }

    private String calculateResultStatus() {
        // Pass if all subjects >= 50 and attendance >= 75
        if (subject1 >= 50 && subject2 >= 50 && subject3 >= 50 &&
                subject4 >= 50 && subject5 >= 50 && attendance >= 75) {
            return "PASS";
        }
        return "FAIL";
    }

    // Getters
    public int getMarkId() { return markId; }
    public int getStudentId() { return studentId; }
    public int getSubject1() { return subject1; }
    public int getSubject2() { return subject2; }
    public int getSubject3() { return subject3; }
    public int getSubject4() { return subject4; }
    public int getSubject5() { return subject5; }
    public int getAttendance() { return attendance; }
    public int getTotal() { return total; }
    public double getAverage() { return average; }
    public String getGrade() { return grade; }
    public String getResultStatus() { return resultStatus; }
    public String getRemarks() { return remarks; }

    // Setters
    public void setMarkId(int markId) { this.markId = markId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public void setSubject1(int subject1) { this.subject1 = subject1; }
    public void setSubject2(int subject2) { this.subject2 = subject2; }
    public void setSubject3(int subject3) { this.subject3 = subject3; }
    public void setSubject4(int subject4) { this.subject4 = subject4; }
    public void setSubject5(int subject5) { this.subject5 = subject5; }
    public void setAttendance(int attendance) { this.attendance = attendance; }
    public void setTotal(int total) { this.total = total; }
    public void setAverage(double average) { this.average = average; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setResultStatus(String resultStatus) { this.resultStatus = resultStatus; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
