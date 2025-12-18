package com.holsync.notification.event;

public class StudentPlacedEvent {
    private Integer studentId;
    private String email;

    // 1. Empty Constructor (Zaroori hai JSON ke liye)
    public StudentPlacedEvent() {}

    // 2. All Args Constructor
    public StudentPlacedEvent(Integer studentId, String email) {
        this.studentId = studentId;
        this.email = email;
    }

    // 3. Getters (Inke bina error aayega)
    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // 4. ToString (Logs dekhne ke liye)
    @Override
    public String toString() {
        return "StudentPlacedEvent{studentId=" + studentId + ", email='" + email + "'}";
    }
}