package com.paratn.patient.data;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

/**
 * Authentification du patient. Stratégie : connexion anonyme dès l'ouverture de
 * l'appli (pour satisfaire signedIn() dans les règles et permettre de naviguer/
 * chercher sans compte), puis "upgrade" vers un vrai compte e-mail/mot de passe
 * via register(), séparément de signIn() qui sert uniquement à se reconnecter
 * à un compte déjà existant.
 */
public class AuthRepository {

    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    /** Garantit qu'un utilisateur (au moins anonyme) est connecté. */
    public void ensureSignedIn(final RepositoryCallback<FirebaseUser> cb) {
        FirebaseUser current = auth.getCurrentUser();
        if (current != null) {
            cb.onSuccess(current);
            return;
        }
        auth.signInAnonymously()
                .addOnSuccessListener(result -> cb.onSuccess(result.getUser()))
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }

    public boolean isAnonymous() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && user.isAnonymous();
    }

    public String getCurrentUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public String getCurrentEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getEmail();
    }

    /** Écran de connexion : se connecter à un compte e-mail/mot de passe déjà existant. */
    public void signIn(String email, String password, final RepositoryCallback<FirebaseUser> cb) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener((AuthResult result) -> cb.onSuccess(result.getUser()))
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }

    /**
     * Écran d'inscription : crée un vrai compte e-mail/mot de passe. Si une session
     * anonyme existe déjà, on la transforme en vrai compte (linkWithCredential) pour
     * garder le même uid, donc les demandes déjà envoyées restent liées au patient.
     * Sinon (pas de session anonyme, ex. réseau indisponible au lancement), on crée
     * le compte directement.
     */
    public void register(String email, String password, final RepositoryCallback<FirebaseUser> cb) {
        FirebaseUser current = auth.getCurrentUser();
        if (current != null && current.isAnonymous()) {
            AuthCredential credential = EmailAuthProvider.getCredential(email, password);
            current.linkWithCredential(credential)
                    .addOnSuccessListener((AuthResult result) -> cb.onSuccess(result.getUser()))
                    .addOnFailureListener(e -> cb.onError(mapError(e)));
        } else {
            auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener((AuthResult result) -> cb.onSuccess(result.getUser()))
                    .addOnFailureListener(e -> cb.onError(mapError(e)));
        }
    }

    public void signOut() {
        auth.signOut();
    }

    private String mapError(Exception e) {
        // Mapping des cas Firebase les plus courants vers un message français lisible,
        // plutôt que d'afficher e.getMessage() tel quel (souvent en anglais et cryptique,
        // ex. "CONFIGURATION_NOT_FOUND" quand l'auth anonyme n'est pas activée côté console).
        if (e instanceof FirebaseAuthInvalidUserException || e instanceof FirebaseAuthInvalidCredentialsException) {
            return "E-mail ou mot de passe incorrect.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Un compte existe déjà avec cet e-mail.";
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Le mot de passe est trop faible (6 caractères minimum).";
        }
        if (e instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) e).getErrorCode();
            if (code != null && (code.contains("CONFIGURATION_NOT_FOUND") || code.contains("OPERATION_NOT_ALLOWED"))) {
                // Config Firebase manquante côté console (ex. fournisseur Anonyme désactivé) —
                // pas un problème côté patient, donc on ne parle pas de "réseau" ici.
                return "Le service de connexion est momentanément indisponible. Réessaie plus tard.";
            }
        }
        String msg = e.getMessage();
        return msg == null ? "Une erreur est survenue." : msg;
    }
}