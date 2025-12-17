package com.voting.service;

import com.voting.model.election.Candidate;
import com.voting.model.election.Election;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;

import java.util.List;
import java.util.Map;

public interface IDashboardService {

    long getVoteCount(String electionId);

    int getCandidateCount(String electionId);

    Map<String, Long> getSystemSummary();

    PieChart generatePieChart(String electionId);

    BarChart generateBarChart(String electionId);

    List<Election> getActiveElectionsSummary();

    Map<Candidate, Long> getDetailedResults(String electionId);

}