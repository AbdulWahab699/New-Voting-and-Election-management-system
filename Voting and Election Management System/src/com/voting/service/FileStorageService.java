package com.voting.service;

import com.voting.model.election.Election;
import com.voting.model.user.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorageService {
    // Attributes
    private static final String DATA_DIR = "data/";
    private static final String USERS_FILE_PATH = DATA_DIR + "users.ser";
    private static final String ELECTIONS_FILE_PATH = DATA_DIR + "elections.ser";

    // Constructor - FIXED: Made public
    public FileStorageService() {
        File dataDirectory = new File(DATA_DIR);
        if (!dataDirectory.exists()) {
            boolean created = dataDirectory.mkdirs();
            if (created) {
                System.out.println("Data directory created successfully.");
            }
        }
    }

    // ==================== USER METHODS ====================

    /**
     * Load users from file
     * @return List of users, or empty list if file doesn't exist
     */
    public List<User> loadUsers() {
        FileInputStream fileIn = null;
        ObjectInputStream objectIn = null;

        try {
            fileIn = new FileInputStream(USERS_FILE_PATH);
            objectIn = new ObjectInputStream(fileIn);

            @SuppressWarnings("unchecked")
            List<User> loadedUsers = (List<User>) objectIn.readObject();

            System.out.println("Users loaded successfully: " + loadedUsers.size() + " users");
            return loadedUsers;

        } catch (FileNotFoundException e) {
            System.out.println("Users file not found. Starting with empty list.");
            return new ArrayList<>();  // Return empty list instead of null
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading users from file: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();  // Return empty list instead of null
        } finally {
            closeStreams(objectIn, fileIn);
        }
    }

    /**
     * Save users to file
     * @param users List of users to save
     * @return true if successful, false otherwise
     */
    public boolean saveUsers(List<User> users) {
        if (users == null) {
            System.err.println("Cannot save null users list");
            return false;
        }

        FileOutputStream fileOut = null;
        ObjectOutputStream objectOut = null;

        try {
            fileOut = new FileOutputStream(USERS_FILE_PATH);
            objectOut = new ObjectOutputStream(fileOut);
            objectOut.writeObject(users);

            System.out.println("Users saved successfully: " + users.size() + " users");
            return true;

        } catch (IOException e) {
            System.err.println("Error saving users to file: " + e.getMessage());  // FIXED: Correct message
            e.printStackTrace();
            return false;
        } finally {
            closeStreams(objectOut, fileOut);
        }
    }

    // ==================== ELECTION METHODS ====================

    /**
     * Load elections from file
     * @return List of elections, or empty list if file doesn't exist
     */
    public List<Election> loadElections() {
        FileInputStream fileIn = null;
        ObjectInputStream objectIn = null;

        try {
            fileIn = new FileInputStream(ELECTIONS_FILE_PATH);
            objectIn = new ObjectInputStream(fileIn);

            @SuppressWarnings("unchecked")
            List<Election> loadedElections = (List<Election>) objectIn.readObject();

            System.out.println("Elections loaded successfully: " + loadedElections.size() + " elections");
            return loadedElections;

        } catch (FileNotFoundException e) {
            System.out.println("Elections file not found. Starting with empty list.");
            return new ArrayList<>();  // Return empty list instead of null
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading elections from file: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();  // Return empty list instead of null
        } finally {
            closeStreams(objectIn, fileIn);
        }
    }

    /**
     * Save elections to file
     * @param elections List of elections to save
     * @return true if successful, false otherwise
     */
    public boolean saveElections(List<Election> elections) {
        if (elections == null) {
            System.err.println("Cannot save null elections list");
            return false;
        }

        FileOutputStream fileOut = null;
        ObjectOutputStream objectOut = null;

        try {
            fileOut = new FileOutputStream(ELECTIONS_FILE_PATH);
            objectOut = new ObjectOutputStream(fileOut);
            objectOut.writeObject(elections);

            System.out.println("Elections saved successfully: " + elections.size() + " elections");
            return true;

        } catch (IOException e) {
            System.err.println("Error saving elections to file: " + e.getMessage());  // FIXED: Correct message
            e.printStackTrace();
            return false;
        } finally {
            closeStreams(objectOut, fileOut);
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Helper method to close streams safely
     */
    private void closeStreams(Closeable... closeables) {
        for (Closeable closeable : closeables) {
            if (closeable != null) {
                try {
                    closeable.close();
                } catch (IOException e) {
                    System.err.println("Error closing stream: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Delete all saved data (for testing/reset)
     */
    public void clearAllData() {
        File usersFile = new File(USERS_FILE_PATH);
        File electionsFile = new File(ELECTIONS_FILE_PATH);

        if (usersFile.exists()) {
            usersFile.delete();
            System.out.println("Users file deleted.");
        }

        if (electionsFile.exists()) {
            electionsFile.delete();
            System.out.println("Elections file deleted.");
        }
    }

    /**
     * Check if data files exist
     */
    public boolean dataExists() {
        File usersFile = new File(USERS_FILE_PATH);
        File electionsFile = new File(ELECTIONS_FILE_PATH);
        return usersFile.exists() || electionsFile.exists();
    }
}