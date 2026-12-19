package com.paratn.patient.models;

import java.util.Date;

/**
 * Demande de rendez-vous (document appointment_requests/{id}).
 * Champs identiques à AppointmentRequest.java de l'appli professionnelle.
 */
public class AppointmentRequest {
    private String id;
    private String patientId;
    private String professionalId;
    private String patientName;
    private String patientPhone;
    private String patientEmail;
    private String patientAddress;
    private String requestedService;
    private Date requestedDate;
    private PreferredPeriod preferredPeriod;
    private AppointmentType appointmentType;
    private String message;
    private RequestStatus status;
    private Date createdAt;
    private Date proposedDate;
    private PreferredPeriod proposedPeriod;
    private String proposalStatus; // PENDING / ACCEPTED_BY_PATIENT / DECLINED_BY_PATIENT
    private String appointmentId;

    // Champs pratiques pour l'affichage (remplis côté client, pas dans Firestore)
    private String professionalFullName;
    private String professionalSpecialty;

    public AppointmentRequest() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getProfessionalId() {
        return professionalId;
    }

    public void setProfessionalId(String professionalId) {
        this.professionalId = professionalId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
    }

    public String getPatientEmail() {
        return patientEmail;
    }

    public void setPatientEmail(String patientEmail) {
        this.patientEmail = patientEmail;
    }

    public String getPatientAddress() {
        return patientAddress;
    }

    public void setPatientAddress(String patientAddress) {
        this.patientAddress = patientAddress;
    }

    public String getRequestedService() {
        return requestedService;
    }

    public void setRequestedService(String requestedService) {
        this.requestedService = requestedService;
    }

    public Date getRequestedDate() {
        return requestedDate;
    }

    public void setRequestedDate(Date requestedDate) {
        this.requestedDate = requestedDate;
    }

    public PreferredPeriod getPreferredPeriod() {
        return preferredPeriod;
    }

    public void setPreferredPeriod(PreferredPeriod preferredPeriod) {
        this.preferredPeriod = preferredPeriod;
    }

    public AppointmentType getAppointmentType() {
        return appointmentType;
    }

    public void setAppointmentType(AppointmentType appointmentType) {
        this.appointmentType = appointmentType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getProposedDate() {
        return proposedDate;
    }

    public void setProposedDate(Date proposedDate) {
        this.proposedDate = proposedDate;
    }

    public PreferredPeriod getProposedPeriod() {
        return proposedPeriod;
    }

    public void setProposedPeriod(PreferredPeriod proposedPeriod) {
        this.proposedPeriod = proposedPeriod;
    }

    public String getProposalStatus() {
        return proposalStatus;
    }

    public void setProposalStatus(String proposalStatus) {
        this.proposalStatus = proposalStatus;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
    }

    public String getProfessionalFullName() {
        return professionalFullName;
    }

    public void setProfessionalFullName(String professionalFullName) {
        this.professionalFullName = professionalFullName;
    }

    public String getProfessionalSpecialty() {
        return professionalSpecialty;
    }

    public void setProfessionalSpecialty(String professionalSpecialty) {
        this.professionalSpecialty = professionalSpecialty;
    }

    /** Une contre-proposition en attente de réponse du patient. */
    public boolean hasPendingProposal() {
        return com.paratn.patient.utils.Constants.PROPOSAL_PENDING.equals(proposalStatus);
    }
}
