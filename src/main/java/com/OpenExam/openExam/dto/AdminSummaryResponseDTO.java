package com.OpenExam.openExam.dto;

public class AdminSummaryResponseDTO {
    private long totalAdministrateurs;
    private long totalProfessors;
    private long totalCandidates;
    private long totalExams;
    private long totalEpreuves;
    private long totalCorrections;

    // Constructeur par défaut
    public AdminSummaryResponseDTO() { }

    // Constructeur avec tous les arguments
    public AdminSummaryResponseDTO(long totalAdministrateurs, long totalProfessors, long totalCandidates, long totalExams, long totalEpreuves, long totalCorrections) {
        this.totalAdministrateurs = totalAdministrateurs;
        this.totalProfessors = totalProfessors;
        this.totalCandidates = totalCandidates;
        this.totalExams = totalExams;
        this.totalEpreuves = totalEpreuves;
        this.totalCorrections = totalCorrections;
    }

    // Getters et Setters
    public long getTotalAdministrateurs() { return totalAdministrateurs; }
    public void setTotalAdministrateurs(long totalAdministrateurs) { this.totalAdministrateurs = totalAdministrateurs; }
    public long getTotalProfessors() { return totalProfessors; }
    public void setTotalProfessors(long totalProfessors) { this.totalProfessors = totalProfessors; }
    public long getTotalCandidates() { return totalCandidates; }
    public void setTotalCandidates(long totalCandidates) { this.totalCandidates = totalCandidates; }
    public long getTotalExams() { return totalExams; }
    public void setTotalExams(long totalExams) { this.totalExams = totalExams; }
    public long getTotalEpreuves() { return totalEpreuves; }
    public void setTotalEpreuves(long totalEpreuves) { this.totalEpreuves = totalEpreuves; }
    public long getTotalCorrections() { return totalCorrections; }
    public void setTotalCorrections(long totalCorrections) { this.totalCorrections = totalCorrections; }
}