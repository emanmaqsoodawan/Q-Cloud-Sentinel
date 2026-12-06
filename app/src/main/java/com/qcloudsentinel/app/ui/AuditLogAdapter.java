package com.qcloudsentinel.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.model.TransmissionRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AuditLogAdapter extends RecyclerView.Adapter<AuditLogAdapter.AuditViewHolder> {

    private List<TransmissionRecord> records = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss", Locale.US);

    public void setRecords(List<TransmissionRecord> newRecords) {
        if (newRecords != null) {
            this.records = new ArrayList<>(newRecords);
            notifyDataSetChanged();
        }
    }

    @NonNull
    @Override
    public AuditViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_audit_log, parent, false);
        return new AuditViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AuditViewHolder holder, int position) {
        TransmissionRecord record = records.get(position);
        holder.tvPriority.setText(record.getPriority() != null ? record.getPriority() : "NORMAL");
        if ("HIGH".equalsIgnoreCase(record.getPriority())) {
            holder.tvPriority.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_blocked));
        } else {
            holder.tvPriority.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_primary_variant));
        }

        holder.tvStatus.setText(record.getSyncStatus());
        holder.tvRegion.setText(record.getSelectedRegion());
        holder.tvTimestamp.setText(dateFormat.format(new Date(record.getTimestamp())));
        holder.tvPayload.setText(record.getPayloadText());
        holder.tvQber.setText(String.format(Locale.US, "QBER: %.1f%%", record.getQberPercent()));
        holder.tvReason.setText(record.getDecisionReason());

        if (record.isIntegrityValid() && !record.isTampered()) {
            holder.tvIntegrity.setText("Integrity: VALID");
            holder.tvIntegrity.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_synced));
        } else {
            holder.tvIntegrity.setText("Integrity: TAMPERED");
            holder.tvIntegrity.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_blocked));
        }

        String status = record.getSyncStatus();
        if ("SYNCED".equalsIgnoreCase(status)) {
            holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_synced));
        } else if ("QUEUED".equalsIgnoreCase(status)) {
            holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_queued));
        } else {
            holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.quantum_status_blocked));
        }

        String prevSnippet = record.getPrevHash() != null && record.getPrevHash().length() >= 8 ? record.getPrevHash().substring(0, 8) : "00000000";
        String currSnippet = record.getCurrentHash() != null && record.getCurrentHash().length() >= 8 ? record.getCurrentHash().substring(0, 8) : "00000000";
        holder.tvHashChain.setText(String.format("Chain: %s... -> %s...", prevSnippet, currSnippet));
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class AuditViewHolder extends RecyclerView.ViewHolder {
        TextView tvPriority, tvStatus, tvRegion, tvTimestamp, tvPayload, tvQber, tvIntegrity, tvReason, tvHashChain;

        AuditViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPriority = itemView.findViewById(R.id.tvAuditPriority);
            tvStatus = itemView.findViewById(R.id.tvAuditStatus);
            tvRegion = itemView.findViewById(R.id.tvAuditRegion);
            tvTimestamp = itemView.findViewById(R.id.tvAuditTimestamp);
            tvPayload = itemView.findViewById(R.id.tvAuditPayload);
            tvQber = itemView.findViewById(R.id.tvAuditQber);
            tvIntegrity = itemView.findViewById(R.id.tvAuditIntegrity);
            tvReason = itemView.findViewById(R.id.tvAuditReason);
            tvHashChain = itemView.findViewById(R.id.tvAuditHashChain);
        }
    }
}