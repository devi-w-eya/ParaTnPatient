package com.paratn.patient.models;

/**
 * Vue en lecture seule d'un professionnel (document professionals/{id}).
 * Le patient ne modifie jamais ce document : pas de setters pour écrire vers Firestore.
 * Le champ "phone" existe dans le document réel mais n'est jamais affiché à l'écran
 * (règle du cahier des charges : le profil est consulté sans numéro de téléphone).
 */
public class Professional {
    private String id; // = UID Firebase Auth du professionnel
    private String firstName;
    private String lastName;
    private String specialty;
    private String cabinetName;
    private String address; // utilisé comme valeur de "région" par convention
    private String profileImageUrl;
    private boolean verified;

    public Professional() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getCabinetName() {
        return cabinetName;
    }

    public void setCabinetName(String cabinetName) {
        this.cabinetName = cabinetName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public String getFullName() {
        return ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim();
    }
}
