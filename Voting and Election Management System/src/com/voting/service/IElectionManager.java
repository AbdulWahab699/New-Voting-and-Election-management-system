package com.voting.service;

import com.voting.model.election.Candidate;
import com.voting.model.election.Election;
import com.voting.model.election.ElectionStatus;

import java.time.LocalDate;
import java.util.List;

public interface IElectionManager {

    //Methods

    //Methods which are Election package  related
    boolean addNewElection(String name, LocalDate startDate, LocalDate endDate, ElectionStatus initialStatus);// Toa  add new Election in election Clas
    boolean addCandidateToElection(String electionId, Candidate candidate);  //To add the candidate into the specific Election
    boolean removeCandidateFromElection(String electionId, String candidateId);// To remove the candidate from the specific Election
    boolean updateCandidateProfile(String electionId, String candidateId, String description, String achievements, String symbol);//To update the candidate profile
    boolean castVote(String electionId, String candidateId, String userId);

    //Methods which are auditor & other services relatedd
    Election getElection(String electionId);  //To get the election for the auditor or may be admin dashbored
    List<Election> getAllElections(); // To get the whole list of the elections

    //Interfaces own Methods
    int updateElectionStates();
    boolean saveData(); //Saves the whole list of elections to file storage
}
