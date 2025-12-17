package com.voting.service;

import com.voting.model.election.Candidate;
import com.voting.model.election.Election;
import com.voting.model.election.ElectionStatus;
import com.voting.model.user.Voter;
import com.voting.model.voting.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;


public class ElectionManager implements IElectionManager {

    // --- DEPENDENCIES (Using Concrete Classes for compilation) ---
    private final SearchService searchService;
    private final FileStorageService fileStorageService;
    private final LoggingService loggingService;

    // --- STATE DATA ---
    private List<Election> allElections;

    // Map to track user votes for integrity: Key=userId, Value=List of electionIds user voted in
    private final ConcurrentHashMap<String, List<String>> userVotingHistory;

    // Constructor for Dependency Injection and Initial Data Load
    public ElectionManager(SearchService searchService, FileStorageService fileStorageService, LoggingService loggingService) {
        this.searchService = searchService;
        this.fileStorageService = fileStorageService;
        this.loggingService = loggingService;
        this.userVotingHistory = new ConcurrentHashMap<>();

        // Initial Data Load
        this.allElections = fileStorageService.loadElections();
        if (this.allElections == null) {
            this.allElections = new ArrayList<>();
            loggingService.log("ElectionManager", "Data", "INFO", "Initialized with an empty list.");
        } else {
            loggingService.log("ElectionManager", "Data", "INFO", "Successfully loaded " + this.allElections.size() + " elections from storage.");
        }
    }

    // --- I. ELECTION LIFECYCLE & DATA MANAGEMENT ---

    @Override
    public boolean addNewElection(String name, LocalDate startDate, LocalDate endDate, ElectionStatus initialStatus) {
        // 1. Validation
        if (name == null || startDate == null || endDate == null || startDate.isAfter(endDate)) {
            loggingService.log("ElectionManager", "Creation", "ERROR", "Failed: Invalid name or date range.");
            return false;
        }

        // 2. Generate required data
        String newElectionId = IdGenerator.generateUniqueId();

        // 3. Creation using the 7-parameter constructor (MAPPED EXACTLY TO YOUR SIGNATURE)
        Election newElection = new Election(
                newElectionId,                     // 1. String electionId
                name,                              // 2. String name
                initialStatus,                     // 3. ElectionStatus status (Must be initialStatus)
                new ArrayList<Candidate>(),        // 4. List<Candidate> candidates (Empty initially)
                new ArrayList<Voter>(),            // 5. List<Voter> voters (Empty initially - NEW REQUIREMENT)
                startDate,
                endDate
        );

        // 4. Storage and Logging
        this.allElections.add(newElection);
        loggingService.log("ElectionManager", "Creation", "SUCCESS", "New election created: " + newElectionId);

        // Final action: persist the change
        return saveData();
    }

    @Override
    public boolean addCandidateToElection(String electionId, Candidate candidate) {
        Election election = getElection(electionId);

        if (election == null) {
            loggingService.log("ElectionManager", "Candidate Add", "ERROR", "Election not found: " + electionId);
            return false;
        }

        // Business Rule: Only allow additions when PENDING
        if (!election.getStatus().equals(ElectionStatus.PENDING)) {
            loggingService.log("ElectionManager", "Candidate Add", "WARN", "Cannot add. Status is " + election.getStatus());
            return false;
        }

        candidate.setCandidateId(IdGenerator.generateUniqueId());
        // No null check needed, list is initialized in Election model constructor (FIX applied)
        election.getCandidates().add(candidate);

        loggingService.log("ElectionManager", "Candidate Add", "SUCCESS", "Candidate " + candidate.getName() + " added to " + electionId);
        return saveData();
    }

    @Override
    public boolean removeCandidateFromElection(String electionId, String candidateId) {
        Election election = getElection(electionId);

        if (election == null) return false;

        // Business Rule: Only allow removal when PENDING
        if (!election.getStatus().equals(ElectionStatus.PENDING)) {
            loggingService.log("ElectionManager", "Candidate Remove", "WARN", "Cannot remove. Status is " + election.getStatus());
            return false;
        }

        boolean removed = election.getCandidates().removeIf(c -> c.getCandidateId().equals(candidateId));

        if (removed) {
            loggingService.log("ElectionManager", "Candidate Remove", "SUCCESS", "Candidate " + candidateId + " removed.");
            return saveData();
        }
        loggingService.log("ElectionManager", "Candidate Remove", "WARN", "Candidate " + candidateId + " not found.");
        return false;
    }

    @Override
    public boolean updateCandidateProfile(String electionId, String candidateId, String description, String achievements, String symbol) {
        Election election = getElection(electionId);

        if (election == null) return false;

        Candidate candidateToUpdate = searchService.searchCandidate(election, candidateId);

        if (candidateToUpdate == null) {
            loggingService.log("ElectionManager", "Candidate Update", "ERROR", "Candidate not found: " + candidateId);
            return false;
        }

        // Apply updates
        if (description != null) candidateToUpdate.setDescription(description);
        if (achievements != null) candidateToUpdate.setAchievements(achievements);
        if (symbol != null) candidateToUpdate.setSymbol(symbol);

        loggingService.log("ElectionManager", "Candidate Update", "SUCCESS", "Profile updated for candidate " + candidateId);
        return saveData();
    }

    // --- II. CRITICAL TRANSACTION: castVote ---

    @Override
    public boolean castVote(String electionId, String candidateId, String userId) {
        Election election = getElection(electionId);

        // 1. Initial Checks
        if (election == null) {
            loggingService.log("ElectionManager", "Vote", "ERROR", "Vote failed. Non-existent election: " + electionId);
            return false;
        }

        // Business Rule A: Check if election is RUNNING
        if (!election.getStatus().equals(ElectionStatus.RUNNING)) {
            loggingService.log("ElectionManager", "Vote", "WARN", "Vote rejected. Election is not RUNNING: " + electionId);
            return false;
        }

        // Business Rule B: Check for double voting
        if (userVotingHistory.containsKey(userId) && userVotingHistory.get(userId).contains(electionId)) {
            loggingService.log("ElectionManager", "Vote", "WARN", "Vote rejected. User " + userId + " already voted.");
            return false;
        }

        // 2. Find Candidate
        Candidate candidate = searchService.searchCandidate(election, candidateId);
        if (candidate == null) {
            loggingService.log("ElectionManager", "Vote", "ERROR", "Candidate not found: " + candidateId);
            return false;
        }

        // 3. Record Vote (Atomic Transaction)
        // Use synchronization to ensure thread safety on vote counting in a multi-user environment.
        synchronized (candidate) {
            candidate.addVote();
        }

        // 4. Update History and Log
        userVotingHistory.computeIfAbsent(userId, k -> new ArrayList<>()).add(electionId);
        loggingService.log("ElectionManager", "Vote", "SUCCESS", "Vote cast by " + userId + " for candidate " + candidateId);

        return saveData();
    }

    // --- III. AUDITOR & DATA ACCESS METHODS ---

    @Override
    public Election getElection(String electionId) {
        return searchService.getElectionById(this.allElections, electionId);
    }

    @Override
    public List<Election> getAllElections() {
        // Return an unmodifiable view to prevent external modification of the master list
        return Collections.unmodifiableList(this.allElections);
    }

    // --- IV. INTERFACE OWN METHODS (Utility/System State) ---

    @Override
    public int updateElectionStates() {
        LocalDate today = LocalDate.now();
        int updates = 0;

        loggingService.log("ElectionManager", "Scheduler", "INFO", "Running state update check...");

        for (Election election : allElections) {
            if (election.getStatus().equals(ElectionStatus.PENDING) && !election.getStartDate().isAfter(today)) {
                election.setStatus(ElectionStatus.RUNNING);
                loggingService.log("ElectionManager", "State Update", "SUCCESS", "Election " + election.getElectionId() + " started.");
                updates++;
            }
            else if (election.getStatus().equals(ElectionStatus.RUNNING) && !election.getEndDate().isAfter(today)) {
                election.setStatus(ElectionStatus.FINISHED);
                loggingService.log("ElectionManager", "State Update", "SUCCESS", "Election " + election.getElectionId() + " finished.");
                updates++;
            }
        }

        if (updates > 0) {
            saveData();
        }
        return updates;
    }

    @Override
    public boolean saveData() {
        try {
            boolean success = fileStorageService.saveElections(this.allElections);
            if (success) {
                loggingService.log("ElectionManager", "Persistence", "SUCCESS", "Data saved successfully.");
            } else {
                loggingService.log("ElectionManager", "Persistence", "ERROR", "FileStorageService failed to save data.");
            }
            return success;
        } catch (Exception e) {
            loggingService.log("ElectionManager", "Persistence", "FATAL", "Exception during saveData: " + e.getMessage());
            return false;
        }
    }
}