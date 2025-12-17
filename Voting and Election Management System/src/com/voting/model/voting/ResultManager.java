package com.voting.model.voting;

import com.voting.model.election.Candidate;
import com.voting.model.election.Election;
import com.voting.model.election.ElectionStatus;

import java.util.*;
import java.util.stream.Collectors;

public class ResultManager {
    // Attributes
    private Map<String, Map<Candidate, Integer>> electionResults; // electionId -> (Candidate -> voteCount)

    // Constructor
    public ResultManager() {
        this.electionResults = new HashMap<>();
    }


    public String calculateResults(Election election) {
        if (election == null) {
            return "Error: Election cannot be null.";
        }

        if (election.getStatus() != ElectionStatus.FINISHED) {
            return "Results cannot be calculated. Election is not finished yet.\nCurrent Status: " + election.getStatus();
        }

        // Get candidates and their vote counts
        List<Candidate> candidates = election.getCandidates();

        if (candidates == null || candidates.isEmpty()) {
            return "No candidates found for this election.";
        }

        // Store results in the map
        Map<Candidate, Integer> results = new HashMap<>();
        for (Candidate candidate : candidates) {
            results.put(candidate, candidate.getVoteCount());
        }

        electionResults.put(election.getElectionId(), results);

        // Format and return results
        return formatResults(election, results);
    }

    private String formatResults(Election election, Map<Candidate, Integer> results) {
        StringBuilder output = new StringBuilder();
        output.append("\n========== ELECTION RESULTS ==========\n");
        output.append("Election: ").append(election.getName()).append("\n");
        output.append("Election ID: ").append(election.getElectionId()).append("\n");
        output.append("Status: ").append(election.getStatus()).append("\n");
        output.append("======================================\n\n");

        // Sort candidates by vote count (descending)
        List<Map.Entry<Candidate, Integer>> sortedResults = results.entrySet()
                .stream()
                .sorted(Map.Entry.<Candidate, Integer>comparingByValue().reversed())
                .collect(Collectors.toList());

        // Calculate total votes
        int totalVotes = results.values().stream().mapToInt(Integer::intValue).sum();

        // Display results
        int rank = 1;
        for (Map.Entry<Candidate, Integer> entry : sortedResults) {
            Candidate candidate = entry.getKey();
            int votes = entry.getValue();
            double percentage = totalVotes > 0 ? (votes * 100.0 / totalVotes) : 0;

            output.append(String.format("Rank %d: %s\n", rank, candidate.getName()));
            output.append(String.format("   Party: %s\n", candidate.getParty()));
            output.append(String.format("   Symbol: %s\n", candidate.getSymbol()));
            output.append(String.format("   Votes: %d (%.2f%%)\n", votes, percentage));
            output.append("   ---\n");
            rank++;
        }

        output.append("\n======================================\n");
        output.append(String.format("Total Votes Cast: %d\n", totalVotes));
        output.append("======================================\n");

        return output.toString();
    }

    /**
     * Get the winner of an election
     * @param election The election
     * @return The winning candidate or null if no winner
     */
    public Candidate getWinner(Election election) {
        if (election == null || election.getStatus() != ElectionStatus.FINISHED) {
            return null;
        }

        List<Candidate> candidates = election.getCandidates();
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        // Find candidate with maximum votes
        Candidate winner = candidates.get(0);
        for (Candidate candidate : candidates) {
            if (candidate.getVoteCount() > winner.getVoteCount()) {
                winner = candidate;
            }
        }

        return winner;
    }

    /**
     * Get detailed results for a specific election
     * @param electionId The election ID
     * @return Map of candidates to their vote counts, or null if not found
     */
    public Map<Candidate, Integer> getElectionResults(String electionId) {
        return electionResults.get(electionId);
    }

    /**
     * Get results summary for a specific candidate in an election
     * @param election The election
     * @param candidateId The candidate ID
     * @return Formatted string with candidate results
     */
    public String getCandidateResults(Election election, String candidateId) {
        if (election == null || candidateId == null) {
            return "Error: Invalid election or candidate ID.";
        }

        Candidate candidate = null;
        for (Candidate c : election.getCandidates()) {
            if (c.getCandidateId().equals(candidateId)) {
                candidate = c;
                break;
            }
        }

        if (candidate == null) {
            return "Candidate not found in this election.";
        }

        int totalVotes = election.getCandidates().stream()
                .mapToInt(Candidate::getVoteCount)
                .sum();

        double percentage = totalVotes > 0 ? (candidate.getVoteCount() * 100.0 / totalVotes) : 0;

        return String.format("\nCandidate: %s\nParty: %s\nVotes: %d (%.2f%% of total)\n",
                candidate.getName(),
                candidate.getParty(),
                candidate.getVoteCount(),
                percentage);
    }


    public boolean isTie(Election election) {
        if (election == null || election.getCandidates().isEmpty()) {
            return false;
        }

        List<Candidate> candidates = election.getCandidates();
        int maxVotes = candidates.stream()
                .mapToInt(Candidate::getVoteCount)
                .max()
                .orElse(0);

        long winnersCount = candidates.stream()
                .filter(c -> c.getVoteCount() == maxVotes)
                .count();

        return winnersCount > 1;
    }

    /**
     * Get all candidates tied for first place
     * @param election The election
     * @return List of candidates with the highest vote count
     */
    public List<Candidate> getTiedWinners(Election election) {
        if (election == null || !isTie(election)) {
            return new ArrayList<>();
        }

        List<Candidate> candidates = election.getCandidates();
        int maxVotes = candidates.stream()
                .mapToInt(Candidate::getVoteCount)
                .max()
                .orElse(0);

        return candidates.stream()
                .filter(c -> c.getVoteCount() == maxVotes)
                .collect(Collectors.toList());
    }

    /**
     * Export results as a simple CSV format string
     * @param election The election
     * @return CSV formatted string
     */
    public String exportResultsAsCSV(Election election) {
        if (election == null) {
            return "Error: Election cannot be null.";
        }

        StringBuilder csv = new StringBuilder();
        csv.append("Rank,Candidate Name,Party,Symbol,Votes,Percentage\n");

        List<Candidate> candidates = election.getCandidates();
        int totalVotes = candidates.stream().mapToInt(Candidate::getVoteCount).sum();

        // Sort by votes
        candidates.sort((c1, c2) -> Integer.compare(c2.getVoteCount(), c1.getVoteCount()));

        int rank = 1;
        for (Candidate candidate : candidates) {
            double percentage = totalVotes > 0 ? (candidate.getVoteCount() * 100.0 / totalVotes) : 0;
            csv.append(String.format("%d,%s,%s,%s,%d,%.2f%%\n",
                    rank,
                    candidate.getName(),
                    candidate.getParty(),
                    candidate.getSymbol(),
                    candidate.getVoteCount(),
                    percentage));
            rank++;
        }

        return csv.toString();
    }


    public void clearAllResults() {
        electionResults.clear();
    }


    public void clearElectionResults(String electionId) {
        electionResults.remove(electionId);
    }
}