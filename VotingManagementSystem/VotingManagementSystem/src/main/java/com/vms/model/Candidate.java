package com.vms.model;

public class Candidate {
    private int candidateId;
    private int electionId;
    private String fullName;
    private String party;
    private String symbol;
    private String bio;
    private String photoPath;
    private int voteCount;

    public Candidate() {}

    public Candidate(int electionId, String fullName, String party, String symbol, String bio) {
        this.electionId = electionId;
        this.fullName = fullName;
        this.party = party;
        this.symbol = symbol;
        this.bio = bio;
        this.voteCount = 0;
    }

    public int getCandidateId()                   { return candidateId; }
    public void setCandidateId(int candidateId)   { this.candidateId = candidateId; }
    public int getElectionId()                    { return electionId; }
    public void setElectionId(int electionId)     { this.electionId = electionId; }
    public String getFullName()                   { return fullName; }
    public void setFullName(String fullName)      { this.fullName = fullName; }
    public String getParty()                      { return party; }
    public void setParty(String party)            { this.party = party; }
    public String getSymbol()                     { return symbol; }
    public void setSymbol(String symbol)          { this.symbol = symbol; }
    public String getBio()                        { return bio; }
    public void setBio(String bio)                { this.bio = bio; }
    public String getPhotoPath()                  { return photoPath; }
    public void setPhotoPath(String photoPath)    { this.photoPath = photoPath; }
    public int getVoteCount()                     { return voteCount; }
    public void setVoteCount(int voteCount)       { this.voteCount = voteCount; }

    @Override
    public String toString() { return fullName + " - " + party; }
}
