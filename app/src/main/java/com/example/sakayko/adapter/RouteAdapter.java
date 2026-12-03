package com.example.sakayko.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sakayko.databinding.ItemRouteBinding;
import com.example.sakayko.model.Route;

import java.util.List;

public class RouteAdapter extends RecyclerView.Adapter<RouteAdapter.RouteViewHolder> {

    public interface OnRouteClickListener {
        void onRouteClick(Route route);
    }

    private List<Route> routeList;
    private final OnRouteClickListener listener;

    public RouteAdapter(List<Route> routeList, OnRouteClickListener listener) {
        this.routeList = routeList;
        this.listener = listener;
    }

    public void updateList(List<Route> newList) {
        this.routeList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RouteViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        ItemRouteBinding binding = ItemRouteBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );

        return new RouteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RouteViewHolder holder,
            int position
    ) {
        holder.bind(routeList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return routeList != null ? routeList.size() : 0;
    }

    static class RouteViewHolder extends RecyclerView.ViewHolder {

        private final ItemRouteBinding binding;

        public RouteViewHolder(ItemRouteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Route route, OnRouteClickListener listener) {

            binding.tvSignboard.setText(route.getSignboard());
            binding.tvRouteName.setText(route.getRouteName());
            binding.tvOrigin.setText(route.getOrigin());
            binding.tvDestination.setText(route.getDestination());

            if (route.isTransferRequired()) {
                binding.tvTransferBadge.setVisibility(View.VISIBLE);
                binding.tvDirectBadge.setVisibility(View.GONE);
            } else {
                binding.tvTransferBadge.setVisibility(View.GONE);
                binding.tvDirectBadge.setVisibility(View.VISIBLE);
            }

            itemView.setOnClickListener(v -> listener.onRouteClick(route));
        }
    }
}
