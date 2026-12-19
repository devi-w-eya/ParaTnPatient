package com.paratn.patient.data;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.paratn.patient.models.AppointmentRequest;
import com.paratn.patient.models.AppointmentType;
import com.paratn.patient.models.PreferredPeriod;
import com.paratn.patient.utils.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Création et suivi des demandes de rendez-vous.
 *
 * Écrit EXACTEMENT la liste de champs que firestore.rules autorise pour une création
 * par le patient (hasOnly([...])) : un champ en trop ou en moins fait refuser l'écriture
 * entière, sans détail d'erreur côté client au-delà de PERMISSION_DENIED.
 */
public class RequestRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Crée une nouvelle demande. patientId DOIT être request.auth.uid (vérifié par
     * les règles) ; createdAt DOIT être l'heure serveur, jamais new Date() côté client.
     */
    public void createRequest(String patientId, String professionalId, String patientName,
                               String patientPhone, String patientEmail, String patientAddress,
                               String requestedService, java.util.Date requestedDate,
                               PreferredPeriod preferredPeriod, AppointmentType appointmentType,
                               String message, final RepositoryCallback<String> cb) {

        Map<String, Object> data = new HashMap<>();
        data.put(Constants.F_PATIENT_ID, patientId);
        data.put(Constants.F_PROFESSIONAL_ID, professionalId);
        data.put(Constants.F_PATIENT_NAME, patientName);
        data.put(Constants.F_PATIENT_PHONE, patientPhone);
        data.put(Constants.F_PATIENT_EMAIL, patientEmail);
        data.put(Constants.F_PATIENT_ADDRESS, patientAddress);
        data.put(Constants.F_REQUESTED_SERVICE, requestedService);
        data.put(Constants.F_REQUESTED_DATE, requestedDate);
        data.put(Constants.F_PREFERRED_PERIOD, preferredPeriod.name());
        data.put(Constants.F_APPOINTMENT_TYPE, appointmentType.name());
        data.put(Constants.F_MESSAGE, message);
        data.put(Constants.F_STATUS, Constants.STATUS_NEW);
        data.put(Constants.F_CREATED_AT, FieldValue.serverTimestamp());

        db.collection(Constants.COL_REQUESTS)
                .add(data)
                .addOnSuccessListener(ref -> cb.onSuccess(ref.getId()))
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }

    /** Lecture ponctuelle d'une seule demande (écran de détail). */
    public void getById(String requestId, final RepositoryCallback<AppointmentRequest> cb) {
        db.collection(Constants.COL_REQUESTS).document(requestId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        cb.onSuccess(FirestoreMapper.toAppointmentRequest(doc));
                    } else {
                        cb.onError("Demande introuvable.");
                    }
                })
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }

    /**
     * Écoute en temps réel toutes les demandes du patient connecté. Appeler
     * ListenerRegistration.remove() dans onDestroyView()/onStop() pour ne pas fuir
     * (même règle que RequestsFragment côté pro).
     */
    public ListenerRegistration listenForPatient(String patientId, final RequestListener listener) {
        return db.collection(Constants.COL_REQUESTS)
                .whereEqualTo(Constants.F_PATIENT_ID, patientId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        listener.onError(mapError(error));
                        return;
                    }
                    List<AppointmentRequest> results = new ArrayList<>();
                    if (snapshot != null) {
                        for (QueryDocumentSnapshot doc : snapshot) {
                            results.add(FirestoreMapper.toAppointmentRequest(doc));
                        }
                    }
                    // Tri par date de création en mémoire, le plus récent en premier
                    // (pas d'orderBy dans la requête, comme côté pro : pas d'index composé nécessaire).
                    results.sort((a, b) -> {
                        if (a.getCreatedAt() == null || b.getCreatedAt() == null) return 0;
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    });
                    listener.onChanged(results);
                });
    }

    /**
     * Réponse du patient à une contre-proposition de date. C'est le SEUL champ que
     * le patient peut modifier après création (branche (b) de la règle d'update).
     */
    public void respondToProposal(String requestId, boolean accepted, final RepositoryCallback<Void> cb) {
        String newStatus = accepted ? Constants.PROPOSAL_ACCEPTED_BY_PATIENT : Constants.PROPOSAL_DECLINED_BY_PATIENT;
        Map<String, Object> data = new HashMap<>();
        data.put(Constants.F_PROPOSAL_STATUS, newStatus);
        data.put(Constants.F_UPDATED_AT, FieldValue.serverTimestamp());

        db.collection(Constants.COL_REQUESTS).document(requestId)
                .update(data)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }

    private String mapError(Exception e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("PERMISSION_DENIED")) {
            return "Accès refusé par les règles de sécurité. Vérifie les noms de champs envoyés.";
        }
        return msg == null ? "Une erreur est survenue." : msg;
    }
}
