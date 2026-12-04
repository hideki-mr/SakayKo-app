
package com.example.sakayko.util;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseUtil {

    private static final String RTDB_ASIA =
            "https://sakayko-jeepney-guide-default-rtdb.asia-southeast1.firebasedatabase.app";

    private static final String RTDB_US =
            "https://sakayko-jeepney-guide-default-rtdb.firebaseio.com";

    // Realtime Database
    public static DatabaseReference getDatabaseRef() {
        try {
            return FirebaseDatabase.getInstance().getReference();
        } catch (Exception e) {
            try {
                return FirebaseDatabase.getInstance(RTDB_ASIA).getReference();
            } catch (Exception ex) {
                return FirebaseDatabase.getInstance(RTDB_US).getReference();
            }
        }
    }

    // Realtime Database: user's saved trips
    public static DatabaseReference getUserTripsRef(String userId) {
        return getDatabaseRef()
                .child("users")
                .child(userId)
                .child("savedTrips");
    }

    // Cloud Firestore
    public static FirebaseFirestore getFirestore() {
        return FirebaseFirestore.getInstance();
    }

    // Cloud Firestore: user's saved trips
    public static CollectionReference getUserTripsCollection(String userId) {
        return getFirestore()
                .collection("users")
                .document(userId)
                .collection("savedTrips");
    }
}
