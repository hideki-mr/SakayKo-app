
package com.example.sakayko;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sakayko.adapter.SavedTripsAdapter;
import com.example.sakayko.databinding.ActivitySavedTripsBinding;
import com.example.sakayko.model.SavedTrip;
import com.example.sakayko.util.FirebaseUtil;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SavedTripsActivity extends AppCompatActivity {

    private ActivitySavedTripsBinding binding;

    private DatabaseReference userTripsRef;
    private CollectionReference userTripsCollection;

    private SavedTripsAdapter adapter;

    private List<SavedTrip> savedTripList;

    private ValueEventListener valueEventListener;
    private ListenerRegistration firestoreListener;

    // Keep data from both databases separately.
    private final Map<String, SavedTrip> realtimeTrips = new HashMap<>();
    private final Map<String, SavedTrip> firestoreTrips = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySavedTripsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please log in first",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = currentUser.getUid();

        // Realtime Database
        userTripsRef = FirebaseUtil.getUserTripsRef(userId);

        // Cloud Firestore
        userTripsCollection =
                FirebaseUtil.getUserTripsCollection(userId);

        savedTripList = new ArrayList<>();

        // Set up adapter actions.
        adapter = new SavedTripsAdapter(
                savedTripList,
                new SavedTripsAdapter.OnSavedTripActionListener() {

                    @Override
                    public void onEdit(SavedTrip trip) {
                        Intent intent = new Intent(
                                SavedTripsActivity.this,
                                AddEditTripActivity.class
                        );

                        intent.putExtra("EDIT_TRIP", trip);
                        startActivity(intent);
                    }

                    @Override
                    public void onDelete(SavedTrip trip) {
                        showDeleteConfirmationDialog(trip);
                    }
                }
        );

        // RecyclerView
        binding.rvSavedTrips.setLayoutManager(
                new LinearLayoutManager(this)
        );

        binding.rvSavedTrips.setAdapter(adapter);

        // Add trip buttons
        binding.fabAddTrip.setOnClickListener(v -> {
            startActivity(new Intent(
                    SavedTripsActivity.this,
                    AddEditTripActivity.class
            ));
        });

        binding.btnEmptyAddTrip.setOnClickListener(v -> {
            startActivity(new Intent(
                    SavedTripsActivity.this,
                    AddEditTripActivity.class
            ));
        });

        loadSavedTrips();

        // Copy old trips into Firestore once.
        migrateOldTripsToFirestore(userId);
    }

    private void loadSavedTrips() {

        binding.progressBar.setVisibility(View.VISIBLE);

        // Listen to Realtime Database.
        valueEventListener = new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                realtimeTrips.clear();

                for (DataSnapshot tripSnapshot :
                        snapshot.getChildren()) {

                    SavedTrip trip =
                            tripSnapshot.getValue(SavedTrip.class);

                    if (trip != null) {

                        String tripId = tripSnapshot.getKey();

                        if (tripId != null) {
                            trip.setTripId(tripId);
                            realtimeTrips.put(tripId, trip);
                        }
                    }
                }

                updateDisplayedTrips();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                binding.progressBar.setVisibility(View.GONE);

                Toast.makeText(
                        SavedTripsActivity.this,
                        "Realtime Database error: "
                                + error.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        };

        userTripsRef.addValueEventListener(valueEventListener);

        // Listen to Cloud Firestore.
        firestoreListener = userTripsCollection.addSnapshotListener(
                (snapshot, error) -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (error != null) {

                        binding.progressBar.setVisibility(View.GONE);

                        Toast.makeText(
                                SavedTripsActivity.this,
                                "Firestore error: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    if (snapshot == null) {
                        return;
                    }

                    firestoreTrips.clear();

                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {

                        SavedTrip trip =
                                document.toObject(SavedTrip.class);

                        if (trip != null) {

                            String tripId = document.getId();

                            trip.setTripId(tripId);

                            firestoreTrips.put(tripId, trip);
                        }
                    }

                    updateDisplayedTrips();
                }
        );
    }

    // Combine both databases without showing duplicate trips.
    private void updateDisplayedTrips() {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        Map<String, SavedTrip> combinedTrips = new HashMap<>();

        // Add Realtime Database trips first.
        combinedTrips.putAll(realtimeTrips);

        // Compare Firestore copies using their timestamps.
        for (Map.Entry<String, SavedTrip> entry :
                firestoreTrips.entrySet()) {

            String tripId = entry.getKey();
            SavedTrip firestoreTrip = entry.getValue();

            SavedTrip realtimeTrip = combinedTrips.get(tripId);

            if (realtimeTrip == null ||
                    firestoreTrip.getTimestamp()
                            >= realtimeTrip.getTimestamp()) {

                combinedTrips.put(tripId, firestoreTrip);
            }
        }

        savedTripList.clear();
        savedTripList.addAll(combinedTrips.values());

        // Newest trips appear first.
        Collections.sort(
                savedTripList,
                (trip1, trip2) ->
                        Long.compare(
                                trip2.getTimestamp(),
                                trip1.getTimestamp()
                        )
        );

        adapter.updateList(savedTripList);

        binding.progressBar.setVisibility(View.GONE);

        if (savedTripList.isEmpty()) {

            binding.rvSavedTrips.setVisibility(View.GONE);
            binding.layoutEmpty.setVisibility(View.VISIBLE);

        } else {

            binding.rvSavedTrips.setVisibility(View.VISIBLE);
            binding.layoutEmpty.setVisibility(View.GONE);
        }
    }

    // One-time migration of existing Realtime Database trips.
    private void migrateOldTripsToFirestore(String userId) {

        FirebaseUtil.getFirestore()
                .collection("users")
                .document(userId)
                .collection("metadata")
                .document("savedTripsMigration")
                .get()
                .addOnSuccessListener(marker -> {

                    // Migration already completed.
                    if (marker.exists()) {
                        return;
                    }

                    // Read old saved trips from Realtime Database.
                    userTripsRef.get()
                            .addOnSuccessListener(snapshot -> {

                                List<Task<Void>> migrationTasks =
                                        new ArrayList<>();

                                for (DataSnapshot tripSnapshot :
                                        snapshot.getChildren()) {

                                    SavedTrip trip =
                                            tripSnapshot.getValue(
                                                    SavedTrip.class
                                            );

                                    if (trip == null) {
                                        continue;
                                    }

                                    String tripId =
                                            tripSnapshot.getKey();

                                    if (tripId == null) {
                                        continue;
                                    }

                                    trip.setTripId(tripId);

                                    // Do not overwrite an existing
                                    // Firestore trip.
                                    Task<Void> copyTask =
                                            userTripsCollection
                                                    .document(tripId)
                                                    .get()
                                                    .continueWithTask(task -> {

                                                        if (!task.isSuccessful()) {
                                                            throw task.getException();
                                                        }

                                                        DocumentSnapshot existing =
                                                                task.getResult();

                                                        if (existing != null &&
                                                                !existing.exists()) {

                                                            return userTripsCollection
                                                                    .document(tripId)
                                                                    .set(trip);
                                                        }

                                                        return Tasks.forResult(null);
                                                    });

                                    migrationTasks.add(copyTask);
                                }

                                // Mark migration complete only if
                                // every required copy succeeds.
                                Tasks.whenAll(migrationTasks)
                                        .addOnSuccessListener(result -> {

                                            Map<String, Object> markerData =
                                                    new HashMap<>();

                                            markerData.put(
                                                    "completed",
                                                    true
                                            );

                                            markerData.put(
                                                    "completedAt",
                                                    System.currentTimeMillis()
                                            );

                                            FirebaseUtil.getFirestore()
                                                    .collection("users")
                                                    .document(userId)
                                                    .collection("metadata")
                                                    .document("savedTripsMigration")
                                                    .set(markerData);
                                        })
                                        .addOnFailureListener(e -> {

                                            if (!isFinishing() &&
                                                    !isDestroyed()) {

                                                Toast.makeText(
                                                        SavedTripsActivity.this,
                                                        "Some old trips could not be migrated: "
                                                                + e.getMessage(),
                                                        Toast.LENGTH_LONG
                                                ).show();
                                            }
                                        });
                            })
                            .addOnFailureListener(e -> {

                                if (!isFinishing() && !isDestroyed()) {

                                    Toast.makeText(
                                            SavedTripsActivity.this,
                                            "Could not read old trips: "
                                                    + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            });
                })
                .addOnFailureListener(e -> {

                    if (!isFinishing() && !isDestroyed()) {

                        Toast.makeText(
                                SavedTripsActivity.this,
                                "Migration check failed: "
                                        + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void showDeleteConfirmationDialog(SavedTrip trip) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Saved Trip")
                .setMessage(
                        "Are you sure you want to delete '"
                                + trip.getTripName() + "'?"
                )
                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> deleteTrip(trip)
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Delete the same trip from both databases.
    private void deleteTrip(SavedTrip trip) {

        String tripId = trip.getTripId();

        if (tripId == null || tripId.isEmpty()) {

            Toast.makeText(
                    this,
                    "Invalid trip ID",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Task<Void> realtimeTask =
                userTripsRef.child(tripId).removeValue();

        Task<Void> firestoreTask =
                userTripsCollection.document(tripId).delete();

        Tasks.whenAllComplete(realtimeTask, firestoreTask)
                .addOnCompleteListener(task -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    boolean realtimeSuccess =
                            realtimeTask.isSuccessful();

                    boolean firestoreSuccess =
                            firestoreTask.isSuccessful();

                    if (realtimeSuccess && firestoreSuccess) {

                        Toast.makeText(
                                SavedTripsActivity.this,
                                "Trip deleted from both databases!",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else if (realtimeSuccess) {

                        Toast.makeText(
                                SavedTripsActivity.this,
                                "Deleted from Realtime Database, "
                                        + "but Firestore failed: "
                                        + getErrorMessage(firestoreTask),
                                Toast.LENGTH_LONG
                        ).show();

                    } else if (firestoreSuccess) {

                        Toast.makeText(
                                SavedTripsActivity.this,
                                "Deleted from Firestore, "
                                        + "but Realtime Database failed: "
                                        + getErrorMessage(realtimeTask),
                                Toast.LENGTH_LONG
                        ).show();

                    } else {

                        Toast.makeText(
                                SavedTripsActivity.this,
                                "Failed to delete from both databases.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private String getErrorMessage(Task<Void> task) {

        if (task.getException() != null) {
            return task.getException().getMessage();
        }

        return "Unknown error";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (userTripsRef != null && valueEventListener != null) {
            userTripsRef.removeEventListener(valueEventListener);
        }

        if (firestoreListener != null) {
            firestoreListener.remove();
        }
    }
}
