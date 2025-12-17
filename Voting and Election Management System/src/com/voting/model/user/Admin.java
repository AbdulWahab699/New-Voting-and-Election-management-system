package com.voting.model.user;

import com.voting.model.election.Election;
import com.voting.model.election.ElectionStatus;
import com.voting.service.LoggingService;

public class Admin extends User{
    //Attributes
    private String adminId;

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public Admin(String name, int id, String username, String password, Role role, String adminId) {
        super(name, id, username, password, role);
        this.adminId = adminId;
    }


    //Methods
    @Override
    public String displayInfo(){ //displays the information of the voter
        String output = "Admin Id: "+this.getAdminId()+"\nRole: "+ super.getRole()+"\nName: "+ super.getName()+"\nId: "+super.getId()+"\nUsername: "+super.getUsername();
        return output;
    }

//    Boolean createElection(ElectionManager manager, Date startDate, Date endDate, String title, ElectionStatus initialState){
//        return manager.addNewElection(title,startDate,endDate,initialState);
//    }


//    Boolean registerNewUser(AuthService authService, String name, int id, String username, String password, Role role){
//        return authService.registerUser(name,id,username,  password,  role);
//    }


//    Boolean addCandidate(Candidate candidate,Election election) {
//        if (election.getStatus() == ElectionStatus.PENDING) {
//            return election.addCandidate(candidate);
//        } else {
//            return false;
//        }
//    }

//    Boolean changeElectionStatus(Election election, ElectionStatus newStatus, LoggingService logger) {
//        ElectionStatus oldStatus = election.getStatus();
//        election.setStatus(newStatus);
//        String logMessage = this.getRole() + " " + this.getAdminId() +
//                " changed election status for ' " + election.getName() +
//                " ' from " + oldStatus + " to " + newStatus;
//
//        logger.logAction(logMessage);
//
//        return true;
//    }

//     String viewSystemLogs(LoggingService logger){
//        return logger.retrieveAllLogs();
//     }
}
