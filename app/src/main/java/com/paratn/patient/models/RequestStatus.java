package com.paratn.patient.models;

/**
 * Cycle de vie d'une demande, identique à celui de l'appli professionnelle :
 * NEW -> VIEWED -> CONTACTED -> ACCEPTED / REFUSED -> CLOSED.
 * Le patient ne peut jamais écrire ce champ directement après la création
 * (seule la création pose status = NEW ; tout le reste est écrit par le cabinet).
 */
public enum RequestStatus {
    NEW("Nouvelle"),
    VIEWED("Vue"),
    CONTACTED("Contactée"),
    ACCEPTED("Acceptée"),
    REFUSED("Refusée"),
    CLOSED("Clôturée");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static RequestStatus fromString(String raw) {
        if (raw != null) {
            for (RequestStatus s : values()) {
                if (s.name().equalsIgnoreCase(raw.trim())) return s;
            }
        }
        return NEW;
    }

    /** Vrai tant que le cabinet peut encore agir sur la demande. */
    public boolean isOpen() {
        return this == NEW || this == VIEWED || this == CONTACTED;
    }
}
