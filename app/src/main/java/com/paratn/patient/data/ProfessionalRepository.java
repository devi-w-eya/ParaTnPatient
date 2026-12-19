package com.paratn.patient.data;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.paratn.patient.models.Professional;
import com.paratn.patient.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Lecture des professionnels. Contrairement à l'appli professionnelle (qui ne lit
 * que son propre profil par id), celle-ci a besoin d'une vraie recherche — d'où la
 * méthode search(), absente côté pro.
 *
 * search() ne fonctionne QUE si firestore.rules autorise "list" sur professionals
 * (allow list: if resource.data.isVerified == true;) — voir le cahier de construction.
 * Tant que ce n'est pas publié, cette méthode renverra une erreur de permission.
 */
public class ProfessionalRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Recherche par spécialité. Le filtre isVerified==true est obligatoire : c'est
     * lui qui permet à la règle "allow list" de valider la requête. */
    public void searchBySpecialty(String specialty, final RepositoryCallback<List<Professional>> cb) {
        db.collection(Constants.COL_PROFESSIONALS)
                .whereEqualTo(Constants.F_SPECIALTY, specialty)
                .whereEqualTo(Constants.F_IS_VERIFIED, true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Professional> results = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        results.add(FirestoreMapper.toProfessional(doc));
                    }
                    cb.onSuccess(results);
                })
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }
    /** Liste tous les professionnels vérifiés, sans filtre de spécialité.
     * Le filtre isVerified==true reste nécessaire pour satisfaire la règle "allow list". */
    public void getAllVerified(final RepositoryCallback<List<Professional>> cb) {
        db.collection(Constants.COL_PROFESSIONALS)
                .whereEqualTo(Constants.F_IS_VERIFIED, true)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Professional> results = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        results.add(FirestoreMapper.toProfessional(doc));
                    }
                    cb.onSuccess(results);
                })
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }    public void getById(String professionalId, final RepositoryCallback<Professional> cb) {
        db.collection(Constants.COL_PROFESSIONALS).document(professionalId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        cb.onSuccess(FirestoreMapper.toProfessional(doc));
                    } else {
                        cb.onError("Profil introuvable.");
                    }
                })
                .addOnFailureListener(e -> cb.onError(mapError(e)));
    }

    private String mapError(Exception e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("PERMISSION_DENIED")) {
            return "Accès refusé. Vérifie que la règle \"allow list\" sur professionals a bien été publiée.";
        }
        return msg == null ? "Une erreur est survenue." : msg;
    }
}
