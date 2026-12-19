package com.paratn.patient.data;

/** Callback générique pour une opération Firestore asynchrone. */
public interface RepositoryCallback<T> {
    void onSuccess(T result);

    void onError(String message);
}
