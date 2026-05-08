package com.vms.dao;

import com.vms.model.Voter;
import com.vms.util.DatabaseUtil;
import java.sql.*;
import java.util.*;

public class VoterDAO {

    public boolean addVoter(Voter voter) throws SQLException {
        String sql = "INSERT INTO voters(voter_code,full_name,email,phone,dob,address) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, voter.getVoterCode());
            ps.setString(2, voter.getFullName());
            ps.setString(3, voter.getEmail());
            ps.setString(4, voter.getPhone());
            ps.setString(5, voter.getDob());
            ps.setString(6, voter.getAddress());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateVoter(Voter voter) throws SQLException {
        String sql = "UPDATE voters SET full_name=?,email=?,phone=?,dob=?,address=?,is_active=? WHERE voter_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, voter.getFullName());
            ps.setString(2, voter.getEmail());
            ps.setString(3, voter.getPhone());
            ps.setString(4, voter.getDob());
            ps.setString(5, voter.getAddress());
            ps.setInt(6, voter.isActive() ? 1 : 0);
            ps.setInt(7, voter.getVoterId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteVoter(int voterId) throws SQLException {
        String sql = "DELETE FROM voters WHERE voter_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            return ps.executeUpdate() > 0;
        }
    }

    public Voter getVoterById(int voterId) throws SQLException {
        String sql = "SELECT * FROM voters WHERE voter_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public Voter getVoterByCode(String code) throws SQLException {
        String sql = "SELECT * FROM voters WHERE voter_code=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public Voter getVoterByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM voters WHERE email=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<Voter> getAllVoters() throws SQLException {
        List<Voter> list = new ArrayList<>();
        String sql = "SELECT * FROM voters ORDER BY voter_id DESC";
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Voter> searchVoters(String keyword) throws SQLException {
        List<Voter> list = new ArrayList<>();
        String sql = "SELECT * FROM voters WHERE full_name LIKE ? OR email LIKE ? OR voter_code LIKE ? ORDER BY voter_id DESC";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean markVoted(int voterId) throws SQLException {
        String sql = "UPDATE voters SET has_voted=1 WHERE voter_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, voterId);
            return ps.executeUpdate() > 0;
        }
    }

    public int getTotalVoters() throws SQLException {
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM voters WHERE is_active=1")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getVotedCount() throws SQLException {
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM voters WHERE has_voted=1")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public String generateVoterCode() throws SQLException {
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM voters")) {
            int count = rs.next() ? rs.getInt(1) : 0;
            return String.format("VTR%03d", count + 1);
        }
    }

    private Voter mapRow(ResultSet rs) throws SQLException {
        Voter v = new Voter();
        v.setVoterId(rs.getInt("voter_id"));
        v.setVoterCode(rs.getString("voter_code"));
        v.setFullName(rs.getString("full_name"));
        v.setEmail(rs.getString("email"));
        v.setPhone(rs.getString("phone"));
        v.setDob(rs.getString("dob"));
        v.setAddress(rs.getString("address"));
        v.setHasVoted(rs.getInt("has_voted") == 1);
        v.setActive(rs.getInt("is_active") == 1);
        return v;
    }
}
