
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class SavedTripsActivity extends AppCompatActivity {

    private ActivitySavedTripsBinding binding;
    private DatabaseReference userTripsRef;
    private SavedTripsAdapter adapter;
    private List<SavedTrip> savedTripList;
    private ValueEventListener valueEventListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySavedTripsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Back button
        binding.btnBack.setOnClickListener(v -> finish());

        // Check logged-in user
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get this user's saved trips from Firebase
        userTripsRef = FirebaseUtil.getUserTripsRef(currentUser.getUid());

        savedTripList = new ArrayList<>();

        // Set up adapter actions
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

        // Set up RecyclerView
        binding.rvSavedTrips.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSavedTrips.setAdapter(adapter);

        // Add trip button
        binding.fabAddTrip.setOnClickListener(v -> {
            startActivity(new Intent(
                    SavedTripsActivity.this,
                    AddEditTripActivity.class
            ));
        });

        // Empty state add button
        binding.btnEmptyAddTrip.setOnClickListener(v -> {
            startActivity(new Intent(
                    SavedTripsActivity.this,
                    AddEditTripActivity.class
            ));
        });

        loadSavedTrips();
    }

    private void loadSavedTrips() {

        binding.progressBar.setVisibility(View.VISIBLE);

        valueEventListener = new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                binding.progressBar.setVisibility(View.GONE);
                savedTripList.clear();

                for (DataSnapshot tripSnapshot : snapshot.getChildren()) {

                    SavedTrip trip = tripSnapshot.getValue(SavedTrip.class);

                    if (trip != null) {

                        if (trip.getTripId() == null || trip.getTripId().isEmpty()) {
                            trip.setTripId(tripSnapshot.getKey());
                        }

                        savedTripList.add(trip);
                    }
                }

                adapter.updateList(savedTripList);

                // Show saved trips or empty state
                if (savedTripList.isEmpty()) {

                    binding.rvSavedTrips.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.VISIBLE);

                } else {

                    binding.rvSavedTrips.setVisibility(View.VISIBLE);
                    binding.layoutEmpty.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                binding.progressBar.setVisibility(View.GONE);

                Toast.makeText(
                        SavedTripsActivity.this,
                        "Database error: " + error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        userTripsRef.addValueEventListener(valueEventListener);
    }

    private void showDeleteConfirmationDialog(SavedTrip trip) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Saved Trip")
                .setMessage(
                        "Are you sure you want to delete '"
                                + trip.getTripName() + "'?"
                )
                .setPositiveButton("Delete", (dialog, which) -> deleteTrip(trip))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteTrip(SavedTrip trip) {

        if (trip.getTripId() != null && !trip.getTripId().isEmpty()) {

            userTripsRef.child(trip.getTripId())
                    .removeValue()
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(
                                    SavedTripsActivity.this,
                                    "Trip deleted",
                                    Toast.LENGTH_SHORT
                            ).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(
                                    SavedTripsActivity.this,
                                    "Failed to delete: " + e.getMessage(),
                                    Toast.LENGTH_SHORT
                            ).show()
                    );
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (userTripsRef != null && valueEventListener != null) {
            userTripsRef.removeEventListener(valueEventListener);
        }
    }
}
