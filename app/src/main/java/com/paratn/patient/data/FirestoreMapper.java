package com.paratn.patient.data;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.paratn.patient.models.AppointmentRequest;
import com.paratn.patient.models.AppointmentType;
import com.paratn.patient.models.PreferredPeriod;
import com.paratn.patient.models.Professional;
import com.paratn.patient.models.RequestStatus;
import com.paratn.patient.utils.Constants;

import java.util.Date;

/**
 * Convertit à la main les documents Firestore en objets Java (même approche que
 * FirestoreMapper.java côté professionnel) : aucune annotation magique, donc les
 * noms de champs doivent être exacts (voir Constants.java).
 */
public final class FirestoreMapper {

    private FirestoreMapper() {
    }

    public static Professional toProfessional(DocumentSnapshot doc) {
        Professional p = new Professional();
        p.setId(doc.getId());
        p.setFirstName(doc.getString(Constants.F_FIRST_NAME));
        p.setLastName(doc.getString(Constants.F_LAST_NAME));
        p.setSpecialty(doc.getString(Constants.F_SPECIALTY));
        p.setCabinetName(doc.getString(Constants.F_CABINET_NAME));
        p.setAddress(doc.getString(Constants.F_ADDRESS));
        p.setProfileImageUrl(doc.getString(Constants.F_PROFILE_IMAGE_URL));
        Boolean verified = doc.getBoolean(Constants.F_IS_VERIFIED);
        p.setVerified(verified != null && verified);
        return p;
    }

    public static AppointmentRequest toAppointmentRequest(DocumentSnapshot doc) {
        AppointmentRequest r = new AppointmentRequest();
        r.setId(doc.getId());
        r.setPatientId(doc.getString(Constants.F_PATIENT_ID));
        r.setProfessionalId(doc.getString(Constants.F_PROFESSIONAL_ID));
        r.setPatientName(doc.getString(Constants.F_PATIENT_NAME));
        r.setPatientPhone(doc.getString(Constants.F_PATIENT_PHONE));
        r.setPatientEmail(doc.getString(Constants.F_PATIENT_EMAIL));
        r.setPatientAddress(doc.getString(Constants.F_PATIENT_ADDRESS));
        r.setRequestedService(doc.getString(Constants.F_REQUESTED_SERVICE));
        r.setRequestedDate(toDate(doc.getTimestamp(Constants.F_REQUESTED_DATE)));
        r.setPreferredPeriod(PreferredPeriod.fromString(doc.getString(Constants.F_PREFERRED_PERIOD)));
        r.setAppointmentType(AppointmentType.fromString(doc.getString(Constants.F_APPOINTMENT_TYPE)));
        r.setMessage(doc.getString(Constants.F_MESSAGE));
        r.setStatus(RequestStatus.fromString(doc.getString(Constants.F_STATUS)));
        r.setCreatedAt(toDate(doc.getTimestamp(Constants.F_CREATED_AT)));
        r.setProposedDate(toDate(doc.getTimestamp(Constants.F_PROPOSED_DATE)));
        String proposedPeriodRaw = doc.getString(Constants.F_PROPOSED_PERIOD);
        if (proposedPeriodRaw != null) {
            r.setProposedPeriod(PreferredPeriod.fromString(proposedPeriodRaw));
        }
        r.setProposalStatus(doc.getString(Constants.F_PROPOSAL_STATUS));
        r.setAppointmentId(doc.getString(Constants.F_APPOINTMENT_ID));
        return r;
    }

    private static Date toDate(Timestamp ts) {
        return ts == null ? null : ts.toDate();
    }
}
