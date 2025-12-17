package com.voting.model.election;

import com.voting.model.user.Voter;
import com.voting.model.voting.ResultManager;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Election implements Serializable {
    //Attributes
    private String electionId;
    private String name;
    private ElectionStatus status;
    private List<Candidate> candidates;
    private List<Voter> voters;
    private LocalDate startDate;
    private LocalDate endDate;

    //Setters an getters

    public String getElectionId() {
        return electionId;
    }

    public void setElectionId(String electionId) {
        this.electionId = electionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ElectionStatus getStatus() {
        return status;
    }

    public List<Candidate> getCanditates() {
        return candidates;
    }

    public void setCanditates(List<Candidate> candidates) {
        this.candidates = candidates;
    }

    public List<Voter> getVoters() {
        return voters;
    }

    public void setVoters(List<Voter> voters) {
        this.voters = voters;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    //Constructor

    public Election(String electionId, String name, ElectionStatus status, List<Candidate> candidates, List<Voter> voters, LocalDate startDate, LocalDate endDate) {
        this.electionId = electionId;
        this.name = name;
        this.status = status;
        this.candidates = (candidates != null) ? candidates : new ArrayList<>();
        this.voters = (voters != null) ? voters : new ArrayList<>();
        this.startDate = startDate;
        this.endDate = endDate;
    }

    //Methods

    public void addCandidate(Candidate candidate){  //add candidate
        this.candidates.add(candidate);
    }

    public void removeCandidate(Candidate candidate){ // remove candidate
        this.candidates.remove(candidate);
    }

    public Candidate getCandidate( Candidate candidateId){ // search candidate by id
        for(int i=0;i<this.candidates.size();i++){
            if(this.candidates.get(i).getCandidateId().equals(candidateId)){
                return this.candidates.get(i);
            }
        }
        return null;
    }

    public List<Candidate> getCandidates(){  // get list of all candidates
        return this.candidates;
    }


    public String displayInfo(){ //displays the information of the voter
        String output = "Name: "+this.getName()+"\nElectionId: "+this.getElectionId()+"\nElectionStatus: "+this.getStatus()+"\nElection Starting Date: "+this.getStartDate()+"\nElection Ending Date: "+this.getEndDate();
        return output;
    }

    public void setStatus(ElectionStatus newStatus) {
        if (this.status == ElectionStatus.FINISHED) {
            System.err.println("Error: Cannot change status of a finished election.");
            return;
        }
        this.status = newStatus;
    }

    public boolean isRunning() {  //Checks if the current status matches the RUNNING state
        return this.status == ElectionStatus.RUNNING;
    }


    public boolean startElection() {
        // Logic: Checks if the current date is on or after the scheduled start date
        // and if the current status is PENDING.

        if (LocalDate.now().isAfter(this.startDate.minusDays(1)) && this.status == ElectionStatus.PENDING) {
            // Delegate the status change to the internal setter
            setStatus(ElectionStatus.RUNNING);
            return true;
        }
        return false;
    }

    public boolean endElection() {
        // Logic: Checks if the current date is on or after the scheduled end date
        // and if the current status is RUNNING.

        if (LocalDate.now().isAfter(this.endDate) && this.status == ElectionStatus.RUNNING) {
            // Delegate the status change to the internal setter
            setStatus(ElectionStatus.FINISHED);
            return true;
        }
        return false;
    }


//    public String getResults(ResultManager manager) {// passing the object to t he reulstManager
//        // 1. Check if the election is in a state where results should be finalized
//        if (this.status == ElectionStatus.FINISHED) {
//            return manager.calculateResults(this);
//        } else {
//            return "Results are not available. Election status is: " + this.status;
//        }
//    }




}
