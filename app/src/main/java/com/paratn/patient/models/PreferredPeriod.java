package com.paratn.patient.models;

/** Période préférée du patient. Valeurs identiques à celles de l'appli professionnelle. */
public enum PreferredPeriod {
    MORNING("Matin"),
    AFTERNOON("Après-midi"),
    EVENING("Soir");

    private final String label;

    PreferredPeriod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static PreferredPeriod fromString(String raw) {
        if (raw != null) {
            for (PreferredPeriod p : values()) {
                if (p.name().equalsIgnoreCase(raw.trim())) return p;
            }
        }
        return null;
    }
}
