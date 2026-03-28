package me.nipun.primevetclinic.listener;

public interface FirestoreCallback<T> {
    void onCallback(T data);
}
