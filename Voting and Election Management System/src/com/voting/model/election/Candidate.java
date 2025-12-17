package com.voting.model.election;

import java.io.Serializable;

public class Candidate extends CandidateProfile implements Serializable {
    private String candidateId;
    private String name;
    private String party;
    private String symbol;
    private int voteCount;

    //Setters and getters

    public String getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(String canditateId) {
        this.candidateId = canditateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParty() {
        return party;
    }

    public void setParty(String party) {
        this.party = party;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public int getVoteCount() {
        return voteCount;
    }

    //Contructor

    public Candidate(String description, String achievements, String accessibilitySymbol, String candidateId, String name, String party, String symbol) {
        super(description, achievements, accessibilitySymbol);
        this.candidateId = candidateId;
        this.name = name;
        this.party = party;
        this.symbol = symbol;
        this.voteCount = 0;
    }

    public void addVote(){
        voteCount++;
    }

    public String displayInfo(){ //displays the information of the voter
        String output = "\nName: "+ this.getName()+"\nCandidateId: "+this.getCandidateId()+"\nParty Name: "+this.getParty()+"\nVote Count: "+this.getVoteCount();
        return output;
    }
}
