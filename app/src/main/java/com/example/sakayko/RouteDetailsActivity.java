package com.example.sakayko;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sakayko.databinding.ActivityRouteDetailsBinding;
import com.example.sakayko.model.Route;

public class RouteDetailsActivity extends AppCompatActivity {

    private ActivityRouteDetailsBinding binding;
    private Route route;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRouteDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Back button
        binding.btnBack.setOnClickListener(v -> finish());

        // Get selected route
        if (getIntent().hasExtra("ROUTE_DATA")) {
            route = (Route) getIntent().getSerializableExtra("ROUTE_DATA");
        }

        if (route != null) {

            // Display route information
            binding.tvSignboard.setText(route.getSignboard());
            binding.tvRouteName.setText(route.getRouteName());
            binding.tvBoardingPoint.setText(route.getBoardingPoint());
            binding.tvDropOffPoint.setText(route.getDropOffPoint());
            binding.tvSteps.setText(route.getSteps());

            // Show transfer instructions only when needed
            if (route.isTransferRequired()) {
                binding.cardTransfer.setVisibility(View.VISIBLE);
                binding.tvTransferInstructions.setText(
                        route.getTransferInstructions()
                );
            } else {
                binding.cardTransfer.setVisibility(View.GONE);
            }

            // Open map with selected route
            binding.btnViewOnMap.setOnClickListener(v -> {
                Intent intent = new Intent(
                        RouteDetailsActivity.this,
                        MapActivity.class
                );

                intent.putExtra("FOCUS_ROUTE", route);
                startActivity(intent);
            });

            // Open Save Trip screen with selected route
            binding.btnSaveTrip.setOnClickListener(v -> {
                Intent intent = new Intent(
                        RouteDetailsActivity.this,
                        AddEditTripActivity.class
                );

                intent.putExtra("PREFILL_ROUTE", route);
                startActivity(intent);
            });
        }
    }
}
