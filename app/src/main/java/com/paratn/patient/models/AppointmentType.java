package com.paratn.patient.models;

/** Lieu du rendez-vous. Valeurs identiques à celles de l'appli professionnelle. */
public enum AppointmentType {
    CABINET("Cabinet"),
    HOME("Domicile");

    private final String label;

    AppointmentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static AppointmentType fromString(String raw) {
        if (raw != null) {
            for (AppointmentType t : values()) {
                if (t.name().equalsIgnoreCase(raw.trim())) return t;
            }
        }
        return CABINET;
    }
}
