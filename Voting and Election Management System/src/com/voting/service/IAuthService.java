package com.voting.service;

import com.voting.model.user.Admin;
import com.voting.model.user.User;
import com.voting.model.user.Voter;

import java.util.List;

public interface IAuthService {

    //Methods
    boolean registerVoter(Voter voter);
    boolean registerAdmin(Admin admin);
    User login(String userName,String password);
    boolean logOut(String username);
    String checkRole(String username);
    List<User> getAllUsers();
}
