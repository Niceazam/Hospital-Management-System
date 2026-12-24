
package com.hospital.dto;

public class DashboardResponse {

    private Long totalPatients;
    private Long totalDoctors;
    private Long totalAppointments;
    private Long totalPrescriptions;
    private Long totalMedicalRecords;
    private Double totalRevenue;
    private Long pendingBills;

    public DashboardResponse() {
    }

    public DashboardResponse(
            Long totalPatients,
            Long totalDoctors,
            Long totalAppointments,
            Long totalPrescriptions,
            Long totalMedicalRecords,
            Double totalRevenue,
            Long pendingBills) {

        this.totalPatients = totalPatients;
        this.totalDoctors = totalDoctors;
        this.totalAppointments = totalAppointments;
        this.totalPrescriptions = totalPrescriptions;
        this.totalMedicalRecords = totalMedicalRecords;
        this.totalRevenue = totalRevenue;
        this.pendingBills = pendingBills;
    }

    public Long getTotalPatients() {
        return totalPatients;
    }

    public void setTotalPatients(Long totalPatients) {
        this.totalPatients = totalPatients;
    }

    public Long getTotalDoctors() {
        return totalDoctors;
    }

    public void setTotalDoctors(Long totalDoctors) {
        this.totalDoctors = totalDoctors;
    }

    public Long getTotalAppointments() {
        return totalAppointments;
    }

    public void setTotalAppointments(Long totalAppointments) {
        this.totalAppointments = totalAppointments;
    }

    public Long getTotalPrescriptions() {
        return totalPrescriptions;
    }

    public void setTotalPrescriptions(Long totalPrescriptions) {
        this.totalPrescriptions = totalPrescriptions;
    }

    public Long getTotalMedicalRecords() {
        return totalMedicalRecords;
    }

    public void setTotalMedicalRecords(Long totalMedicalRecords) {
        this.totalMedicalRecords = totalMedicalRecords;
    }

    public Double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(Double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public Long getPendingBills() {
        return pendingBills;
    }

    public void setPendingBills(Long pendingBills) {
        this.pendingBills = pendingBills;
    }
}
