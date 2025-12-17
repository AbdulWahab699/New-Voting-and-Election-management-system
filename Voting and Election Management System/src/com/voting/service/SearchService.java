package com.voting.service;

import com.voting.model.election.Candidate;
import com.voting.model.election.Election;
import com.voting.model.election.ElectionStatus;
import com.voting.model.user.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SearchService implements ISearchService {

    //ELECTION SEARCH METHODS

    @Override
    public Election getElectionById(List<Election> allElections, String electionId){
        if(allElections == null || electionId == null){
            return null;
        }
        for(Election election: allElections){
            if(election.getElectionId().equalsIgnoreCase(electionId)){
                return election;
            }
        }
        return null;
    }


    @Override
    public List<Election> getActiveElections(List<Election> allElections){
        if(allElections == null){
            return Collections.emptyList();
        }
        List<Election> activeElectionsList = new ArrayList<>();
        for(Election election: allElections){
            if(election.getStatus().equals(ElectionStatus.RUNNING)){
                activeElectionsList.add(election);
            }
        }
        return activeElectionsList;
    }

    @Override
    public List<Election> getClosedElections(List<Election> allElections){
        if(allElections == null){
            return Collections.emptyList();
        }
        List<Election> closedElectionsList = new ArrayList<>();
        for(Election election: allElections){
            if(election.getStatus().equals(ElectionStatus.FINISHED)){
                closedElectionsList.add(election);
            }
        }
        return closedElectionsList;
    }

    @Override
    public List<Election> getElectionsByTitle(List<Election> allElections, String titleSearchTerm){
        if(allElections == null || titleSearchTerm == null || titleSearchTerm.trim().isEmpty()){
            return Collections.emptyList();
        }
        List<Election> titledElectionsList = new ArrayList<>();
        String lowerCaseTerm = titleSearchTerm.toLowerCase();

        for(Election election: allElections){
            if(election.getName().toLowerCase().contains(lowerCaseTerm)){
                titledElectionsList.add(election);
            }
        }
        return titledElectionsList;
    }


    // USER SEARCH METHODS

    @Override
    public User searchVoter(List<User> allUsers, String userId){
        if(allUsers == null || userId == null){
            return null;
        }
        for(User user: allUsers){
            if(user.getUsername().equalsIgnoreCase(userId)){
                return user;
            }
        }
        return null;
    }

    // CANDIDATE SEARCH/FILTER METHODS

    @Override
    public Candidate searchCandidate(Election election, String candidateId){
        if(election == null || election.getCandidates() == null || candidateId == null){
            return null;
        }

        List<Candidate> allCandidates = election.getCandidates();

        for(Candidate candidate: allCandidates){
            if(candidate.getCandidateId().equalsIgnoreCase(candidateId)){
                return candidate;
            }
        }
        return null;
    }
}