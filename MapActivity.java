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

import java.util.List;

public class MapActivity extends AppCompatActivity {

    private ActivityMapBinding binding;
    private DavaoRouteMapView davaoMapView;

    private List<Route> allRoutes;
    private Route selectedRoute;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        allRoutes = RouteRepository.getAllRoutes();
        davaoMapView = binding.davaoMapView;
        davaoMapView.setRoutes(allRoutes);

        if (getIntent().hasExtra("FOCUS_ROUTE")) {
            selectedRoute = (Route) getIntent().getSerializableExtra("FOCUS_ROUTE");
        }

        binding.btnBack.setOnClickListener(v -> finish());

        davaoMapView.setOnRouteNodeSelectedListener(this::showRouteDetailsInBottomSheet);

        binding.fabMyLocation.setOnClickListener(v -> resetMapView());
        binding.btnRecenter.setOnClickListener(v -> resetMapView());

        binding.btnSaveCurrentRoute.setOnClickListener(v -> {
            Intent intent = new Intent(MapActivity.this, AddEditTripActivity.class);
            if (selectedRoute != null) {
                intent.putExtra("PREFILL_ROUTE", selectedRoute);
            }
            startActivity(intent);
        });

        setupSearchAndFilterUI();

        if (selectedRoute != null) {
            focusOnRoute(selectedRoute);
        } else if (!allRoutes.isEmpty()) {
            focusOnRoute(allRoutes.get(0));
        }
    }

    private void resetMapView() {
        selectedRoute = null;
        davaoMapView.setSelectedRoute(null);
        davaoMapView.setRoutes(allRoutes);

        binding.tvLocationBadge.setText("ROUTE MAP");
        binding.tvSelectedTitle.setText("Davao Jeepney Transit Network");
        binding.tvSelectedSubtitle.setText("Tap any transit node on the map to view route & transfer details.");
        binding.tvSelectedDetails.setText("Explore 10 verified Davao routes connecting Mintal, Toril, Calinan, Matina, Buhangin, Sasa, Agdao, and City Center.");
        binding.btnSaveCurrentRoute.setText("Save Commute");
    }

    private void showRouteDetailsInBottomSheet(Route route) {
        selectedRoute = route;
        davaoMapView.setSelectedRoute(route);

        binding.tvLocationBadge.setText(route.isTransferRequired() ? "TRANSFER REQ" : "DIRECT RIDE");
        binding.tvSelectedTitle.setText(route.getSignboard());
        binding.tvSelectedSubtitle.setText(route.getRouteName());

        String details = "Boarding: " + route.getBoardingPoint() + "\n" +
                "Drop-off: " + route.getDropOffPoint() + "\n\n" +
                "Commute Steps:\n" + route.getSteps();

        if (route.isTransferRequired() && route.getTransferInstructions() != null && !route.getTransferInstructions().isEmpty()) {
            details += "\n\n" + route.getTransferInstructions();
        }

        binding.tvSelectedDetails.setText(details);
        binding.btnSaveCurrentRoute.setText("Save '" + route.getSignboard() + "'");
    }

    private void focusOnRoute(Route route) {
        showRouteDetailsInBottomSheet(route);
    }

    private void setupSearchAndFilterUI() {
        binding.etMapSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                binding.btnClearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                filterAndDisplayMapRoutes(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etMapSearch.setText("");
            filterAndDisplayMapRoutes("");
        });

        binding.chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipMintal) {
                filterAndDisplayMapRoutes("Mintal");
            } else if (checkedId == R.id.chipToril) {
                filterAndDisplayMapRoutes("Toril");
            } else if (checkedId == R.id.chipCalinan) {
                filterAndDisplayMapRoutes("Calinan");
            } else if (checkedId == R.id.chipMatina) {
                filterAndDisplayMapRoutes("Matina");
            } else if (checkedId == R.id.chipBuhangin) {
                filterAndDisplayMapRoutes("Buhangin");
            } else if (checkedId == R.id.chipSasa) {
                filterAndDisplayMapRoutes("Sasa");
            } else {
                filterAndDisplayMapRoutes("");
            }
        });
    }

    private void filterAndDisplayMapRoutes(String query) {
        List<Route> filtered = RouteRepository.searchRoutes(query);
        davaoMapView.setRoutes(filtered);

        if (!filtered.isEmpty()) {
            focusOnRoute(filtered.get(0));
        } else {
            resetMapView();
        }
    }
}
