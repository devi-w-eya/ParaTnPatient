package com.paratn.patient.utils;

/**
 * Noms des collections et champs Firestore, copiés caractère pour caractère depuis
 * Constants.java du projet "Para.tn-" (com.paratn.professional), pour que les deux
 * applis lisent/écrivent exactement le même schéma.
 *
 * Ne JAMAIS retaper un nom de champ ailleurs dans le code : toujours passer par ces
 * constantes, comme le fait déjà l'appli professionnelle.
 */
public final class Constants {

    private Constants() {
    }

    // ---- Collections ----
    public static final String COL_PROFESSIONALS = "professionals";
    public static final String COL_REQUESTS = "appointment_requests";
    public static final String COL_APPOINTMENTS = "appointments";
    public static final String COL_CONVERSATIONS = "conversations";
    public static final String COL_MESSAGES = "messages"; // conversations/{id}/messages

    // ---- professionals (lecture seule côté patient) ----
    public static final String F_FIRST_NAME = "firstName";
    public static final String F_LAST_NAME = "lastName";
    public static final String F_PHONE = "phone"; // existe dans le document mais JAMAIS affiché au patient
    public static final String F_SPECIALTY = "specialty";
    public static final String F_CABINET_NAME = "cabinetName";
    public static final String F_ADDRESS = "address"; // sert de valeur de "région" par convention (voir cartographie)
    public static final String F_PROFILE_IMAGE_URL = "profileImageUrl";
    public static final String F_IS_VERIFIED = "isVerified";

    // ---- appointment_requests ----
    public static final String F_PROFESSIONAL_ID = "professionalId";
    public static final String F_PATIENT_ID = "patientId";
    public static final String F_PATIENT_NAME = "patientName";
    public static final String F_PATIENT_PHONE = "patientPhone";
    public static final String F_PATIENT_EMAIL = "patientEmail";
    public static final String F_PATIENT_ADDRESS = "patientAddress";
    public static final String F_REQUESTED_SERVICE = "requestedService";
    public static final String F_REQUESTED_DATE = "requestedDate";
    public static final String F_PREFERRED_PERIOD = "preferredPeriod";
    public static final String F_APPOINTMENT_TYPE = "appointmentType";
    public static final String F_MESSAGE = "message";
    public static final String F_STATUS = "status";
    public static final String F_CREATED_AT = "createdAt";
    public static final String F_UPDATED_AT = "updatedAt";
    public static final String F_PROPOSED_DATE = "proposedDate";
    public static final String F_PROPOSED_PERIOD = "proposedPeriod";
    public static final String F_PROPOSAL_STATUS = "proposalStatus";
    public static final String F_APPOINTMENT_ID = "appointmentId";

    // ---- Valeurs de statut (texte exact attendu par les règles et par l'appli pro) ----
    public static final String STATUS_NEW = "NEW";

    public static final String PROPOSAL_PENDING = "PENDING";
    public static final String PROPOSAL_ACCEPTED_BY_PATIENT = "ACCEPTED_BY_PATIENT";
    public static final String PROPOSAL_DECLINED_BY_PATIENT = "DECLINED_BY_PATIENT";

    // ---- Limites de validation (mêmes limites que les règles Firestore) ----
    public static final int MAX_MESSAGE_LENGTH = 1000;

    // ---- Intents ----
    public static final String EXTRA_PROFESSIONAL_ID = "extra_professional_id";
    public static final String EXTRA_REQUEST_ID = "extra_request_id";
}
