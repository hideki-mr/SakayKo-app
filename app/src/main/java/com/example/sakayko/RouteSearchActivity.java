package com.example.sakayko;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sakayko.adapter.RouteAdapter;
import com.example.sakayko.databinding.ActivityRouteSearchBinding;
import com.example.sakayko.model.Route;
import com.example.sakayko.repository.RouteRepository;

import java.util.List;

public class RouteSearchActivity extends AppCompatActivity {

    private ActivityRouteSearchBinding binding;
    private RouteAdapter adapter;
    private List<Route> currentList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRouteSearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Back button
        binding.btnBack.setOnClickListener(v -> finish());

        // Get all available routes
        currentList = RouteRepository.getAllRoutes();

        // Set up route adapter
        adapter = new RouteAdapter(currentList, route -> {
            Intent intent = new Intent(
                    RouteSearchActivity.this,
                    RouteDetailsActivity.class
            );

            intent.putExtra("ROUTE_DATA", route);
            startActivity(intent);
        });

        // Set up RecyclerView
        binding.rvRoutes.setLayoutManager(new LinearLayoutManager(this));
        binding.rvRoutes.setAdapter(adapter);

        // Show the initial route count
        updateRouteDisplay();

        // Search while the user types
        binding.etSearchQuery.addTextChangedListener(new TextWatcher() {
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
                filterRoutes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void filterRoutes(String query) {
        currentList = RouteRepository.searchRoutes(query);
        adapter.updateList(currentList);

        updateRouteDisplay();
    }

    private void updateRouteDisplay() {

        if (currentList == null || currentList.isEmpty()) {

            binding.rvRoutes.setVisibility(View.GONE);
            binding.tvEmptyRoutes.setVisibility(View.VISIBLE);
            binding.tvResultsCount.setText("0 routes found");

        } else {

            binding.rvRoutes.setVisibility(View.VISIBLE);
            binding.tvEmptyRoutes.setVisibility(View.GONE);

            binding.tvResultsCount.setText(
                    "Showing " + currentList.size()
                            + " verified Davao jeepney routes"
            );
        }
    }
}
