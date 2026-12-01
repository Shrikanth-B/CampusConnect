package com.campusconnect.model;

public class Organizer extends User {
    private String clubName;

    public Organizer(String userId, String name, String email, String password, String clubName) {
        super(userId, name, email, password);
        this.clubName = clubName;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }
}
