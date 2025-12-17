package com.voting.service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggingService {

    //Attributes
    private static final String LOG_DIR = "logs/";
    private static final String LOG_FILE_PATH = LOG_DIR + "application.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    //Constructor
    public LoggingService() {
        File logDirectory = new File(LOG_DIR);
        if (!logDirectory.exists()) {
            logDirectory.mkdirs();
        }
    }

    // --- Public Logging Methods ---

    public void logInfo(String message) {
        writeLog("INFO", message);
    }

    public void logError(String message) {
        writeLog("ERROR", message);
    }

    public void logWarning(String message) {
        writeLog("WARN", message);
    }

    //Private Helper Method

    public void log(String component, String area, String level, String message) {
        // Construct the detailed message format
        String detailedMessage = String.format("[%s:%s] %s", component, area, message);

        // Delegate to the private helper method you already wrote
        writeLog(level, detailedMessage);
    }

    private void writeLog(String level, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logEntry = String.format("[%s] [%s] %s", timestamp, level, message);

        // 1. Output to Console (for immediate feedback)
        if ("ERROR".equals(level)) {
            System.err.println(logEntry); // Use System.err for errors
        } else {
            System.out.println(logEntry);
        }

        try (FileWriter fileWriter = new FileWriter(LOG_FILE_PATH, true); // true = append mode
             PrintWriter printWriter = new PrintWriter(fileWriter)) {

            printWriter.println(logEntry);

        } catch (IOException e) {
            System.err.println("CRITICAL LOGGING FAILURE: Could not write to log file. Error: " + e.getMessage());
        }
    }
}