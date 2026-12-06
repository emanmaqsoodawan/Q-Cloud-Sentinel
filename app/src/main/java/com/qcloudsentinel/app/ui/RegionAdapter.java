package com.qcloudsentinel.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.model.CloudRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RegionAdapter extends RecyclerView.Adapter<RegionAdapter.RegionViewHolder> {

    private List<CloudRegion> regions = new ArrayList<>();

    public void setRegions(List<CloudRegion> newRegions) {
        if (newRegions != null) {
            this.regions = new ArrayList<>(newRegions);
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public RegionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_region, parent, false);
        return new RegionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RegionViewHolder holder, int position) {
        CloudRegion region = regions.get(position);
        holder.tvName.setText(region.getRegionName());
        holder.tvEndpoint.setText(region.getEndpointUrl());
        holder.tvStatus.setText(region.getStatus());
        holder.tvCircuitBreaker.setText(region.getCircuitBreakerStatus());

        if ("TRIPPED".equalsIgnoreCase(region.getCircuitBreakerStatus())) {
            holder.tvCircuitBreaker.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_blocked));
        } else {
            holder.tvCircuitBreaker.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_synced));
        }

        if ("OFFLINE".equalsIgnoreCase(region.getStatus())) {
            holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_blocked));
            holder.tvLatency.setText("RTT: N/A");
        } else {
            if ("DEGRADED".equalsIgnoreCase(region.getStatus())) {
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_queued));
            } else {
                holder.tvStatus.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_synced));
            }
            holder.tvLatency.setText(String.format(Locale.US, "RTT: %d ms (+%d ms Storm)", region.getLatencyMs(), region.getWeatherPenaltyMs()));
        }

        holder.tvProbability.setText(String.format(Locale.US, "Weight: %.1f%%", region.getProbabilityWeight()));
    }

    @Override
    public int getItemCount() {
        return regions.size();
    }

    static class RegionViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEndpoint, tvStatus, tvCircuitBreaker, tvLatency, tvProbability;

        RegionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRegionName);
            tvEndpoint = itemView.findViewById(R.id.tvEndpointUrl);
            tvStatus = itemView.findViewById(R.id.tvRegionStatus);
            tvCircuitBreaker = itemView.findViewById(R.id.tvCircuitBreaker);
            tvLatency = itemView.findViewById(R.id.tvLatencyMs);
            tvProbability = itemView.findViewById(R.id.tvProbabilityWeight);
        }
    }
}