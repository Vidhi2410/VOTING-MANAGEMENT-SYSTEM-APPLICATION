package com.vms.service;

import com.vms.util.DatabaseUtil;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;

/**
 * Integration tests for VotingService - tests the full voting workflow
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class VotingServiceIntegrationTest {
    private static VotingService votingService;

    @BeforeAll
    static void setup() {
        DatabaseUtil.initialize();
        votingService = new VotingService();
    }

    @Test
    @Order(1)
    @DisplayName("Get active elections should return non-null list")
    void testGetActiveElections() throws Exception {
        var elections = votingService.getActiveElections();
        assertNotNull(elections, "Active elections list should not be null");
    }

    @Test
    @Order(2)
    @DisplayName("Dashboard stats should return all required keys")
    void testDashboardStats() throws Exception {
        Map<String, Integer> stats = votingService.getDashboardStats();
        assertNotNull(stats);
        assertTrue(stats.containsKey("totalVoters"),     "Stats must contain totalVoters");
        assertTrue(stats.containsKey("votedCount"),      "Stats must contain votedCount");
        assertTrue(stats.containsKey("totalElections"),  "Stats must contain totalElections");
        assertTrue(stats.containsKey("activeElections"), "Stats must contain activeElections");
        assertTrue(stats.containsKey("totalCandidates"), "Stats must contain totalCandidates");
        assertTrue(stats.containsKey("totalVotesCast"),  "Stats must contain totalVotesCast");
    }

    @Test
    @Order(3)
    @DisplayName("Get candidates for election should return list")
    void testGetCandidatesForElection() throws Exception {
        var candidates = votingService.getCandidatesForElection(1);
        assertNotNull(candidates);
        assertFalse(candidates.isEmpty(), "Election 1 should have candidates");
    }

    @Test
    @Order(4)
    @DisplayName("Cast vote with invalid voter code should throw exception")
    void testCastVoteInvalidVoter() {
        assertThrows(Exception.class,
            () -> votingService.castVote("INVALID_XYZ", 1, 1),
            "Invalid voter code should throw Exception");
    }

    @Test
    @Order(5)
    @DisplayName("Cast vote on inactive election should throw exception")
    void testCastVoteInactiveElection() {
        // Election 2 is Completed
        assertThrows(Exception.class,
            () -> votingService.castVote("VTR001", 2, 5),
            "Voting in completed election should throw Exception");
    }

    @Test
    @Order(6)
    @DisplayName("Get results for election should return properly structured data")
    void testGetResults() throws Exception {
        var results = votingService.getResults(1);
        assertNotNull(results);
        if (!results.isEmpty()) {
            Map<String,Object> first = results.get(0);
            assertTrue(first.containsKey("name"),       "Result must have name");
            assertTrue(first.containsKey("party"),      "Result must have party");
            assertTrue(first.containsKey("votes"),      "Result must have votes");
            assertTrue(first.containsKey("percentage"), "Result must have percentage");
        }
    }

    @Test
    @Order(7)
    @DisplayName("Recent activity should return list")
    void testGetRecentActivity() throws Exception {
        var activity = votingService.getRecentActivity(10);
        assertNotNull(activity, "Recent activity should not be null");
    }

    @Test
    @Order(8)
    @DisplayName("Total votes cast count should be non-negative")
    void testTotalVotesCast() throws Exception {
        int total = votingService.getTotalVotesCast();
        assertTrue(total >= 0, "Total votes must be non-negative");
    }
}
