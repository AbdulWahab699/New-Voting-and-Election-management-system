package com.voting.model.user;

import com.voting.model.election.Election;
import com.voting.model.voting.ResultManager;
import com.voting.service.LoggingService;

public class Auditor extends User{
    //Attributes
    private String auditorId;

    //Setters and Getters


    public String getAuditorId() {
        return auditorId;
    }

    public void setAuditorId(String auditorId) {
        this.auditorId = auditorId;
    }

    //Constructors


    public Auditor(String name, int id, String username, String password, Role role, String auditorId) {
        super(name, id, username, password, role);
        this.auditorId = auditorId;
    }

    @Override
    public String displayInfo(){ //displays the information of the voter
        String output = "Auditor Id: "+this.getAuditorId()+"\nRole: "+ super.getRole()+"\nName: "+ super.getName()+"\nId: "+super.getId()+"\nUsername: "+super.getUsername();
        return output;
    }


//    public String viewSystemLogs(LoggingService logger){
//        return logger.retrieveAllLogs();
//    }


//    public String viewElectionResults(ResultManager manager, Election election){
//        return manager.getResults(election);
//    }
}
