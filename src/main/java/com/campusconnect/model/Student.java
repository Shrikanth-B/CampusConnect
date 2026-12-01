package com.campusconnect.model;

public class Student extends User {
    private String usn;

    public Student(String userId, String name, String email, String password, String usn) {
        super(userId, name, email, password);
        this.usn = usn;
    }

    public String getUsn() {
        return usn;
    }

    public void setUsn(String usn) {
        this.usn = usn;
    }
}
