package com.vms.dao;

import com.vms.model.Election;
import com.vms.util.DatabaseUtil;
import java.sql.*;
import java.util.*;

public class ElectionDAO {

    public boolean addElection(Election e) throws SQLException {
        String sql = "INSERT INTO elections(title,description,start_date,end_date,status,created_by) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setString(3, e.getStartDate());
            ps.setString(4, e.getEndDate());
            ps.setString(5, e.getStatus());
            ps.setString(6, e.getCreatedBy() != null ? e.getCreatedBy() : "Admin");
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateElection(Election e) throws SQLException {
        String sql = "UPDATE elections SET title=?,description=?,start_date=?,end_date=?,status=? WHERE election_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, e.getTitle());
            ps.setString(2, e.getDescription());
            ps.setString(3, e.getStartDate());
            ps.setString(4, e.getEndDate());
            ps.setString(5, e.getStatus());
            ps.setInt(6, e.getElectionId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteElection(int id) throws SQLException {
        String sql = "DELETE FROM elections WHERE election_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Election getElectionById(int id) throws SQLException {
        String sql = "SELECT * FROM elections WHERE election_id=?";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        }
    }

    public List<Election> getAllElections() throws SQLException {
        List<Election> list = new ArrayList<>();
        String sql = "SELECT * FROM elections ORDER BY election_id DESC";
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Election> getElectionsByStatus(String status) throws SQLException {
        List<Election> list = new ArrayList<>();
        String sql = "SELECT * FROM elections WHERE status=? ORDER BY election_id DESC";
        try (PreparedStatement ps = DatabaseUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public int getTotalElections() throws SQLException {
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM elections")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getActiveElectionsCount() throws SQLException {
        try (Statement s = DatabaseUtil.getConnection().createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM elections WHERE status='Active'")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Election mapRow(ResultSet rs) throws SQLException {
        Election e = new Election();
        e.setElectionId(rs.getInt("election_id"));
        e.setTitle(rs.getString("title"));
        e.setDescription(rs.getString("description"));
        e.setStartDate(rs.getString("start_date"));
        e.setEndDate(rs.getString("end_date"));
        e.setStatus(rs.getString("status"));
        e.setCreatedBy(rs.getString("created_by"));
        e.setCreatedAt(rs.getString("created_at"));
        return e;
    }
}
