package com.vms.dao;

import com.vms.model.Vote;
import com.vms.util.DatabaseUtil;
import java.sql.*;
import java.util.*;

public class VoteDAO {

    public boolean castVote(Vote vote) throws SQLException {
        Connection conn = DatabaseUtil.getConnection();
        conn.setAutoCommit(false);
        try {
            // Insert vote
            String sql1 = "INSERT INTO votes(voter_id,election_id,candidate_id) VALUES(?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sql1)) {
                ps.setInt(1, vote.getVoterId());
                ps.setInt(2, vote.getElectionId());
                ps.setInt(3, vote.getCandidateId());
                ps.executeUpdate();
            }
            // Increment candidate vote count
            String sql2 = "UPDATE candidates SET vote_count=vote_count+1 WHERE candidate_id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setInt(1, vote.getCandidateId());
                ps.executeUpdate();
            }
            // Mark voter as voted
            String sql3 = "UPDATE voters SET has_voted=1 WHERE voter_id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql3)) {
                ps.setInt(1, vote.getVoterId());
                ps.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public boolean hasVoterVotedInElection(int voterId, int electionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM votes WHERE voter_id=? AND election_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            ps.setInt(2, electionId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public int getTotalVotesCast() throws SQLException {
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM votes")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<Map<String, Object>> getVoteResultsByElection(int electionId) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();
        String sql = """
            SELECT c.full_name, c.party, c.vote_count,
                   ROUND(c.vote_count * 100.0 / NULLIF((SELECT SUM(vote_count) FROM candidates WHERE election_id=?), 0), 1) AS percentage
            FROM candidates c WHERE c.election_id=?
            ORDER BY c.vote_count DESC
        """;
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            ps.setInt(2, electionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("name", rs.getString("full_name"));
                row.put("party", rs.getString("party"));
                row.put("votes", rs.getInt("vote_count"));
                row.put("percentage", rs.getDouble("percentage"));
                results.add(row);
            }
        }
        return results;
    }

    public List<Map<String, Object>> getRecentVotes(int limit) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = """
            SELECT v.vote_id, vt.full_name as voter_name, c.full_name as candidate_name,
                   e.title as election_title, v.voted_at
            FROM votes v
            JOIN voters vt ON v.voter_id=vt.voter_id
            JOIN candidates c ON v.candidate_id=c.candidate_id
            JOIN elections e ON v.election_id=e.election_id
            ORDER BY v.voted_at DESC LIMIT ?
        """;
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("vote_id"));
                row.put("voter", rs.getString("voter_name"));
                row.put("candidate", rs.getString("candidate_name"));
                row.put("election", rs.getString("election_title"));
                row.put("time", rs.getString("voted_at"));
                list.add(row);
            }
        }
        return list;
    }
}
