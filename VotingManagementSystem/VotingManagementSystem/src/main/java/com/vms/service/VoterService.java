package com.vms.service;

import com.vms.dao.VoterDAO;
import com.vms.model.Voter;
import com.vms.util.DatabaseUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

public class VoterService {
    private final VoterDAO voterDAO = new VoterDAO();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10}$");

    public boolean registerVoter(Voter voter) throws Exception {
        validateVoter(voter);

        // Check duplicate email
        if (voterDAO.getVoterByEmail(voter.getEmail()) != null) {
            throw new Exception("Email already registered: " + voter.getEmail());
        }

        // Generate voter code
        voter.setVoterCode(voterDAO.generateVoterCode());

        boolean result = voterDAO.addVoter(voter);
        if (result) {
            DatabaseUtil.logAction("VOTER_REGISTERED", "System", "Voter: " + voter.getFullName());
        }
        return result;
    }

    public boolean updateVoter(Voter voter) throws Exception {
        validateVoter(voter);
        boolean result = voterDAO.updateVoter(voter);
        if (result) {
            DatabaseUtil.logAction("VOTER_UPDATED", "Admin", "VoterID: " + voter.getVoterId());
        }
        return result;
    }

    public boolean deleteVoter(int voterId) throws SQLException {
        boolean result = voterDAO.deleteVoter(voterId);
        if (result) {
            DatabaseUtil.logAction("VOTER_DELETED", "Admin", "VoterID: " + voterId);
        }
        return result;
    }

    public Voter getVoterByCode(String code) throws SQLException {
        return voterDAO.getVoterByCode(code);
    }

    public List<Voter> getAllVoters() throws SQLException {
        return voterDAO.getAllVoters();
    }

    public List<Voter> searchVoters(String keyword) throws SQLException {
        return voterDAO.searchVoters(keyword);
    }

    public int getTotalVoters() throws SQLException { return voterDAO.getTotalVoters(); }
    public int getVotedCount() throws SQLException   { return voterDAO.getVotedCount(); }

    private void validateVoter(Voter voter) throws Exception {
        if (voter.getFullName() == null || voter.getFullName().trim().length() < 2)
            throw new Exception("Full name must be at least 2 characters.");
        if (voter.getEmail() == null || !EMAIL_PATTERN.matcher(voter.getEmail()).matches())
            throw new Exception("Invalid email address.");
        if (voter.getPhone() != null && !voter.getPhone().isEmpty()
                && !PHONE_PATTERN.matcher(voter.getPhone()).matches())
            throw new Exception("Phone must be 10 digits.");
    }
}
