package com.example.sakayko.util;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseUtil {

    private static final String RTDB_ASIA = "https://sakayko-jeepney-guide-default-rtdb.asia-southeast1.firebasedatabase.app";
    private static final String RTDB_US = "https://sakayko-jeepney-guide-default-rtdb.firebaseio.com";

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

    public static DatabaseReference getUserTripsRef(String userId) {
        return getDatabaseRef().child("users").child(userId).child("savedTrips");
    }
}
