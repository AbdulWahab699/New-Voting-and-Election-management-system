package com.voting.service;

import com.voting.model.user.Admin;
import com.voting.model.user.User;
import com.voting.model.user.Voter;

import java.util.ArrayList;
import java.util.List;

public class AuthService implements IAuthService{
    //Attributes
    private List<User> users;
    private FileStorageService storageService;


    //Constructor
    AuthService(FileStorageService storageService){
        this.storageService = storageService;
        List<User> loadedUserList = this.storageService.loadUsers();
        this.users = (loadedUserList != null) ? loadedUserList : new ArrayList<>();
    }


    //Methods with overriding from IAuthService

    // Corrected Logic:

    @Override  //checks the authentication process for the login
    public User login(String userName, String password) {
        for (User user : this.users) {
            if (user.getUsername().equals(userName) && user.getStoredPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }


    @Override
    public boolean registerVoter(Voter voter){
        for(User user:this.users){
            if(user.getUsername().equals(voter.getUsername())){
                return false;
            }
        }
        this.users.add(voter);
        this.storageService.saveUsers(this.users);
        return  true;
    }


    @Override
    public boolean registerAdmin(Admin admin){
        for(User user:this.users){
            if(user.getUsername().equals(admin.getUsername())){
                return false;
            }
        }
        this.users.add(admin);
        this.storageService.saveUsers(this.users);
        return  true;
    }


    @Override
    public String checkRole(String username){
        User targetUser = null;
        for(User user:this.users){
            if(user.getUsername().equals(username)){
                targetUser = user;
                break;
            }
        }

        if(targetUser==null){
            return "GUEST";
        }

        if(targetUser instanceof Admin){
            return "Admin";
        } else if (targetUser instanceof Voter) {
            return "Voter";
        }

        return "UNKNOWN";
    }



    @Override
    public boolean logOut(String userId) {
        for (User user : this.users) {
            if (user.getUsername().equals(userId)) {
                return true;
            }
        }
        return false;
    }


    @Override
    public List<User> getAllUsers() {   //return the list of the all users
        return this.users;
    }


}
