package com.example.sakayko.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sakayko.databinding.ItemSavedTripBinding;
import com.example.sakayko.model.SavedTrip;

import java.util.List;

public class SavedTripsAdapter extends RecyclerView.Adapter<SavedTripsAdapter.TripViewHolder> {

    public interface OnSavedTripActionListener {
        void onEdit(SavedTrip trip);
        void onDelete(SavedTrip trip);
    }

    private List<SavedTrip> tripList;
    private final OnSavedTripActionListener listener;

    public SavedTripsAdapter(List<SavedTrip> tripList, OnSavedTripActionListener listener) {
        this.tripList = tripList;
        this.listener = listener;
    }

    public void updateList(List<SavedTrip> newList) {
        this.tripList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSavedTripBinding binding = ItemSavedTripBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TripViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        holder.bind(tripList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return tripList != null ? tripList.size() : 0;
    }

    static class TripViewHolder extends RecyclerView.ViewHolder {

        private final ItemSavedTripBinding binding;

        public TripViewHolder(ItemSavedTripBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SavedTrip trip, OnSavedTripActionListener listener) {

            binding.tvTripName.setText(trip.getTripName());
            binding.tvRouteName.setText(trip.getRouteName());
            binding.tvSignboard.setText(trip.getSignboard());

            binding.tvOriginDest.setText(
                    trip.getOrigin() + "  →  " + trip.getDestination());

            binding.tvSteps.setText("Travel steps: " + trip.getSteps());

            if (trip.getNotes() != null && !trip.getNotes().trim().isEmpty()) {
                binding.tvNotes.setVisibility(View.VISIBLE);
                binding.tvNotes.setText("Note: " + trip.getNotes());
            } else {
                binding.tvNotes.setVisibility(View.GONE);
            }

            if (trip.isTransferRequired()) {
                binding.tvTransferBadge.setVisibility(View.VISIBLE);
            } else {
                binding.tvTransferBadge.setVisibility(View.GONE);
            }

            binding.btnEdit.setOnClickListener(v -> listener.onEdit(trip));
            binding.btnDelete.setOnClickListener(v -> listener.onDelete(trip));
        }
    }
}
