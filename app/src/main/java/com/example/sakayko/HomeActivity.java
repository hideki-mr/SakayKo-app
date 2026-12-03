
package com.example.sakayko;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.sakayko.databinding.ActivityHomeBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
            return;
        }

        String displayName = currentUser.getDisplayName();

        if (displayName != null && !displayName.trim().isEmpty()) {
            binding.tvWelcomeUser.setText("Kumusta, " + displayName + "!");
        } else {
            binding.tvWelcomeUser.setText("Kumusta, Commuter!");
        }

        String email = currentUser.getEmail();
        binding.tvUserEmail.setText(email != null ? email : "");

        binding.cardLiveMap.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, MapActivity.class))
        );

        binding.cardFindRoute.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, RouteSearchActivity.class))
        );

        binding.cardSavedTrips.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, SavedTripsActivity.class))
        );

        binding.cardCommuteTips.setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, TipsActivity.class))
        );

        binding.btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void showLogoutConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out of SakayKo?")
                .setPositiveButton("Logout", (dialog, which) -> {

                    mAuth.signOut();

                    Toast.makeText(
                            HomeActivity.this,
                            "Logged out successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(
                            HomeActivity.this,
                            LoginActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
