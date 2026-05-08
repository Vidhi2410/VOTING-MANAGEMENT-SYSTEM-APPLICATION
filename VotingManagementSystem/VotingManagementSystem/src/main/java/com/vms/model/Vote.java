package com.vms.model;

public class Vote {
    private int voteId;
    private int voterId;
    private int electionId;
    private int candidateId;
    private String votedAt;
    private String ipAddress;

    public Vote() {}

    public Vote(int voterId, int electionId, int candidateId) {
        this.voterId = voterId;
        this.electionId = electionId;
        this.candidateId = candidateId;
    }

    public int getVoteId()                     { return voteId; }
    public void setVoteId(int voteId)          { this.voteId = voteId; }
    public int getVoterId()                    { return voterId; }
    public void setVoterId(int voterId)        { this.voterId = voterId; }
    public int getElectionId()                 { return electionId; }
    public void setElectionId(int electionId)  { this.electionId = electionId; }
    public int getCandidateId()                { return candidateId; }
    public void setCandidateId(int id)         { this.candidateId = id; }
    public String getVotedAt()                 { return votedAt; }
    public void setVotedAt(String votedAt)     { this.votedAt = votedAt; }
    public String getIpAddress()               { return ipAddress; }
    public void setIpAddress(String ip)        { this.ipAddress = ip; }
}
