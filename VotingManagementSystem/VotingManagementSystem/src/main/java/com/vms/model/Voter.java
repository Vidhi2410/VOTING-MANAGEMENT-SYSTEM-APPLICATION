package com.vms.model;

import java.time.LocalDateTime;

public class Voter {
    private int voterId;
    private String voterCode;
    private String fullName;
    private String email;
    private String phone;
    private String dob;
    private String address;
    private boolean hasVoted;
    private LocalDateTime registeredAt;
    private boolean isActive;

    public Voter() {}

    public Voter(String voterCode, String fullName, String email, String phone, String dob, String address) {
        this.voterCode = voterCode;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.address = address;
        this.hasVoted = false;
        this.isActive = true;
    }

    // Getters and Setters
    public int getVoterId()                      { return voterId; }
    public void setVoterId(int voterId)          { this.voterId = voterId; }
    public String getVoterCode()                 { return voterCode; }
    public void setVoterCode(String voterCode)   { this.voterCode = voterCode; }
    public String getFullName()                  { return fullName; }
    public void setFullName(String fullName)     { this.fullName = fullName; }
    public String getEmail()                     { return email; }
    public void setEmail(String email)           { this.email = email; }
    public String getPhone()                     { return phone; }
    public void setPhone(String phone)           { this.phone = phone; }
    public String getDob()                       { return dob; }
    public void setDob(String dob)               { this.dob = dob; }
    public String getAddress()                   { return address; }
    public void setAddress(String address)       { this.address = address; }
    public boolean isHasVoted()                  { return hasVoted; }
    public void setHasVoted(boolean hasVoted)    { this.hasVoted = hasVoted; }
    public LocalDateTime getRegisteredAt()       { return registeredAt; }
    public void setRegisteredAt(LocalDateTime r) { this.registeredAt = r; }
    public boolean isActive()                    { return isActive; }
    public void setActive(boolean active)        { isActive = active; }

    @Override
    public String toString() {
        return String.format("Voter{id=%d, code='%s', name='%s', email='%s', hasVoted=%s}",
            voterId, voterCode, fullName, email, hasVoted);
    }
}
