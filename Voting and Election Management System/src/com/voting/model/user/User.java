package com.voting.model.user;

import java.io.Serializable;

public abstract class User implements Serializable {
    //Attributes
    private int id;
    private String name;
    private String username;
    private String storedPassword;
    private Role role;


    //setters and getters
    public int getId(){
        return this.id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStoredPassword() {
        return storedPassword;
    }

    public void setStoredPassword(String storedPassword) {
        this.storedPassword = storedPassword;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    //Constructor

    protected User(String name, int id, String username, String storedPassword, Role role) {
        this.name = name;
        this.id = id;
        this.username = username;
        this.storedPassword = storedPassword;
        this.role = role;
    }


    //Methods

    public Boolean verifyPassword(String password){  //Check the password
        return password.equals(storedPassword);
    }

//    Boolean updatePassword(String oldPassword, String newPassword){  // For updation/forget password
//        if(verifyPassword(oldPassword)==true){
//            this.storedPassword = newPassword;
//            return true;
//        }else{
//            return false;
//        }
//    }

    public abstract String displayInfo();
}
