
package com.example.sakayko;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sakayko.databinding.ActivityAddEditTripBinding;
import com.example.sakayko.model.Route;
import com.example.sakayko.model.SavedTrip;
import com.example.sakayko.util.FirebaseUtil;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.firestore.CollectionReference;

public class AddEditTripActivity extends AppCompatActivity {

    private ActivityAddEditTripBinding binding;

    private DatabaseReference userTripsRef;
    private CollectionReference userTripsCollection;

    private SavedTrip existingTrip;
    private boolean isEditMode = false;
    private String transferInstructions = "";

    // Keeps the same ID when retrying a partially failed save.
    private String pendingTripId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityAddEditTripBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please log in first",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = currentUser.getUid();

        // Realtime Database reference
        userTripsRef = FirebaseUtil.getUserTripsRef(userId);

        // Firestore collection reference
        userTripsCollection =
                FirebaseUtil.getUserTripsCollection(userId);

        if (getIntent().hasExtra("EDIT_TRIP")) {

            isEditMode = true;
            existingTrip = (SavedTrip)
                    getIntent().getSerializableExtra("EDIT_TRIP");

            if (existingTrip != null) {
                transferInstructions =
                        existingTrip.getTransferInstructions();

                pendingTripId = existingTrip.getTripId();
            }

        } else if (getIntent().hasExtra("PREFILL_ROUTE")) {

            Route prefillRoute = (Route)
                    getIntent().getSerializableExtra("PREFILL_ROUTE");

            if (prefillRoute != null) {

                transferInstructions =
                        prefillRoute.getTransferInstructions();

                binding.etTripName.setText(prefillRoute.getRouteName());
                binding.etRouteName.setText(prefillRoute.getSignboard());
                binding.etOrigin.setText(prefillRoute.getBoardingPoint());
                binding.etDestination.setText(prefillRoute.getDropOffPoint());
                binding.etSteps.setText(prefillRoute.getSteps());

                binding.cbTransferRequired.setChecked(
                        prefillRoute.isTransferRequired()
                );

                if (prefillRoute.isTransferRequired()) {
                    binding.etNotes.setText(
                            "Transfer Guidance: "
                                    + prefillRoute.getTransferInstructions()
                    );
                }
            }
        }

        if (isEditMode && existingTrip != null) {

            binding.tvHeaderTitle.setText("Edit Saved Trip");
            binding.btnSave.setText("Update Saved Trip");

            binding.etTripName.setText(existingTrip.getTripName());
            binding.etRouteName.setText(existingTrip.getRouteName());
            binding.etOrigin.setText(existingTrip.getOrigin());
            binding.etDestination.setText(existingTrip.getDestination());
            binding.etSteps.setText(existingTrip.getSteps());
            binding.etNotes.setText(existingTrip.getNotes());

            binding.cbTransferRequired.setChecked(
                    existingTrip.isTransferRequired()
            );
        }

        binding.btnSave.setOnClickListener(v -> saveTrip());
    }

    private void saveTrip() {

        String tripName = binding.etTripName.getText().toString().trim();
        String routeName = binding.etRouteName.getText().toString().trim();
        String origin = binding.etOrigin.getText().toString().trim();
        String destination =
                binding.etDestination.getText().toString().trim();
        String steps = binding.etSteps.getText().toString().trim();
        String notes = binding.etNotes.getText().toString().trim();

        boolean transferRequired =
                binding.cbTransferRequired.isChecked();

        // Validate trip name
        if (TextUtils.isEmpty(tripName)) {
            binding.tilTripName.setError("Trip label is required");
            return;
        } else {
            binding.tilTripName.setError(null);
        }

        // Validate origin
        if (TextUtils.isEmpty(origin)) {
            binding.tilOrigin.setError("Origin landmark is required");
            return;
        } else {
            binding.tilOrigin.setError(null);
        }

        // Validate destination
        if (TextUtils.isEmpty(destination)) {
            binding.tilDestination.setError("Destination landmark is required");
            return;
        } else {
            binding.tilDestination.setError(null);
        }

        binding.btnSave.setEnabled(false);

        // Generate one shared ID for both databases.
        if (pendingTripId == null) {
            pendingTripId = userTripsRef.push().getKey();
        }

        if (pendingTripId == null) {
            Toast.makeText(this, "Failed to generate database key",
                    Toast.LENGTH_SHORT).show();

            binding.btnSave.setEnabled(true);
            return;
        }

        String tripId = pendingTripId;

        SavedTrip savedTrip = new SavedTrip(
                tripId,
                tripName,
                origin,
                destination,
                routeName,
                routeName,
                steps,
                transferRequired,
                transferInstructions,
                notes,
                System.currentTimeMillis()
        );

        // Save to Realtime Database.
        Task<Void> realtimeTask =
                userTripsRef.child(tripId).setValue(savedTrip);

        // Save the same trip to Cloud Firestore.
        Task<Void> firestoreTask =
                userTripsCollection.document(tripId).set(savedTrip);

        // Wait until both database operations finish.
        Tasks.whenAllComplete(realtimeTask, firestoreTask)
                .addOnCompleteListener(task -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    boolean realtimeSuccess =
                            realtimeTask.isSuccessful();

                    boolean firestoreSuccess =
                            firestoreTask.isSuccessful();

                    binding.btnSave.setEnabled(true);

                    if (realtimeSuccess && firestoreSuccess) {

                        Toast.makeText(
                                AddEditTripActivity.this,
                                isEditMode
                                        ? "Trip updated in both databases!"
                                        : "Trip saved in both databases!",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else if (realtimeSuccess) {

                        Toast.makeText(
                                AddEditTripActivity.this,
                                "Saved in Realtime Database, but Firestore failed: "
                                        + getErrorMessage(firestoreTask),
                                Toast.LENGTH_LONG
                        ).show();

                    } else if (firestoreSuccess) {

                        Toast.makeText(
                                AddEditTripActivity.this,
                                "Saved in Firestore, but Realtime Database failed: "
                                        + getErrorMessage(realtimeTask),
                                Toast.LENGTH_LONG
                        ).show();

                    } else {

                        Toast.makeText(
                                AddEditTripActivity.this,
                                "Both database saves failed. Please try again.",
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
}
