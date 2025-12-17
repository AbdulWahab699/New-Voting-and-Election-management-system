package com.voting.gui;

import com.voting.service.FileStorageService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import com.voting.model.election.Candidate;
import com.voting.model.election.Election;
import com.voting.model.election.ElectionStatus;
import com.voting.model.user.Role;
import com.voting.model.user.Voter;
import com.voting.model.voting.ResultManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainApplication extends Application {

    // System components
    private ResultManager resultManager;
    private FileStorageService fileStorage;
    private List<Election> allElections;  // Store all elections
    private Election currentElection;     // Crrently selected election


    // UI Components
    private Stage primaryStage;

    // Current logged in voter (for voter dashboard)
    private Voter currentVoter;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        // Initialize system
        initializeSystem();
        primaryStage.setTitle("Voting & Election Management System");
        // Show login screen first
        showLoginScreen();

        primaryStage.show();
    }

    private void initializeSystem() {
        resultManager = new ResultManager();
        fileStorage = new FileStorageService();
        allElections = new ArrayList<>();
        loadDataFromFiles();
    }
    /**
     * Load saved data from files when application starts
     * Logic: Check if data files exist -> Load elections -> Restore current election
     */
    /**
     * Load saved data from files when application starts
     * Logic: Load ALL elections from file -> Store in allElections list
     */
    //
    private void loadDataFromFiles() {
        try {
            // Check if any data files exist
            if (fileStorage.dataExists()) {
                System.out.println("Found existing data files. Loading...");

                // Load ALL saved elections
                List<Election> savedElections = fileStorage.loadElections();

                // Check if we successfully loaded any elections
                if (savedElections != null && !savedElections.isEmpty()) {
                    allElections = savedElections;

                    System.out.println("Successfully loaded " + allElections.size() + " election(s)");

                    // Print info about each election
                    for (int i = 0; i < allElections.size(); i++) {
                        Election election = allElections.get(i);
                        System.out.println("\n Election " + (i + 1) + ":");
                        System.out.println("   - Name: " + election.getName());
                        System.out.println("   - ID: " + election.getElectionId());
                        System.out.println("   - Status: " + election.getStatus());
                        System.out.println("   - Candidates: " + election.getCandidates().size());
                        System.out.println("   - Voters: " + election.getVoters().size());

                        long votedCount = election.getVoters().stream()
                                .filter(Voter::getHasVoted)
                                .count();
                        System.out.println("   - Votes cast: " + votedCount);
                    }

                    // Don't automatically select an election
                    // Let admin choose which one to work with
                    currentElection = null;

                } else {
                    System.out.println("No elections found in data files.");
                    allElections = new ArrayList<>();
                }
            } else {
                System.out.println("No previous data found. Starting fresh.");
                allElections = new ArrayList<>();
            }
        } catch (Exception e) {
            System.err.println("❌ Error loading data: " + e.getMessage());
            e.printStackTrace();
            allElections = new ArrayList<>();  // Start with empty list

            showThemedAlert("Load Error",
                    "Could not load previous data. Starting with a fresh session.",
                    Alert.AlertType.WARNING);
        }
    }

    //save current election data then save all election to file

    private void saveDataToFiles() {
        try {
            System.out.println("Saving all election data...");
            if (allElections == null) {
                allElections = new ArrayList<>();
            }

            boolean success = fileStorage.saveElections(allElections);

            if (success) {
                System.out.println(" All election data saved successfully!");
                System.out.println("   - Total elections: " + allElections.size());
            } else {
                System.err.println("❌ Failed to save data!");
                showThemedAlert("Save Error",
                        "Could not save data. Changes may be lost.",
                        Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            System.err.println("❌ Error saving data: " + e.getMessage());
            e.printStackTrace();

            showThemedAlert("Save Error",
                    "An error occurred while saving: " + e.getMessage(),
                    Alert.AlertType.ERROR);
        }
    }

    //Login Screen

    private void showLoginScreen() {
        // Left side layout
        VBox leftBox = new VBox(15);
        leftBox.setPadding(new Insets(20, 50, 20, 50));
        leftBox.setAlignment(Pos.CENTER_LEFT);

        // Title section
        Label titleLabel = new Label("VOTING SYSTEM");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("Election Management Portal");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");

        VBox titleBox = new VBox(5);
        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        // Login/Signup buttons
        HBox h1 = new HBox(20);
        Button loginBtn = new Button("Login");
        loginBtn.setPadding(new Insets(5, 20, 5, 20));
        loginBtn.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: white;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;"
        );

        // Role selection
        Label l1 = new Label("Who you are?");
        l1.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        final String[] selectedRole = {""};

        HBox h2 = new HBox(10);
        Button voterBtn = new Button("Voter");
        voterBtn.setPadding(new Insets(5, 15, 5, 15));
        voterBtn.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #ddd;" +
                        "-fx-border-width: 1;" +
                        "-fx-background-color: white;"
        );

        Button adminBtn = new Button("Admin");
        adminBtn.setPadding(new Insets(5, 15, 5, 15));
        adminBtn.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #ddd;" +
                        "-fx-border-width: 1;" +
                        "-fx-background-color: white;"
        );

        Button auditorBtn = new Button("Auditor");
        auditorBtn.setPadding(new Insets(5, 15, 5, 15));
        auditorBtn.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #ddd;" +
                        "-fx-border-width: 1;" +
                        "-fx-background-color: white;"
        );
        h2.getChildren().addAll(voterBtn, adminBtn, auditorBtn);

        // Next button
        Button nextBtn = new Button("Next");
        nextBtn.setPadding(new Insets(8, 40, 8, 40));
        nextBtn.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: white;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #FF9800;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(nextBtn);

        // Role button handlers
        voterBtn.setOnAction(e -> {
            selectedRole[0] = "VOTER";
            voterBtn.setStyle(
                    "-fx-background-radius: 10;" +
                            "-fx-border-radius: 10;" +
                            "-fx-border-color: #4CAF50;" +
                            "-fx-border-width: 2;" +
                            "-fx-background-color: #E8F5E9;"
            );
        });

        adminBtn.setOnAction(e -> {
            selectedRole[0] = "ADMIN";
            adminBtn.setStyle(
                    "-fx-background-radius: 10;" +
                            "-fx-border-radius: 10;" +
                            "-fx-border-color: #2196F3;" +
                            "-fx-border-width: 2;" +
                            "-fx-background-color: #E3F2FD;"
            );
        });

        auditorBtn.setOnAction(e -> {
            selectedRole[0] = "AUDITOR";
            auditorBtn.setStyle(
                    "-fx-background-radius: 10;" +
                            "-fx-border-radius: 10;" +
                            "-fx-border-color: #FF9800;" +
                            "-fx-border-width: 2;" +
                            "-fx-background-color: #FFF3E0;"
            );

        });

        leftBox.getChildren().addAll(titleBox, h1, l1, h2, buttonBox);

        // VOTER LOGIN SCENE
        VBox voterbox = new VBox(15);
        voterbox.setPadding(new Insets(40));
        voterbox.setAlignment(Pos.CENTER);
        voterbox.setStyle("-fx-background-color: linear-gradient(to bottom,#ffffff,#ffea8f)");

        Label voterTitle = new Label("Voter Login");
        voterTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Label username = new Label("Username");
        TextField usernameField = new TextField();
        usernameField.setPrefWidth(250);
        usernameField.setPrefHeight(30);
        usernameField.setPromptText("Enter your username");

        Label password = new Label("Password");
        PasswordField passwordField = new PasswordField();
        passwordField.setPrefWidth(250);
        passwordField.setPrefHeight(30);
        passwordField.setPromptText("Enter your password");

        Button voterLogin = new Button("Login");
        voterLogin.setPadding(new Insets(8, 40, 8, 40));
        voterLogin.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        Button voterBack = new Button("Back");
        voterBack.setPadding(new Insets(5, 20, 5, 20));
        voterBack.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #95a5a6;" +
                        "-fx-text-fill: white;"
        );

        voterbox.getChildren().addAll(voterTitle, username, usernameField, password, passwordField, voterLogin, voterBack);

        // ADMIN LOGIN SCENE
        VBox adminbox = new VBox(15);
        adminbox.setPadding(new Insets(40));
        adminbox.setAlignment(Pos.CENTER);
        adminbox.setStyle("-fx-background-color: linear-gradient(to bottom,#ffffff,#ffea8f)");

        Label adminTitle = new Label("Admin Login");
        adminTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Label admin = new Label("Admin ID");
        TextField adminField = new TextField();
        adminField.setPrefWidth(250);
        adminField.setPrefHeight(30);
        adminField.setPromptText("Enter admin ID");

        Label adminpassword = new Label("Password");
        PasswordField adminpasswordField = new PasswordField();
        adminpasswordField.setPrefWidth(250);
        adminpasswordField.setPrefHeight(30);
        adminpasswordField.setPromptText("Enter password");

        Button adminLogin = new Button("Login");
        adminLogin.setPadding(new Insets(8, 40, 8, 40));
        adminLogin.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #2196F3;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        Button adminBack = new Button("Back");
        adminBack.setPadding(new Insets(5, 20, 5, 20));
        adminBack.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #95a5a6;" +
                        "-fx-text-fill: white;"
        );

        adminbox.getChildren().addAll(adminTitle, admin, adminField, adminpassword, adminpasswordField, adminLogin, adminBack);

        // AUDITOR LOGIN SCENE
        VBox auditorbox = new VBox(15);
        auditorbox.setPadding(new Insets(40));
        auditorbox.setAlignment(Pos.CENTER);
        auditorbox.setStyle("-fx-background-color: linear-gradient(to bottom,#ffffff,#ffea8f)");

        Label auditorTitle = new Label("Auditor Login");
        auditorTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        Label auditor = new Label("Auditor ID");
        TextField auditorField = new TextField();
        auditorField.setPrefWidth(250);
        auditorField.setPrefHeight(30);
        auditorField.setPromptText("Enter auditor ID");

        Label auditorpassword = new Label("Password");
        PasswordField auditorpasswordField = new PasswordField();
        auditorpasswordField.setPrefWidth(250);
        auditorpasswordField.setPrefHeight(30);
        auditorpasswordField.setPromptText("Enter password");

        Button auditorLogin = new Button("Login");
        auditorLogin.setPadding(new Insets(8, 40, 8, 40));
        auditorLogin.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #FF9800;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        Button auditorBack = new Button("Back");
        auditorBack.setPadding(new Insets(5, 20, 5, 20));
        auditorBack.setStyle(
                "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 0;" +
                        "-fx-background-color: #95a5a6;" +
                        "-fx-text-fill: white;"
        );

        auditorbox.getChildren().addAll(auditorTitle, auditor, auditorField, auditorpassword, auditorpasswordField, auditorLogin, auditorBack);

        Scene voterScene = new Scene(voterbox, 1100, 650);
        Scene adminScene = new Scene(adminbox, 1100, 650);
        Scene auditorScene = new Scene(auditorbox, 1100, 650);

        // Right side - Image
        VBox imageBox = new VBox();
        imageBox.setAlignment(Pos.CENTER);
        imageBox.setPadding(new Insets(20));
        imageBox.setPrefWidth(350);
        imageBox.setPrefHeight(450);
        imageBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);"
        );

        // Add ImageView instead of emoji
        ImageView imageView = new ImageView();
        Image image = new Image(getClass().getResourceAsStream("/VoteImage.png"));
        imageView.setImage(image);
        imageView.setFitWidth(350); // Match the box width
        imageView.setFitHeight(450); // Match the box height
        imageView.setPreserveRatio(false); // Fill the entire box
        imageView.setSmooth(true); // Smooth scaling

        imageBox.getChildren().add(imageView);

        // Main layout
        BorderPane root = new BorderPane();
        root.setLeft(leftBox);
        root.setRight(imageBox);
        BorderPane.setMargin(imageBox, new Insets(20));
        root.setStyle("-fx-background-color: linear-gradient(to bottom,#ffffff,#ffea8f)");

        Scene mainScene = new Scene(root, 1100, 650);

        // Button handlers
        nextBtn.setOnAction(e -> {
            if (selectedRole[0].isEmpty()) {
                showThemedAlert("Error", "Please select a role first!", Alert.AlertType.ERROR);
                return;
            }

            switch (selectedRole[0]) {
                case "VOTER":
                    primaryStage.setScene(voterScene);
                    primaryStage.setTitle("Voter Login");
                    break;
                case "ADMIN":
                    primaryStage.setScene(adminScene);
                    primaryStage.setTitle("Admin Login");
                    break;
                case "AUDITOR":
                    primaryStage.setScene(auditorScene);
                    primaryStage.setTitle("Auditor Login");
                    break;
            }
        });

        // Voter login handler
        voterLogin.setOnAction(e -> {
            String username1 = usernameField.getText();
            String pass = passwordField.getText();

            if (username1.isEmpty() || pass.isEmpty()) {
                showThemedAlert("Error", "Please enter username and password.", Alert.AlertType.ERROR);
                return;
            }

            //  Search for voter across ALL elections
            Voter foundVoter = null;
            for (Election election : allElections) {
                for (Voter voter : election.getVoters()) {
                    if (voter.getUsername().equals(username1) && voter.verifyPassword(pass)) {
                        foundVoter = voter;
                        break;
                    }
                }
                if (foundVoter != null) break;
            }

            if (foundVoter != null) {
                showVoterElectionSelection(foundVoter);
            } else {
                showThemedAlert("Error", "Invalid credentials or voter not found.", Alert.AlertType.ERROR);
            }
        });

        // Admin login handler
        adminLogin.setOnAction(e -> {
            String adminId = adminField.getText();
            String pass = adminpasswordField.getText();

            if (!adminId.isEmpty() && !pass.isEmpty() && (adminId.equalsIgnoreCase("Wahab")&& pass.equalsIgnoreCase("123") || adminId.equalsIgnoreCase("Shafay")&& pass.equalsIgnoreCase("123"))) {
                showElectionSelectionDialog();
            } else {
                showThemedAlert("Error", "Please enter Valid admin ID and password.", Alert.AlertType.ERROR);
            }
        });

        // Auditor login handler
        auditorLogin.setOnAction(e -> {
            String auditorId = auditorField.getText();
            String pass = auditorpasswordField.getText();

            if (!auditorId.isEmpty() && !pass.isEmpty() && (auditorId.equalsIgnoreCase("Wahab")&& pass.equalsIgnoreCase("123") || auditorId.equalsIgnoreCase("Shafay")&& pass.equalsIgnoreCase("123"))) {
                showAuditorDashboard();
            } else {
                showThemedAlert("Error", "Please enter Valid auditor ID and password.", Alert.AlertType.ERROR);
            }
        });

        // Back button handlers
        voterBack.setOnAction(e -> primaryStage.setScene(mainScene));
        adminBack.setOnAction(e -> primaryStage.setScene(mainScene));
        auditorBack.setOnAction(e -> primaryStage.setScene(mainScene));

        primaryStage.setScene(mainScene);
        primaryStage.setTitle("Voting System - Login");
    }

  // Admin dashboard
    private void showAdminDashboard() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #f5f5dc, #ffe4b5);");

        // Left Sidebar
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #f5deb3; -fx-padding: 20 0 0 0;");

        Label sidebarTitle = new Label(" Welcome  Admin");
        sidebarTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        sidebarTitle.setPadding(new Insets(20, 20, 30, 20));
        sidebarTitle.setStyle("-fx-text-fill: #8B4513;");

        Button dashboardBtn = createSidebarButton("Dashboard", true);
        Button manageElectionsBtn = createSidebarButton("Create Elections", false);
        Button candidatesBtn = createSidebarButton("Candidates", false);
        Button votersBtn = createSidebarButton("Voters", false);
        Button resultsBtn = createSidebarButton("Results", false);
        Button switchElectionBtn = createSidebarButton("Switch Election", false);


        // Button actions
        dashboardBtn.setOnAction(e -> showAdminDashboard());
        manageElectionsBtn.setOnAction(e -> showCreateElectionDialog());
        candidatesBtn.setOnAction(e -> showManageCandidatesDialog());
        votersBtn.setOnAction(e -> showManageVotersDialog());
        resultsBtn.setOnAction(e -> showResultsDialog());
        switchElectionBtn.setOnAction(e -> showElectionSelectionDialog());

        sidebar.getChildren().addAll(sidebarTitle, dashboardBtn,switchElectionBtn,manageElectionsBtn,
                candidatesBtn, votersBtn, resultsBtn);

        // Top bar with title and logout
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setStyle("-fx-background-color: rgba(245, 222, 179, 0.7);");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        // Show which election is selected
        String electionInfo = currentElection != null ?
                "Admin Dashboard - " + currentElection.getName() :
                "Admin Dashboard - No Election Selected";

        Label titleLabel = new Label(electionInfo);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: #DC143C;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 5;" +
                        "-fx-padding: 8 20 8 20;"
        );
        logoutBtn.setOnAction(e -> showLoginScreen());

        topBar.getChildren().addAll(titleLabel, spacer, logoutBtn);

        // Center content with statistics cards
        VBox centerContent = new VBox(15);
        centerContent.setPadding(new Insets(20, 30, 20, 30));

        // Statistics cards in grid
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(25);
        statsGrid.setVgap(25);
        statsGrid.setAlignment(Pos.CENTER);

        // Calculate statistics
        int totalElections = allElections.size();
        int totalCandidates = currentElection != null ? currentElection.getCandidates().size() : 0;
        int totalVoters = currentElection != null ? currentElection.getVoters().size() : 0;
        long activeElections = allElections.stream()
                .filter(Election::isRunning)
                .count();
        long votedCount = currentElection != null ? currentElection.getVoters().stream()
                .filter(Voter::getHasVoted).count() : 0;

        // Create stat cards
        VBox totalElectionsCard = createStatCard("Total Elections", String.valueOf(totalElections), "#E3F2FD");
        VBox candidatesCard = createStatCard("Candidates", String.valueOf(totalCandidates), "#E8F5E9");
        VBox partiesCard = createStatCard("No. of Parties", String.valueOf(totalCandidates), "#FFF3E0");
        VBox registeredVotersCard = createStatCard("Registered Voters", String.valueOf(totalVoters), "#F3E5F5");
        VBox activeElectionsCard = createStatCard("Active Elections", String.valueOf(activeElections), "#E0F2F1");
        VBox votedCard = createStatCard("Votes Cast", String.valueOf(votedCount), "#FCE4EC");

        statsGrid.add(totalElectionsCard, 0, 0);
        statsGrid.add(candidatesCard, 1, 0);
        statsGrid.add(partiesCard, 2, 0);
        statsGrid.add(registeredVotersCard, 0, 1);
        statsGrid.add(activeElectionsCard, 1, 1);
        statsGrid.add(votedCard, 2, 1);

        // Quick actions section
        VBox actionsBox = new VBox(15);
        actionsBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");

        Label actionsTitle = new Label("Quick Actions");
        actionsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        actionsTitle.setStyle("-fx-text-fill: #8B4513;");

        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        Button createElectionBtn = createActionButton("Create Election", "#4CAF50");
        Button manageCandidatesBtn = createActionButton("Add Candidates", "#2196F3");
        Button registerVotersBtn = createActionButton("Register Voters", "#FF9800");
        Button startElectionBtn = createActionButton("Start Election", "#9C27B0");
        Button endElectionBtn = createActionButton("End Election", "#F44336");

        createElectionBtn.setOnAction(e -> showCreateElectionDialog());
        manageCandidatesBtn.setOnAction(e -> showManageCandidatesDialog());
        registerVotersBtn.setOnAction(e -> showManageVotersDialog());
        startElectionBtn.setOnAction(e -> startElection());
        endElectionBtn.setOnAction(e -> endElection());

        actionButtons.getChildren().addAll(createElectionBtn, manageCandidatesBtn,
                registerVotersBtn, startElectionBtn, endElectionBtn);

        actionsBox.getChildren().addAll(actionsTitle, actionButtons);

        // Current election info
        VBox electionInfoBox = new VBox(10);
        electionInfoBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");

        Label infoTitle = new Label("Current Election Status");
        infoTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        infoTitle.setStyle("-fx-text-fill: #8B4513;");

        Label infoContent = new Label();
        infoContent.setFont(Font.font("Arial", 10));
        infoContent.setWrapText(true);

        if (currentElection != null) {
            String status = currentElection.getStatus().toString();

            infoContent.setText(
                    "Election: " + currentElection.getName() + "\n" +
                            "ID: " + currentElection.getElectionId() + "\n" +
                            "Status: " + status + "\n" +
                            "Start Date: " + currentElection.getStartDate() + "\n" +
                            "End Date: " + currentElection.getEndDate()
            );
        } else {
            infoContent.setText("No election created yet.\nCreate a new election to get started.");
        }

        electionInfoBox.getChildren().addAll(infoTitle, infoContent);

        centerContent.getChildren().addAll(statsGrid, actionsBox, electionInfoBox);

        mainLayout.setLeft(sidebar);
        mainLayout.setTop(topBar);
        mainLayout.setCenter(centerContent);

        Scene scene = new Scene(mainLayout, 1100, 650);
        primaryStage.setScene(scene);
    }

    //SideBarButton
    private Button createSidebarButton(String text, boolean isActive) {
        Button button = new Button(text);
        button.setPrefWidth(220);
        button.setPrefHeight(45);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(10, 10, 10, 30));
        button.setFont(Font.font("Arial", 14));

        if (isActive) {
            button.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.3);" +
                            "-fx-text-fill: #8B4513;" +
                            "-fx-border-color: transparent;" +
                            "-fx-border-width: 0 0 0 4;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;"
            );
        } else {
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-text-fill: #8B4513;" +
                            "-fx-cursor: hand;"
            );
        }

        button.setOnMouseEntered(e -> {
            if (!isActive) {
                button.setStyle(
                        "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                                "-fx-text-fill: #8B4513;" +
                                "-fx-cursor: hand;"
                );
            }
        });

        button.setOnMouseExited(e -> {
            if (!isActive) {
                button.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: #8B4513;" +
                                "-fx-cursor: hand;"
                );
            }
        });

        return button;
    }

   //Voters selection to vote the candidate
    private void showVoterElectionSelection(Voter voter) {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Select Election");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Welcome, " + voter.getName());
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Label subLabel = new Label("Select an election to participate in:");
        subLabel.setFont(Font.font("Arial", 14));
        subLabel.setStyle("-fx-text-fill: #666;");

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setPrefHeight(300);
        scrollPane.setFitToWidth(true);

        VBox electionButtons = new VBox(10);

        // Filter: Only show RUNNING elections where voter is registered
        List<Election> availableElections = allElections.stream()
                .filter(election -> election.getStatus() == ElectionStatus.RUNNING)
                .filter(election -> election.getVoters().contains(voter))
                .collect(java.util.stream.Collectors.toList());

        if (availableElections.isEmpty()) {
            Label noElectionsLabel = new Label(
                    "No active elections available.\n" +
                            "Either there are no running elections,\n" +
                            "or you are not registered for any."
            );
            noElectionsLabel.setFont(Font.font("Arial", 14));
            noElectionsLabel.setStyle("-fx-text-fill: #999;");
            noElectionsLabel.setWrapText(true);
            noElectionsLabel.setAlignment(Pos.CENTER);
            electionButtons.getChildren().add(noElectionsLabel);
        } else {
            for (Election election : availableElections) {
                // Find this voter in the election
                Voter voterInElection = election.getVoters().stream()
                        .filter(v -> v.getUsername().equals(voter.getUsername()))
                        .findFirst()
                        .orElse(null);

                HBox electionRow = new HBox(15);
                electionRow.setPadding(new Insets(15));
                electionRow.setAlignment(Pos.CENTER_LEFT);

                boolean hasVoted = voterInElection != null && voterInElection.getHasVoted();

                electionRow.setStyle(
                        "-fx-background-color: " + (hasVoted ? "#E0E0E0" : "#FFF8DC") + ";" +
                                "-fx-background-radius: 8;" +
                                "-fx-border-color: " + (hasVoted ? "#999" : "#DEB887") + ";" +
                                "-fx-border-radius: 8;" +
                                "-fx-border-width: 1;"
                );

                VBox infoBox = new VBox(5);
                Label nameLabel = new Label(election.getName());
                nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));

                String statusText = hasVoted ? "✓ You have already voted" : "⭕ Not voted yet";
                Label statusLabel = new Label(statusText);
                statusLabel.setFont(Font.font("Arial", 12));
                statusLabel.setStyle("-fx-text-fill: " + (hasVoted ? "#4CAF50" : "#FF9800") + ";");

                Label detailsLabel = new Label(
                        "Candidates: " + election.getCandidates().size() +
                                " | Ends: " + election.getEndDate()
                );
                detailsLabel.setFont(Font.font("Arial", 11));
                detailsLabel.setStyle("-fx-text-fill: #666;");

                infoBox.getChildren().addAll(nameLabel, statusLabel, detailsLabel);

                Region spacer = new Region();
                HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

                Button voteBtn = new Button(hasVoted ? "View Details" : "Vote Now");
                voteBtn.setStyle(
                        "-fx-background-color: " + (hasVoted ? "#95a5a6" : "#4CAF50") + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 5;" +
                                "-fx-padding: 8 20 8 20;" +
                                "-fx-cursor: hand;"
                );

                voteBtn.setOnAction(e -> {
                    currentElection = election;
                    currentVoter = voterInElection;
                    dialogStage.close();
                    showVoterDashboard();
                });

                electionRow.getChildren().addAll(infoBox, spacer, voteBtn);
                electionButtons.getChildren().add(electionRow);
            }
        }

        scrollPane.setContent(electionButtons);

        Button logoutBtn = createThemedButton("Logout", "#DC143C", 150);
        logoutBtn.setOnAction(e -> {
            dialogStage.close();
            showLoginScreen();
        });

        mainBox.getChildren().addAll(titleLabel, subLabel, scrollPane, logoutBtn);

        Scene scene = new Scene(mainBox, 600, 500);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    //Create statistics card
    private VBox createStatCard(String title, String value, String bgColor) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(180);
        card.setPrefHeight(120);
        card.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 20;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);"
        );

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", 13));
        titleLabel.setStyle("-fx-text-fill: #666;");
        titleLabel.setWrapText(true);
        titleLabel.setAlignment(Pos.CENTER);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        valueLabel.setStyle("-fx-text-fill: #333;");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

     //Create action button
    private Button createActionButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 20 10 20;" +
                        "-fx-font-size: 12px;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: derive(" + color + ", -10%);" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 10 20 10 20;" +
                            "-fx-font-size: 12px;" +
                            "-fx-cursor: hand;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 10 20 10 20;" +
                            "-fx-font-size: 12px;" +
                            "-fx-cursor: hand;"
            );
        });

        return button;
    }

    //Voter Dashboard
    private void showVoterDashboard() {
        BorderPane voterLayout = new BorderPane();
        voterLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        // Top bar
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15, 30, 15, 30));
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setStyle("-fx-background-color: rgba(245, 222, 179, 0.7);");

        Label titleLabel = new Label("VOTER PORTAL");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: #DC143C;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8 25 8 25;" +
                        "-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> {
            currentVoter = null;
            showLoginScreen();
        });

        topBar.getChildren().addAll(titleLabel, spacer, logoutBtn);

        // Center content
        VBox centerContent = new VBox(25);
        centerContent.setAlignment(Pos.TOP_CENTER);
        centerContent.setPadding(new Insets(40));

        if (currentElection == null) {
            VBox messageBox = createMessageBox("No Election Available",
                    "There is no election available at this time.\nPlease check back later.", "#FFF3E0");
            centerContent.getChildren().add(messageBox);
        } else if (!currentElection.isRunning()) {
            VBox messageBox = createMessageBox("Election Not Active",
                    "Election Status: " + currentElection.getStatus() +
                            "\n\nThe election is not currently accepting votes.", "#FFE0B2");
            centerContent.getChildren().add(messageBox);
        } else if (currentVoter != null && currentVoter.getHasVoted()) {
            VBox messageBox = createMessageBox("✓ Vote Submitted Successfully!",
                    "Thank you for participating in the election.\n" +
                            "Your vote has been recorded.\n\n" +
                            "Voter: " + currentVoter.getName(), "#E8F5E9");
            centerContent.getChildren().add(messageBox);
        } else {
            VBox votingBox = new VBox(20);
            votingBox.setAlignment(Pos.CENTER);
            votingBox.setMaxWidth(700);
            votingBox.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-background-radius: 15;" +
                            "-fx-padding: 40;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);"
            );

            Label electionName = new Label(currentElection.getName());
            electionName.setFont(Font.font("Arial", FontWeight.BOLD, 24));
            electionName.setStyle("-fx-text-fill: #8B4513;");

            Label voterInfo = new Label("Welcome, " + currentVoter.getName());
            voterInfo.setFont(Font.font("Arial", 16));
            voterInfo.setStyle("-fx-text-fill: #666;");

            Separator separator = new Separator();
            separator.setPrefWidth(600);

            Label instruction = new Label("Select your candidate:");
            instruction.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            instruction.setStyle("-fx-text-fill: #8B4513;");

            VBox candidatesList = new VBox(12);
            candidatesList.setAlignment(Pos.CENTER);
            ToggleGroup candidateGroup = new ToggleGroup();

            for (Candidate candidate : currentElection.getCandidates()) {
                HBox candidateBox = new HBox(20);
                candidateBox.setAlignment(Pos.CENTER_LEFT);
                candidateBox.setPadding(new Insets(15));
                candidateBox.setPrefWidth(600);
                candidateBox.setStyle(
                        "-fx-background-color: #FFF8DC;" +
                                "-fx-background-radius: 10;" +
                                "-fx-border-color: #DEB887;" +
                                "-fx-border-radius: 10;" +
                                "-fx-border-width: 1;"
                );

                RadioButton candidateBtn = new RadioButton();
                candidateBtn.setToggleGroup(candidateGroup);
                candidateBtn.setUserData(candidate);
                candidateBtn.setStyle("-fx-font-size: 14px;");

                VBox candidateInfo = new VBox(5);
                Label nameLabel = new Label(candidate.getName());
                nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
                nameLabel.setStyle("-fx-text-fill: #333;");

                Label partyLabel = new Label(candidate.getParty());
                partyLabel.setFont(Font.font("Arial", 13));
                partyLabel.setStyle("-fx-text-fill: #666;");

                Label symbolLabel = new Label("Symbol: " + candidate.getSymbol());
                symbolLabel.setFont(Font.font("Arial", 12));
                symbolLabel.setStyle("-fx-text-fill: #888;");

                candidateInfo.getChildren().addAll(nameLabel, partyLabel, symbolLabel);

                candidateBox.getChildren().addAll(candidateBtn, candidateInfo);

                // Hover effect
                candidateBox.setOnMouseEntered(e -> {
                    candidateBox.setStyle(
                            "-fx-background-color: #FFEFD5;" +
                                    "-fx-background-radius: 10;" +
                                    "-fx-border-color: #CD853F;" +
                                    "-fx-border-radius: 10;" +
                                    "-fx-border-width: 2;" +
                                    "-fx-cursor: hand;"
                    );
                });

                candidateBox.setOnMouseExited(e -> {
                    candidateBox.setStyle(
                            "-fx-background-color: #FFF8DC;" +
                                    "-fx-background-radius: 10;" +
                                    "-fx-border-color: #DEB887;" +
                                    "-fx-border-radius: 10;" +
                                    "-fx-border-width: 1;"
                    );
                });

                candidateBox.setOnMouseClicked(e -> candidateBtn.setSelected(true));

                candidatesList.getChildren().add(candidateBox);
            }

            Button castVoteBtn = new Button("CAST VOTE");
            castVoteBtn.setPrefWidth(300);
            castVoteBtn.setPrefHeight(45);
            castVoteBtn.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            castVoteBtn.setStyle(
                    "-fx-background-color: #4CAF50;" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;"
            );

            castVoteBtn.setOnMouseEntered(e -> {
                castVoteBtn.setStyle(
                        "-fx-background-color: #45a049;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                );
            });

            castVoteBtn.setOnMouseExited(e -> {
                castVoteBtn.setStyle(
                        "-fx-background-color: #4CAF50;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                );
            });

            castVoteBtn.setOnAction(e -> {
                RadioButton selected = (RadioButton) candidateGroup.getSelectedToggle();
                if (selected != null) {
                    Candidate selectedCandidate = (Candidate) selected.getUserData();
                    confirmAndCastVote(selectedCandidate);
                } else {
                    showThemedAlert("No Selection", "Please select a candidate before casting your vote.", Alert.AlertType.WARNING);
                }
            });

            votingBox.getChildren().addAll(electionName, voterInfo, separator, instruction, candidatesList, castVoteBtn);
            centerContent.getChildren().add(votingBox);
        }

        voterLayout.setTop(topBar);
        voterLayout.setCenter(centerContent);

        Scene scene = new Scene(voterLayout, 900, 700);
        primaryStage.setScene(scene);
    }

    //Auditor Dashboard
    private void showAuditorDashboard() {
        BorderPane auditorLayout = new BorderPane();
        auditorLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #f5f5dc, #ffe4b5);");

        // Top bar
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15, 30, 15, 30));
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setStyle("-fx-background-color: rgba(245, 222, 179, 0.7);");

        Label titleLabel = new Label("AUDITOR PORTAL");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: #DC143C;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8 25 8 25;" +
                        "-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> showLoginScreen());

        topBar.getChildren().addAll(titleLabel, spacer, logoutBtn);

        // Center content
        VBox centerContent = new VBox(25);
        centerContent.setAlignment(Pos.TOP_CENTER);
        centerContent.setPadding(new Insets(50));

        VBox actionsBox = new VBox(20);
        actionsBox.setAlignment(Pos.CENTER);
        actionsBox.setMaxWidth(600);
        actionsBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 15;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);"
        );

        Label welcomeLabel = new Label("Welcome, Auditor");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        welcomeLabel.setStyle("-fx-text-fill: #8B4513;");

        Label descLabel = new Label("Select an action to perform:");
        descLabel.setFont(Font.font("Arial", 14));
        descLabel.setStyle("-fx-text-fill: #666;");

        VBox buttonBox = new VBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button viewResultsBtn = createThemedButton("📊 View Election Results", "#2196F3", 400);
        Button viewStatsBtn = createThemedButton("📈 View Statistics", "#9C27B0", 400);
        Button exportResultsBtn = createThemedButton("📥 Export Results (CSV)", "#FF9800", 400);

        viewResultsBtn.setOnAction(e -> showResultsDialog());
        viewStatsBtn.setOnAction(e -> showElectionStatistics());
        exportResultsBtn.setOnAction(e -> exportResults());

        buttonBox.getChildren().addAll(viewResultsBtn, viewStatsBtn, exportResultsBtn);
        actionsBox.getChildren().addAll(welcomeLabel, descLabel, buttonBox);

        centerContent.getChildren().add(actionsBox);
        auditorLayout.setTop(topBar);
        auditorLayout.setCenter(centerContent);

        Scene scene = new Scene(auditorLayout, 1100, 650);
        primaryStage.setScene(scene);
    }

    //Create Election Dialog
    private void showCreateElectionDialog() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Create New Election");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setAlignment(Pos.TOP_CENTER);
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Create New Election");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER_LEFT);
        formBox.setPadding(new Insets(20));
        formBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);"
        );

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        Label nameLabel = new Label("Election Name:");
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        TextField nameField = new TextField();
        nameField.setPromptText("Enter election name");
        nameField.setPrefWidth(300);
        nameField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        Label idLabel = new Label("Election ID:");
        idLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        TextField idField = new TextField();
        idField.setPromptText("Enter election ID");
        idField.setPrefWidth(300);
        idField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        Label startLabel = new Label("Start Date:");
        startLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        DatePicker startDatePicker = new DatePicker(LocalDate.now());
        startDatePicker.setPrefWidth(300);

        Label endLabel = new Label("End Date:");
        endLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        DatePicker endDatePicker = new DatePicker(LocalDate.now().plusDays(7));
        endDatePicker.setPrefWidth(300);

        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 0, 1);
        grid.add(idLabel, 0, 2);
        grid.add(idField, 0, 3);
        grid.add(startLabel, 0, 4);
        grid.add(startDatePicker, 0, 5);
        grid.add(endLabel, 0, 6);
        grid.add(endDatePicker, 0, 7);

        formBox.getChildren().add(grid);

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button createBtn = createThemedButton("Create Election", "#4CAF50", 150);
        Button cancelBtn = createThemedButton("Cancel", "#95a5a6", 150);

        createBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty() || idField.getText().isEmpty()) {
                showThemedAlert("Error", "Please fill in all fields.", Alert.AlertType.ERROR);
                return;
            }

            // Check if election ID already exists
            String newElectionId = idField.getText();
            boolean idExists = allElections.stream()
                    .anyMatch(election -> election.getElectionId().equals(newElectionId));

            if (idExists) {
                showThemedAlert("Error",
                        "Election ID already exists. Please use a unique ID.",
                        Alert.AlertType.ERROR);
                return;
            }
            Election newElection = new Election(
                    idField.getText(),
                    nameField.getText(),
                    ElectionStatus.PENDING,
                    new ArrayList<>(),
                    new ArrayList<>(),
                    startDatePicker.getValue(),
                    endDatePicker.getValue()
            );

            allElections.add(newElection);
            currentElection = newElection;
            saveDataToFiles();

            showThemedAlert("Success",
                    "Election created successfully!\nTotal elections: " + allElections.size(),
                    Alert.AlertType.INFORMATION);
            dialogStage.close();
            showAdminDashboard();
        });

        cancelBtn.setOnAction(e -> dialogStage.close());

        buttonBox.getChildren().addAll(createBtn, cancelBtn);
        mainBox.getChildren().addAll(titleLabel, formBox, buttonBox);

        Scene scene = new Scene(mainBox, 450, 550);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }


    /**
     * Show dialog to select or create election
     */
    private void showElectionSelectionDialog() {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Select Election");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Election Management");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Label subLabel = new Label("Select an existing election or create a new one:");
        subLabel.setFont(Font.font("Arial", 14));
        subLabel.setStyle("-fx-text-fill: #666;");

        // List of existing elections
        VBox electionsListBox = new VBox(10);
        electionsListBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 20;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);"
        );

        Label listTitle = new Label("Existing Elections (" + allElections.size() + "):");
        listTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setPrefHeight(250);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: white; -fx-border-color: #ddd;");

        VBox electionButtons = new VBox(10);

        if (allElections.isEmpty()) {
            Label noElectionsLabel = new Label("No elections created yet.");
            noElectionsLabel.setFont(Font.font("Arial", 14));
            noElectionsLabel.setStyle("-fx-text-fill: #999;");
            electionButtons.getChildren().add(noElectionsLabel);
        } else {
            for (Election election : allElections) {
                HBox electionRow = new HBox(15);
                electionRow.setPadding(new Insets(15));
                electionRow.setAlignment(Pos.CENTER_LEFT);
                electionRow.setStyle(
                        "-fx-background-color: #FFF8DC;" +
                                "-fx-background-radius: 8;" +
                                "-fx-border-color: #DEB887;" +
                                "-fx-border-radius: 8;" +
                                "-fx-border-width: 1;"
                );

                VBox infoBox = new VBox(5);
                Label nameLabel = new Label(election.getName());
                nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));

                Label detailsLabel = new Label(
                        "ID: " + election.getElectionId() +
                                " | Status: " + election.getStatus() +
                                " | Candidates: " + election.getCandidates().size() +
                                " | Voters: " + election.getVoters().size()
                );
                detailsLabel.setFont(Font.font("Arial", 12));
                detailsLabel.setStyle("-fx-text-fill: #666;");

                infoBox.getChildren().addAll(nameLabel, detailsLabel);

                Region spacer = new Region();
                HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

                Button selectBtn = new Button("Select");
                selectBtn.setStyle(
                        "-fx-background-color: #4CAF50;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 5;" +
                                "-fx-padding: 8 20 8 20;" +
                                "-fx-cursor: hand;"
                );

                Button deleteBtn = new Button("Delete");
                deleteBtn.setStyle(
                        "-fx-background-color: #F44336;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 5;" +
                                "-fx-padding: 8 20 8 20;" +
                                "-fx-cursor: hand;"
                );

                selectBtn.setOnAction(e -> {
                    currentElection = election;
                    System.out.println("✅ Selected election: " + election.getName());
                    dialogStage.close();
                    showAdminDashboard();
                });

                deleteBtn.setOnAction(e -> {
                    // Confirm deletion
                    Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmAlert.setTitle("Confirm Deletion");
                    confirmAlert.setHeaderText("Delete Election?");
                    confirmAlert.setContentText("Are you sure you want to delete: " + election.getName() + "?");

                    confirmAlert.showAndWait().ifPresent(response -> {
                        if (response == ButtonType.OK) {
                            allElections.remove(election);
                            if (currentElection == election) {
                                currentElection = null;
                            }
                            saveDataToFiles();
                            dialogStage.close();
                            showElectionSelectionDialog(); // Refresh the dialog
                        }
                    });
                });

                electionRow.getChildren().addAll(infoBox, spacer, selectBtn, deleteBtn);

                // Hover effect
                electionRow.setOnMouseEntered(e -> {
                    electionRow.setStyle(
                            "-fx-background-color: #FFEFD5;" +
                                    "-fx-background-radius: 8;" +
                                    "-fx-border-color: #CD853F;" +
                                    "-fx-border-radius: 8;" +
                                    "-fx-border-width: 2;"
                    );
                });

                electionRow.setOnMouseExited(e -> {
                    electionRow.setStyle(
                            "-fx-background-color: #FFF8DC;" +
                                    "-fx-background-radius: 8;" +
                                    "-fx-border-color: #DEB887;" +
                                    "-fx-border-radius: 8;" +
                                    "-fx-border-width: 1;"
                    );
                });

                electionButtons.getChildren().add(electionRow);
            }
        }

        scrollPane.setContent(electionButtons);
        electionsListBox.getChildren().addAll(listTitle, scrollPane);

        // Action buttons
        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER);

        Button createNewBtn = createThemedButton("➕ Create New Election", "#2196F3", 200);
        Button closeBtn = createThemedButton("Close", "#95a5a6", 200);

        createNewBtn.setOnAction(e -> {
            dialogStage.close();
            showCreateElectionDialog();
        });

        closeBtn.setOnAction(e -> {
            dialogStage.close();
            showLoginScreen();
        });

        actionButtons.getChildren().addAll(createNewBtn, closeBtn);

        mainBox.getChildren().addAll(titleLabel, subLabel, electionsListBox, actionButtons);

        Scene scene = new Scene(mainBox, 700, 600);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }
    /**
     * MANAGE CANDIDATES DIALOG
     */
    private void showManageCandidatesDialog() {
        if (currentElection == null) {
            showThemedAlert("Error", "Please create an election first.", Alert.AlertType.ERROR);
            return;
        }

        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Manage Candidates");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Manage Candidates");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Label subLabel = new Label("Election: " + currentElection.getName());
        subLabel.setFont(Font.font("Arial", 14));
        subLabel.setStyle("-fx-text-fill: #666;");

        // Add candidate form
        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);"
        );

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        nameField.setPromptText("Candidate Name");
        nameField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField partyField = new TextField();
        partyField.setPromptText("Party Name");
        partyField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField symbolField = new TextField();
        symbolField.setPromptText("Symbol");
        symbolField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField idField = new TextField();
        idField.setPromptText("Candidate ID");
        idField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Party:"), 0, 1);
        grid.add(partyField, 1, 1);
        grid.add(new Label("Symbol:"), 0, 2);
        grid.add(symbolField, 1, 2);
        grid.add(new Label("ID:"), 0, 3);
        grid.add(idField, 1, 3);

        Button addButton = createThemedButton("Add Candidate", "#4CAF50", 200);

        formBox.getChildren().addAll(new Label("Add New Candidate:"), grid, addButton);

        // List current candidates
        Label listTitle = new Label("Current Candidates (" + currentElection.getCandidates().size() + "):");
        listTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        ListView<String> candidatesList = new ListView<>();
        candidatesList.setPrefHeight(200);
        candidatesList.setStyle("-fx-background-radius: 5;");
        updateCandidatesList(candidatesList);

        addButton.setOnAction(e -> {
            if (nameField.getText().isEmpty() || partyField.getText().isEmpty() ||
                    symbolField.getText().isEmpty() || idField.getText().isEmpty()) {
                showThemedAlert("Error", "Please fill in all fields.", Alert.AlertType.ERROR);
                return;
            }

            Candidate candidate = new Candidate(
                    "Profile description",
                    "Achievements",
                    symbolField.getText(),
                    idField.getText(),
                    nameField.getText(),
                    partyField.getText(),
                    symbolField.getText()
            );
            currentElection.addCandidate(candidate);
            saveDataToFiles();
            showThemedAlert("Success", "Candidate added: " + nameField.getText(), Alert.AlertType.INFORMATION);

            nameField.clear();
            partyField.clear();
            symbolField.clear();
            idField.clear();

            updateCandidatesList(candidatesList);
            listTitle.setText("Current Candidates (" + currentElection.getCandidates().size() + "):");
        });

        Button closeBtn = createThemedButton("Close", "#95a5a6", 150);
        closeBtn.setOnAction(e -> dialogStage.close());

        mainBox.getChildren().addAll(titleLabel, subLabel, formBox, listTitle, candidatesList, closeBtn);

        Scene scene = new Scene(mainBox, 500, 700);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    /**
     * MANAGE VOTERS DIALOG
     */
    private void showManageVotersDialog() {
        if (currentElection == null) {
            showThemedAlert("Error", "Please create an election first.", Alert.AlertType.ERROR);
            return;
        }

        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Manage Voters");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Register Voters");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Label subLabel = new Label("Election: " + currentElection.getName());
        subLabel.setFont(Font.font("Arial", 14));
        subLabel.setStyle("-fx-text-fill: #666;");

        VBox formBox = new VBox(15);
        formBox.setPadding(new Insets(20));
        formBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);"
        );

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        nameField.setPromptText("Voter Name");
        nameField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField cnicField = new TextField();
        cnicField.setPromptText("CNIC (13 digits)");
        cnicField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField ageField = new TextField();
        ageField.setPromptText("Age");
        ageField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-background-radius: 5; -fx-padding: 8;");

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("CNIC:"), 0, 1);
        grid.add(cnicField, 1, 1);
        grid.add(new Label("Age:"), 0, 2);
        grid.add(ageField, 1, 2);
        grid.add(new Label("Username:"), 0, 3);
        grid.add(usernameField, 1, 3);
        grid.add(new Label("Password:"), 0, 4);
        grid.add(passwordField, 1, 4);

        Button addButton = createThemedButton("Register Voter", "#4CAF50", 200);

        formBox.getChildren().addAll(new Label("Register New Voter:"), grid, addButton);

        Label listTitle = new Label("Registered Voters (" + currentElection.getVoters().size() + "):");
        listTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        ListView<String> votersList = new ListView<>();
        votersList.setPrefHeight(200);
        votersList.setStyle("-fx-background-radius: 5;");
        updateVotersList(votersList);

        addButton.setOnAction(e -> {
            try {
                if (nameField.getText().isEmpty() || cnicField.getText().isEmpty() ||
                        ageField.getText().isEmpty() || usernameField.getText().isEmpty() ||
                        passwordField.getText().isEmpty()) {
                    showThemedAlert("Error", "Please fill in all fields.", Alert.AlertType.ERROR);
                    return;
                }

                int age = Integer.parseInt(ageField.getText());
                Voter voter = new Voter(
                        nameField.getText(),
                        currentElection.getVoters().size() + 1,
                        usernameField.getText(),
                        passwordField.getText(),
                        Role.Voter,
                        false,
                        age,
                        cnicField.getText()
                );

                if (voter.checkEligibility()) {
                    currentElection.getVoters().add(voter);
                    saveDataToFiles();
                    showThemedAlert("Success", "Voter registered: " + nameField.getText(), Alert.AlertType.INFORMATION);

                    nameField.clear();
                    cnicField.clear();
                    ageField.clear();
                    usernameField.clear();
                    passwordField.clear();

                    updateVotersList(votersList);
                    listTitle.setText("Registered Voters (" + currentElection.getVoters().size() + "):");
                } else {
                    showThemedAlert("Error", "Voter must be 18 or older to be eligible.", Alert.AlertType.ERROR);
                }
            } catch (NumberFormatException ex) {
                showThemedAlert("Error", "Invalid age format. Please enter a number.", Alert.AlertType.ERROR);
            }
        });

        Button closeBtn = createThemedButton("Close", "#95a5a6", 150);
        closeBtn.setOnAction(e -> dialogStage.close());

        mainBox.getChildren().addAll(titleLabel, subLabel, formBox, listTitle, votersList, closeBtn);

        Scene scene = new Scene(mainBox, 500, 700);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    /**
     * SHOW RESULTS DIALOG
     */
    private void showResultsDialog() {
        if (currentElection == null) {
            showThemedAlert("Error", "No election exists.", Alert.AlertType.ERROR);
            return;
        }

        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Election Results");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Election Results");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Label electionLabel = new Label(currentElection.getName());
        electionLabel.setFont(Font.font("Arial", 16));
        electionLabel.setStyle("-fx-text-fill: #666;");

        TextArea resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setPrefSize(600, 400);
        resultsArea.setStyle(
                "-fx-font-family: 'Courier New';" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #DEB887;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 2;"
        );

        String results = resultManager.calculateResults(currentElection);
        resultsArea.setText(results);

        Button closeBtn = createThemedButton("Close", "#95a5a6", 150);
        closeBtn.setOnAction(e -> dialogStage.close());

        mainBox.getChildren().addAll(titleLabel, electionLabel, resultsArea, closeBtn);

        Scene scene = new Scene(mainBox, 700, 600);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    /**
     * SHOW ELECTION STATISTICS
     */
    private void showElectionStatistics() {
        if (currentElection == null) {
            showThemedAlert("Error", "No election exists.", Alert.AlertType.ERROR);
            return;
        }

        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Election Statistics");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Election Statistics");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        VBox statsBox = new VBox(15);
        statsBox.setPadding(new Insets(20));
        statsBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);"
        );

        int totalVoters = currentElection.getVoters().size();
        long votedCount = currentElection.getVoters().stream()
                .filter(Voter::getHasVoted)
                .count();
        int totalCandidates = currentElection.getCandidates().size();
        double turnoutPercentage = totalVoters > 0 ? (votedCount * 100.0 / totalVoters) : 0;

        TextArea statsArea = new TextArea();
        statsArea.setEditable(false);
        statsArea.setPrefSize(500, 350);
        statsArea.setStyle(
                "-fx-font-family: 'Courier New';" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-color: #FFF8DC;" +
                        "-fx-background-radius: 5;"
        );

        StringBuilder stats = new StringBuilder();
        stats.append("╔══════════════════════════════════════════╗\n");
        stats.append("  ELECTION STATISTICS\n");
        stats.append("╚══════════════════════════════════════════╝\n\n");
        stats.append("Election: ").append(currentElection.getName()).append("\n");
        stats.append("Status: ").append(currentElection.getStatus()).append("\n\n");
        stats.append("───────────────────────────────────────────\n");
        stats.append("  VOTER STATISTICS\n");
        stats.append("───────────────────────────────────────────\n");
        stats.append("Total Registered Voters: ").append(totalVoters).append("\n");
        stats.append("Votes Cast: ").append(votedCount).append("\n");
        stats.append("Voters Yet to Vote: ").append(totalVoters - votedCount).append("\n");
        stats.append("Voter Turnout: ").append(String.format("%.2f%%", turnoutPercentage)).append("\n\n");
        stats.append("───────────────────────────────────────────\n");
        stats.append("  CANDIDATE STATISTICS\n");
        stats.append("───────────────────────────────────────────\n");
        stats.append("Total Candidates: ").append(totalCandidates).append("\n\n");

        if (currentElection.getStatus() == ElectionStatus.FINISHED) {
            Candidate winner = resultManager.getWinner(currentElection);
            if (winner != null) {
                stats.append("───────────────────────────────────────────\n");
                stats.append("  WINNER\n");
                stats.append("───────────────────────────────────────────\n");
                stats.append("Winner: ").append(winner.getName()).append("\n");
                stats.append("Party: ").append(winner.getParty()).append("\n");
                stats.append("Votes: ").append(winner.getVoteCount()).append("\n");
            }
        }

        statsArea.setText(stats.toString());
        statsBox.getChildren().add(statsArea);

        Button closeBtn = createThemedButton("Close", "#95a5a6", 150);
        closeBtn.setOnAction(e -> dialogStage.close());

        mainBox.getChildren().addAll(titleLabel, statsBox, closeBtn);

        Scene scene = new Scene(mainBox, 600, 550);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    /**
     * EXPORT RESULTS
     */
    private void exportResults() {
        if (currentElection == null) {
            showThemedAlert("Error", "No election exists.", Alert.AlertType.ERROR);
            return;
        }

        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle("Export Results");

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("Export Results (CSV Format)");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Label infoLabel = new Label("Copy the data below:");
        infoLabel.setFont(Font.font("Arial", 14));
        infoLabel.setStyle("-fx-text-fill: #666;");

        String csvData = resultManager.exportResultsAsCSV(currentElection);

        TextArea csvArea = new TextArea(csvData);
        csvArea.setEditable(false);
        csvArea.setPrefSize(600, 400);
        csvArea.setStyle(
                "-fx-font-family: 'Courier New';" +
                        "-fx-font-size: 11px;" +
                        "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #DEB887;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-width: 2;"
        );

        Button closeBtn = createThemedButton("Close", "#95a5a6", 150);
        closeBtn.setOnAction(e -> dialogStage.close());

        mainBox.getChildren().addAll(titleLabel, infoLabel, csvArea, closeBtn);

        Scene scene = new Scene(mainBox, 700, 550);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    /**
     * Helper methods
     */
    private Button createThemedButton(String text, String color, int width) {
        Button button = new Button(text);
        button.setPrefWidth(width);
        button.setPrefHeight(40);
        button.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(e -> {
            button.setStyle(
                    "-fx-background-color: derive(" + color + ", -15%);" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 8;" +
                            "-fx-font-size: 13px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;"
            );
        });

        button.setOnMouseExited(e -> {
            button.setStyle(
                    "-fx-background-color: " + color + ";" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 8;" +
                            "-fx-font-size: 13px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-cursor: hand;"
            );
        });

        return button;
    }

    private VBox createMessageBox(String title, String message, String bgColor) {
        VBox messageBox = new VBox(15);
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setPadding(new Insets(40));
        messageBox.setMaxWidth(500);
        messageBox.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                        "-fx-background-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5);"
        );

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #333;");

        Label messageLabel = new Label(message);
        messageLabel.setFont(Font.font("Arial", 14));
        messageLabel.setStyle("-fx-text-fill: #666;");
        messageLabel.setWrapText(true);
        messageLabel.setAlignment(Pos.CENTER);

        messageBox.getChildren().addAll(titleLabel, messageLabel);
        return messageBox;
    }

    private void showThemedAlert(String title, String message, Alert.AlertType type) {
        Stage dialogStage = new Stage();
        dialogStage.initOwner(primaryStage);
        dialogStage.setTitle(title);

        VBox mainBox = new VBox(20);
        mainBox.setPadding(new Insets(30));
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        String icon = type == Alert.AlertType.ERROR ? "❌" :
                type == Alert.AlertType.WARNING ? "⚠️" : "✅";

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(48));

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        Label messageLabel = new Label(message);
        messageLabel.setFont(Font.font("Arial", 14));
        messageLabel.setStyle("-fx-text-fill: #666;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);
        messageLabel.setAlignment(Pos.CENTER);

        Button okBtn = createThemedButton("OK", "#4CAF50", 120);
        okBtn.setOnAction(e -> dialogStage.close());

        mainBox.getChildren().addAll(iconLabel, titleLabel, messageLabel, okBtn);

        Scene scene = new Scene(mainBox, 450, 300);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    private void startElection() {
        if (currentElection == null) {
            showThemedAlert("Error", "No election exists.", Alert.AlertType.ERROR);
            return;
        }

        if (currentElection.getCandidates().isEmpty()) {
            showThemedAlert("Error", "Cannot start election without candidates.\nPlease add candidates first.", Alert.AlertType.ERROR);
            return;
        }

        if (currentElection.getVoters().isEmpty()) {
            showThemedAlert("Error", "Cannot start election without voters.\nPlease register voters first.", Alert.AlertType.ERROR);
            return;
        }

        currentElection.setStatus(ElectionStatus.RUNNING);
        saveDataToFiles();
        showThemedAlert("Success", "Election started successfully!\nVoters can now cast their votes.", Alert.AlertType.INFORMATION);
        showAdminDashboard();
    }

    private void endElection() {
        if (currentElection == null) {
            showThemedAlert("Error", "No election exists.", Alert.AlertType.ERROR);
            return;
        }

        if (currentElection.getStatus() != ElectionStatus.RUNNING) {
            showThemedAlert("Error", "Election must be running to end it.\nCurrent status: " + currentElection.getStatus(), Alert.AlertType.ERROR);
            return;
        }

        currentElection.setStatus(ElectionStatus.FINISHED);
        saveDataToFiles();
        showThemedAlert("Success", "Election ended successfully!\nYou can now view the results.", Alert.AlertType.INFORMATION);
        showAdminDashboard();
    }

    private void confirmAndCastVote(Candidate candidate) {
        Stage confirmStage = new Stage();
        confirmStage.initOwner(primaryStage);
        confirmStage.setTitle("Confirm Your Vote");

        VBox confirmBox = new VBox(25);
        confirmBox.setPadding(new Insets(40));
        confirmBox.setAlignment(Pos.CENTER);
        confirmBox.setStyle("-fx-background-color: linear-gradient(to bottom, #ffffff, #ffea8f);");

        Label titleLabel = new Label("⚠️ Confirm Your Vote");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #8B4513;");

        VBox candidateBox = new VBox(10);
        candidateBox.setAlignment(Pos.CENTER);
        candidateBox.setPadding(new Insets(20));
        candidateBox.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #4CAF50;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 10;"
        );

        Label votingForLabel = new Label("You are voting for:");
        votingForLabel.setFont(Font.font("Arial", 14));
        votingForLabel.setStyle("-fx-text-fill: #666;");

        Label candidateName = new Label(candidate.getName());
        candidateName.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        candidateName.setStyle("-fx-text-fill: #333;");

        Label candidateParty = new Label(candidate.getParty());
        candidateParty.setFont(Font.font("Arial", 16));
        candidateParty.setStyle("-fx-text-fill: #666;");

        candidateBox.getChildren().addAll(votingForLabel, candidateName, candidateParty);

        Label warningLabel = new Label("This action cannot be undone.\nAre you sure?");
        warningLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        warningLabel.setStyle("-fx-text-fill: #D32F2F;");
        warningLabel.setWrapText(true);
        warningLabel.setAlignment(Pos.CENTER);

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button confirmBtn = createThemedButton("✓ Confirm Vote", "#4CAF50", 150);
        Button cancelBtn = createThemedButton("✗ Cancel", "#F44336", 150);

        confirmBtn.setOnAction(e -> {
            castVote(candidate);
            confirmStage.close();
        });

        cancelBtn.setOnAction(e -> confirmStage.close());

        buttonBox.getChildren().addAll(confirmBtn, cancelBtn);
        confirmBox.getChildren().addAll(titleLabel, candidateBox, warningLabel, buttonBox);

        Scene scene = new Scene(confirmBox, 450, 400);
        confirmStage.setScene(scene);
        confirmStage.showAndWait();
    }

    private void castVote(Candidate candidate) {
        candidate.addVote();

        if (currentVoter != null) {
            currentVoter.markAsVoted();
        }

        saveDataToFiles();

        showThemedAlert("Vote Submitted!",
                "Your vote has been cast successfully for\n" + candidate.getName() +
                        "\n\nThank you for participating in the election!",
                Alert.AlertType.INFORMATION);

        currentVoter = null;
        showLoginScreen();
    }

    private Voter findVoterByUsername(String username) {
        if (currentElection == null) return null;

        for (Voter voter : currentElection.getVoters()) {
            if (voter.getUsername().equals(username)) {
                return voter;
            }
        }
        return null;
    }

    private void updateCandidatesList(ListView<String> listView) {
        listView.getItems().clear();
        for (Candidate c : currentElection.getCandidates()) {
            listView.getItems().add("👤 " + c.getName() + " - " + c.getParty() + " (" + c.getSymbol() + ")");
        }
    }

    private void updateVotersList(ListView<String> listView) {
        listView.getItems().clear();
        for (Voter v : currentElection.getVoters()) {
            String votedStatus = v.getHasVoted() ? "✓ Voted" : "○ Not Voted";
            listView.getItems().add(v.getName() + " - Age: " + v.getAge() + " - " + votedStatus);
        }
    }


    public static void main(String[] args) {
        launch(args);
    }
}