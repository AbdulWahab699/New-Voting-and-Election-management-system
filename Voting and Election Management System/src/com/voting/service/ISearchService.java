package com.voting.service;

import com.voting.model.user.User;
import com.voting.model.election.Candidate;
import com.voting.model.election.Election;
import java.util.List;

public interface ISearchService {

    // ELECTION SEARCH METHODS

    Election getElectionById(List<Election> allElections, String electionId);

    List<Election> getActiveElections(List<Election> allElections);

    List<Election> getClosedElections(List<Election> allElections);

    List<Election> getElectionsByTitle(List<Election> allElections, String titleSearchTerm);


    // USER SEARCH METHODS

    User searchVoter(List<User> allUsers, String userId);


    // CANDIDATE SEARCH/FILTER METHODS

    Candidate searchCandidate(Election election, String candidateId);

//    List<Candidate> filterCandidateByProfile(Election election, String profileType);
//
//    List<Candidate> filterCandidateByRegion(Election election, String region);
}