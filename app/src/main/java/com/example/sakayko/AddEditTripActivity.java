
package com.example.sakayko;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sakayko.databinding.ActivityAddEditTripBinding;
import com.example.sakayko.model.Route;
import com.example.sakayko.model.SavedTrip;
import com.example.sakayko.util.FirebaseUtil;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;

public class AddEditTripActivity extends AppCompatActivity {

    private ActivityAddEditTripBinding binding;
    private DatabaseReference userTripsRef;
    private SavedTrip existingTrip;
    private boolean isEditMode = false;
    private String transferInstructions = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityAddEditTripBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnBack.setOnClickListener(v -> finish());

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userTripsRef = FirebaseUtil.getUserTripsRef(currentUser.getUid());

        if (getIntent().hasExtra("EDIT_TRIP")) {

            isEditMode = true;
            existingTrip = (SavedTrip) getIntent().getSerializableExtra("EDIT_TRIP");

            if (existingTrip != null) {
                transferInstructions = existingTrip.getTransferInstructions();
            }

        } else if (getIntent().hasExtra("PREFILL_ROUTE")) {

            Route prefillRoute = (Route) getIntent().getSerializableExtra("PREFILL_ROUTE");

            if (prefillRoute != null) {
                transferInstructions = prefillRoute.getTransferInstructions();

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
                            "Transfer Guidance: " + prefillRoute.getTransferInstructions()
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
        String destination = binding.etDestination.getText().toString().trim();
        String steps = binding.etSteps.getText().toString().trim();
        String notes = binding.etNotes.getText().toString().trim();

        boolean transferRequired = binding.cbTransferRequired.isChecked();

        if (TextUtils.isEmpty(tripName)) {
            binding.tilTripName.setError("Trip label is required");
            return;
        } else {
            binding.tilTripName.setError(null);
        }

        if (TextUtils.isEmpty(origin)) {
            binding.tilOrigin.setError("Origin landmark is required");
            return;
        } else {
            binding.tilOrigin.setError(null);
        }

        if (TextUtils.isEmpty(destination)) {
            binding.tilDestination.setError("Destination landmark is required");
            return;
        } else {
            binding.tilDestination.setError(null);
        }

        binding.btnSave.setEnabled(false);

        String tripId;

        if (isEditMode && existingTrip != null) {
            tripId = existingTrip.getTripId();
        } else {
            tripId = userTripsRef.push().getKey();
        }

        if (tripId == null) {
            Toast.makeText(this, "Failed to generate database key", Toast.LENGTH_SHORT).show();
            binding.btnSave.setEnabled(true);
            return;
        }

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

        userTripsRef.child(tripId).setValue(savedTrip, (error, ref) -> {

            if (isFinishing() || isDestroyed()) return;

            if (error != null) {

                binding.btnSave.setEnabled(true);

                Toast.makeText(
                        AddEditTripActivity.this,
                        "Failed to save: " + error.getMessage(),
                        Toast.LENGTH_LONG
                ).show();

            } else {

                Toast.makeText(
                        AddEditTripActivity.this,
                        isEditMode ? "Trip updated!" : "Trip saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            }
        });
    }
}
