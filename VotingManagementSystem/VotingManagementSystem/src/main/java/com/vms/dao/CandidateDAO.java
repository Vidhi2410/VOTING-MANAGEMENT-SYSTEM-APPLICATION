package com.vms.dao;

import com.vms.model.Candidate;
import com.vms.util.DatabaseUtil;
import java.sql.*;
import java.util.*;

public class CandidateDAO {

    public boolean addCandidate(Candidate c) throws SQLException {
        String sql = "INSERT INTO candidates(election_id,full_name,party,symbol,bio) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, c.getElectionId());
            ps.setString(2, c.getFullName());
            ps.setString(3, c.getParty());
            ps.setString(4, c.getSymbol());
            ps.setString(5, c.getBio());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateCandidate(Candidate c) throws SQLException {
        String sql = "UPDATE candidates SET full_name=?,party=?,symbol=?,bio=? WHERE candidate_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getFullName());
            ps.setString(2, c.getParty());
            ps.setString(3, c.getSymbol());
            ps.setString(4, c.getBio());
            ps.setInt(5, c.getCandidateId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteCandidate(int id) throws SQLException {
        String sql = "DELETE FROM candidates WHERE candidate_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Candidate> getCandidatesByElection(int electionId) throws SQLException {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidates WHERE election_id=? ORDER BY vote_count DESC";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, electionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Candidate> getAllCandidates() throws SQLException {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidates ORDER BY candidate_id DESC";
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean incrementVoteCount(int candidateId) throws SQLException {
        String sql = "UPDATE candidates SET vote_count = vote_count + 1 WHERE candidate_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, candidateId);
            return ps.executeUpdate() > 0;
        }
    }

    public int getTotalCandidates() throws SQLException {
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM candidates")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Candidate mapRow(ResultSet rs) throws SQLException {
        Candidate c = new Candidate();
        c.setCandidateId(rs.getInt("candidate_id"));
        c.setElectionId(rs.getInt("election_id"));
        c.setFullName(rs.getString("full_name"));
        c.setParty(rs.getString("party"));
        c.setSymbol(rs.getString("symbol"));
        c.setBio(rs.getString("bio"));
        c.setPhotoPath(rs.getString("photo_path"));
        c.setVoteCount(rs.getInt("vote_count"));
        return c;
    }
}
