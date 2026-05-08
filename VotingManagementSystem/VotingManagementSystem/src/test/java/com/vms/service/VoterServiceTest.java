package com.vms.service;

import com.vms.model.Voter;
import com.vms.util.DatabaseUtil;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VoterService
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class VoterServiceTest {
    private static VoterService voterService;

    @BeforeAll
    static void setup() {
        DatabaseUtil.initialize();
        voterService = new VoterService();
    }

    @Test
    @Order(1)
    @DisplayName("Register valid voter should succeed")
    void testRegisterValidVoter() throws Exception {
        Voter voter = new Voter();
        voter.setFullName("Test User JUnit");
        voter.setEmail("junit.test.unique@example.com");
        voter.setPhone("9999999991");
        voter.setDob("2000-01-01");
        voter.setAddress("Test Address");

        boolean result = voterService.registerVoter(voter);
        assertTrue(result, "Valid voter registration should return true");
    }

    @Test
    @Order(2)
    @DisplayName("Register voter with duplicate email should throw exception")
    void testRegisterDuplicateEmail() {
        Voter voter = new Voter();
        voter.setFullName("Duplicate User");
        voter.setEmail("junit.test.unique@example.com"); // Already registered
        voter.setPhone("8888888882");

        assertThrows(Exception.class, () -> voterService.registerVoter(voter),
            "Duplicate email should throw Exception");
    }

    @Test
    @Order(3)
    @DisplayName("Register voter with invalid email should throw exception")
    void testRegisterInvalidEmail() {
        Voter voter = new Voter();
        voter.setFullName("Bad Email User");
        voter.setEmail("not-a-valid-email");
        voter.setPhone("7777777773");

        assertThrows(Exception.class, () -> voterService.registerVoter(voter),
            "Invalid email should throw Exception");
    }

    @Test
    @Order(4)
    @DisplayName("Register voter with empty name should throw exception")
    void testRegisterEmptyName() {
        Voter voter = new Voter();
        voter.setFullName("");
        voter.setEmail("empty.name@example.com");

        assertThrows(Exception.class, () -> voterService.registerVoter(voter),
            "Empty name should throw Exception");
    }

    @Test
    @Order(5)
    @DisplayName("Register voter with invalid phone should throw exception")
    void testRegisterInvalidPhone() {
        Voter voter = new Voter();
        voter.setFullName("Bad Phone User");
        voter.setEmail("badphone@example.com");
        voter.setPhone("12345"); // Only 5 digits

        assertThrows(Exception.class, () -> voterService.registerVoter(voter),
            "Invalid phone should throw Exception");
    }

    @Test
    @Order(6)
    @DisplayName("Get all voters should return non-null list")
    void testGetAllVoters() throws Exception {
        assertNotNull(voterService.getAllVoters(), "getAllVoters() should not return null");
        assertFalse(voterService.getAllVoters().isEmpty(), "Voter list should not be empty");
    }

    @Test
    @Order(7)
    @DisplayName("Get voter by code should return correct voter")
    void testGetVoterByCode() throws Exception {
        Voter found = voterService.getVoterByCode("VTR001");
        assertNotNull(found, "Should find voter with code VTR001");
        assertEquals("Rahul Sharma", found.getFullName());
    }

    @Test
    @Order(8)
    @DisplayName("Get voter by non-existent code should return null")
    void testGetVoterByNonExistentCode() throws Exception {
        Voter notFound = voterService.getVoterByCode("INVALID_CODE_XYZ");
        assertNull(notFound, "Non-existent voter code should return null");
    }

    @Test
    @Order(9)
    @DisplayName("Total voters count should be positive")
    void testGetTotalVoters() throws Exception {
        int total = voterService.getTotalVoters();
        assertTrue(total > 0, "Total voters should be > 0");
    }

    @Test
    @Order(10)
    @DisplayName("Search voters should return matching results")
    void testSearchVoters() throws Exception {
        var results = voterService.searchVoters("Rahul");
        assertNotNull(results);
        assertFalse(results.isEmpty(), "Search for 'Rahul' should return results");
        assertTrue(results.stream().anyMatch(v -> v.getFullName().contains("Rahul")));
    }
}
