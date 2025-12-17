package com.voting.model.election;

import java.io.Serializable;

public class CandidateProfile implements Serializable {
    //Attributes
    private String description;
    private String achievements;
    private String accessibilitySymbol;

    //Setters and getters

    public String getAchievements() {
        return achievements;
    }

    public void setAchievements(String achievements) {
        this.achievements = achievements;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAccessibilitySymbol() {
        return accessibilitySymbol;
    }

    public void setAccessibilitySymbol(String accessibilitySymbol) {
        this.accessibilitySymbol = accessibilitySymbol;
    }

    //contructor

    public CandidateProfile(String description, String achievements, String accessibilitySymbol) {
        this.description = description;
        this.achievements = achievements;
        this.accessibilitySymbol = accessibilitySymbol;
    }

    public String displayProfile(){
        return "Desription: "+this.description +"\nAchievements: "+this.achievements+"\n AcceessibilitySymbol: "+this.accessibilitySymbol;
    }
}
