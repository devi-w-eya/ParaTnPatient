package com.paratn.patient.data;

import com.paratn.patient.models.AppointmentRequest;

import java.util.List;

/** Callback pour un écouteur Firestore en temps réel sur une liste de demandes. */
public interface RequestListener {
    void onChanged(List<AppointmentRequest> requests);

    void onError(String message);
}
