package com.example.sakayko;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sakayko.databinding.ActivityMapBinding;
import com.example.sakayko.model.Route;
import com.example.sakayko.repository.RouteRepository;
import com.example.sakayko.view.DavaoRouteMapView;

import java.util.ArrayList;
import java.util.List;

public class MapActivity extends AppCompatActivity {

    private ActivityMapBinding binding;
    private DavaoRouteMapView davaoMapView;

    private List<Route> allRoutes;
    private Route selectedRoute;

    private boolean isBottomSheetCollapsed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        org.osmdroid.config.Configuration.getInstance()
                .setUserAgentValue("SakayKo/1.0 (com.example.sakayko)");

        binding = ActivityMapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Load all available routes
        allRoutes = RouteRepository.getAllRoutes();

        // Set up the custom Davao route map
        davaoMapView = binding.davaoMapView;
        davaoMapView.setRoutes(allRoutes);

        // Back button
        binding.btnBack.setOnClickListener(v -> finish());

        // Select a route from the map
        davaoMapView.setOnRouteNodeSelectedListener(route -> {
            if (route != null) {
                focusOnRoute(route);
            }
        });

        // Expand or collapse route details
        binding.layoutDragHandle.setOnClickListener(v -> toggleBottomSheet());

        // Map zoom controls
        binding.fabZoomIn.setOnClickListener(v -> davaoMapView.zoomIn());
        binding.fabZoomOut.setOnClickListener(v -> davaoMapView.zoomOut());

        // Reset map view
        binding.fabMyLocation.setOnClickListener(v -> resetMapView());
        binding.btnRecenter.setOnClickListener(v -> resetMapView());

        // Save selected route
        binding.btnSaveCurrentRoute.setOnClickListener(v -> {

            if (selectedRoute == null) {
                return;
            }

            Intent intent = new Intent(
                    MapActivity.this,
                    AddEditTripActivity.class
            );

            intent.putExtra("PREFILL_ROUTE", selectedRoute);
            startActivity(intent);
        });

        // Search and filter setup
        setupSearchAndFilterUI();

        // Focus on a requested route if provided
        if (getIntent().hasExtra("FOCUS_ROUTE")) {

            Route focusedRoute =
                    (Route) getIntent().getSerializableExtra("FOCUS_ROUTE");

            if (focusedRoute != null) {
                focusOnRoute(focusedRoute);
            }

        } else if (!allRoutes.isEmpty()) {

            focusOnRoute(allRoutes.get(0));
        }
    }

    private void setupSearchAndFilterUI() {

        binding.etMapSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {

                String query = s.toString().trim();

                binding.btnClearSearch.setVisibility(
                        query.isEmpty() ? View.GONE : View.VISIBLE
                );

                filterAndDisplayRoutes(query);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etMapSearch.setText("");
            filterAndDisplayRoutes("");
        });

        binding.chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == R.id.chipDirect) {

                filterDirectRoutesOnly();

            } else if (checkedId == R.id.chipMintal) {

                filterAndDisplayRoutes("Mintal");

            } else if (checkedId == R.id.chipToril) {

                filterAndDisplayRoutes("Toril");

            } else if (checkedId == R.id.chipCalinan) {

                filterAndDisplayRoutes("Calinan");

            } else if (checkedId == R.id.chipMatina) {

                filterAndDisplayRoutes("Matina");

            } else if (checkedId == R.id.chipBuhangin) {

                filterAndDisplayRoutes("Buhangin");

            } else if (checkedId == R.id.chipSasa) {

                filterAndDisplayRoutes("Sasa");

            } else {

                filterAndDisplayRoutes("");
            }
        });
    }

    private void filterAndDisplayRoutes(String query) {

        List<Route> filtered = RouteRepository.searchRoutes(query);

        davaoMapView.setRoutes(filtered);

        if (!filtered.isEmpty()) {

            focusOnRoute(filtered.get(0));

        } else {

            showNoRoute(
                    "No route found for '" + query +
                            "'. Try searching for 'Mintal', 'Toril', 'Ateneo', or 'Calinan'."
            );
        }
    }

    private void filterDirectRoutesOnly() {

        List<Route> direct = new ArrayList<>();

        for (Route route : allRoutes) {

            if (!route.isTransferRequired()) {
                direct.add(route);
            }
        }

        davaoMapView.setRoutes(direct);

        if (!direct.isEmpty()) {

            focusOnRoute(direct.get(0));

        } else {

            showNoRoute("No direct routes are currently available.");
        }
    }

    private void focusOnRoute(Route route) {

        if (route == null) {
            return;
        }

        selectedRoute = route;

        davaoMapView.setSelectedRoute(route);

        binding.tvLocationBadge.setText(
                route.isTransferRequired()
                        ? "TRANSFER REQUIRED"
                        : "DIRECT RIDE"
        );

        binding.tvSelectedTitle.setText(route.getSignboard());

        binding.tvSelectedSubtitle.setText(route.getRouteName());

        String details =
                "🟢 Point A (Boarding): " + route.getBoardingPoint() +
                        "\n\n" +
                        "🔴 Point B (Drop-off): " + route.getDropOffPoint() +
                        "\n\n" +
                        "🧭 Commute Directions:\n" + route.getSteps();

        if (route.isTransferRequired()
                && route.getTransferInstructions() != null
                && !route.getTransferInstructions().trim().isEmpty()) {

            details +=
                    "\n\n⚠️ TRANSFER INSTRUCTIONS:\n" +
                            route.getTransferInstructions();
        }

        binding.tvSelectedDetails.setText(details);

        binding.btnSaveCurrentRoute.setText(
                "Save '" + route.getSignboard() + "'"
        );
    }

    private void showNoRoute(String message) {

        selectedRoute = null;

        davaoMapView.setSelectedRoute(null);

        binding.tvLocationBadge.setText("NO ROUTE FOUND");

        binding.tvSelectedTitle.setText("No matching jeepney route");

        binding.tvSelectedSubtitle.setText(
                "Try searching for another Davao landmark."
        );

        binding.tvSelectedDetails.setText(message);

        binding.btnSaveCurrentRoute.setText("Save Commute");
    }

    private void resetMapView() {

        if (!allRoutes.isEmpty()) {
            focusOnRoute(allRoutes.get(0));
        }
    }

    private void toggleBottomSheet() {

        isBottomSheetCollapsed = !isBottomSheetCollapsed;

        if (isBottomSheetCollapsed) {

            binding.tvSelectedDetails.setVisibility(View.GONE);
            binding.btnRecenter.setVisibility(View.GONE);
            binding.btnSaveCurrentRoute.setVisibility(View.GONE);

            binding.tvExpandIcon.setText("🔼 Expand Route Details");

        } else {

            binding.tvSelectedDetails.setVisibility(View.VISIBLE);
            binding.btnRecenter.setVisibility(View.VISIBLE);
            binding.btnSaveCurrentRoute.setVisibility(View.VISIBLE);

            binding.tvExpandIcon.setText("🔽 Slide down for full map");
        }
    }
}
