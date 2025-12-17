package com.voting.model.user;

public class Voter extends User {
    //Attributes
    private Boolean hasVoted;
    private int age;
    private String cnic;

    //Setters and getters

    public Boolean getHasVoted() {
        return hasVoted;
    }

    public void setHasVoted(Boolean hasVoted) {
        this.hasVoted = hasVoted;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getCnic() {
        return cnic;
    }

    public void setCnic(String cnic) {
        this.cnic = cnic;
    }

    //contructors


    public Voter(String name, int id, String username, String storedPassword, Role role, Boolean hasVoted, int age, String cnic) {
        super(name, id, username, storedPassword, role);
        this.age = age;
        this.cnic = cnic;
        this.hasVoted = hasVoted;
    }

    //Methods
    @Override
    public String displayInfo(){ //displays the information of the voter
        String output = "Role: "+ super.getRole()+"\nName: "+ super.getName()+"\nCNIC: "+this.getCnic()+"\nAge: "+this.getAge()+"\nId: "+super.getId()+"\nUsername: "+super.getUsername()+"\nHasVoted: "+this.getHasVoted();
        return output;
    }

    public Boolean checkEligibility(){  //Checks the voting eligibility
        return this.age>=18;
    }

    public boolean markAsVoted(){
        if(this.hasVoted==false){
            this.hasVoted = true;
            return true;
        }else{
            return false;
        }
    }


}
