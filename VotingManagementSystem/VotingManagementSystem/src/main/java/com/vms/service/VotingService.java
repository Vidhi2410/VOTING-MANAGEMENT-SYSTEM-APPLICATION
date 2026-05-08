package com.vms.service;

import com.vms.dao.*;
import com.vms.model.*;
import com.vms.util.DatabaseUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class VotingService {
    private final VoteDAO voteDAO         = new VoteDAO();
    private final VoterDAO voterDAO       = new VoterDAO();
    private final ElectionDAO electionDAO = new ElectionDAO();
    private final CandidateDAO candDAO    = new CandidateDAO();

    /**
     * Cast a vote — validates voter, election, and prevents double-voting.
     */
    public boolean castVote(String voterCode, int electionId, int candidateId) throws Exception {
        Voter voter = voterDAO.getVoterByCode(voterCode);
        if (voter == null)            throw new Exception("Voter not found with code: " + voterCode);
        if (!voter.isActive())        throw new Exception("Voter account is inactive.");

        Election election = electionDAO.getElectionById(electionId);
        if (election == null)         throw new Exception("Election not found.");
        if (!"Active".equals(election.getStatus()))
                                      throw new Exception("This election is not currently active.");

        if (voteDAO.hasVoterVotedInElection(voter.getVoterId(), electionId))
            throw new Exception("You have already voted in this election.");

        Vote vote = new Vote(voter.getVoterId(), electionId, candidateId);
        boolean result = voteDAO.castVote(vote);
        if (result) {
            DatabaseUtil.logAction("VOTE_CAST",
                voter.getVoterCode(),
                "Election: " + electionId + ", Candidate: " + candidateId);
        }
        return result;
    }

    public List<Candidate> getCandidatesForElection(int electionId) throws SQLException {
        return candDAO.getCandidatesByElection(electionId);
    }

    public List<Election> getActiveElections() throws SQLException {
        return electionDAO.getElectionsByStatus("Active");
    }

    public List<Map<String, Object>> getResults(int electionId) throws SQLException {
        return voteDAO.getVoteResultsByElection(electionId);
    }

    public List<Map<String, Object>> getRecentActivity(int limit) throws SQLException {
        return voteDAO.getRecentVotes(limit);
    }

    public int getTotalVotesCast() throws SQLException { return voteDAO.getTotalVotesCast(); }

    // Dashboard statistics
    public Map<String, Integer> getDashboardStats() throws SQLException {
        return Map.of(
            "totalVoters",     voterDAO.getTotalVoters(),
            "votedCount",      voterDAO.getVotedCount(),
            "totalElections",  electionDAO.getTotalElections(),
            "activeElections", electionDAO.getActiveElectionsCount(),
            "totalCandidates", candDAO.getTotalCandidates(),
            "totalVotesCast",  voteDAO.getTotalVotesCast()
        );
    }
}
