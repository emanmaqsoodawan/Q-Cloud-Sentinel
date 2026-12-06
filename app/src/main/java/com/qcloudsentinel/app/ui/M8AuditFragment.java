package com.qcloudsentinel.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.data.AppDatabase;
import com.qcloudsentinel.app.data.TransmissionDao;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.LedgerManager;
import com.qcloudsentinel.app.model.TransmissionRecord;

import java.util.List;
import java.util.concurrent.Executors;

public class M8AuditFragment extends Fragment {

    private TextView tvChainStatusM8;
    private MaterialButton btnVerifyLedgerM8, btnExportReportM8;
    private RecyclerView rvAuditLogM8;
    private AuditLogAdapter adapter;

    private final LedgerManager ledgerManager = new LedgerManager();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m8_audit, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvChainStatusM8 = view.findViewById(R.id.tvChainStatusM8);
        btnVerifyLedgerM8 = view.findViewById(R.id.btnVerifyLedgerM8);
        btnExportReportM8 = view.findViewById(R.id.btnExportReportM8);
        rvAuditLogM8 = view.findViewById(R.id.rvAuditLogM8);

        adapter = new AuditLogAdapter();
        rvAuditLogM8.setLayoutManager(new LinearLayoutManager(getContext()));
        rvAuditLogM8.setAdapter(adapter);

        btnVerifyLedgerM8.setOnClickListener(v -> verifyLedgerChain());
        btnExportReportM8.setOnClickListener(v -> exportAuditSummary());

        TransmissionDao dao = AppDatabase.getInstance(requireContext()).transmissionDao();
        dao.getAllLiveData().observe(getViewLifecycleOwner(), records -> {
            adapter.setRecords(records);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).updateSummaryDashboard();
            }
        });
    }

    private void verifyLedgerChain() {
        Executors.newSingleThreadExecutor().execute(() -> {
            TransmissionDao dao = AppDatabase.getInstance(requireContext()).transmissionDao();
            List<TransmissionRecord> allSync = dao.getAllSync();
            LedgerManager.ValidationResult result = ledgerManager.verifyLedgerChain(allSync);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    tvChainStatusM8.setText(result.getMessage());
                    if (result.isValid()) {
                        tvChainStatusM8.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_synced));
                    } else {
                        tvChainStatusM8.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_blocked));
                    }
                    Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void exportAuditSummary() {
        Executors.newSingleThreadExecutor().execute(() -> {
            TransmissionDao dao = AppDatabase.getInstance(requireContext()).transmissionDao();
            List<TransmissionRecord> records = dao.getAllSync();
            AppStateRepository repo = AppStateRepository.getInstance();

            int total = records != null ? records.size() : 0;
            int queued = 0;
            int synced = 0;
            int blocked = 0;

            if (records != null) {
                for (TransmissionRecord r : records) {
                    if ("QUEUED".equalsIgnoreCase(r.getSyncStatus())) queued++;
                    else if ("SYNCED".equalsIgnoreCase(r.getSyncStatus())) synced++;
                    else blocked++;
                }
            }

            String summaryText = "=== Q-CLOUD SENTINEL AUDIT REPORT ===\n" +
                    "App: Q-Cloud Sentinel v1.0\n" +
                    "Station ID: " + repo.getActiveStationId() + "\n" +
                    "Weather Preset: " + (repo.getActiveWeather() != null ? repo.getActiveWeather().getPresetName() : "N/A") + "\n" +
                    "Key ID: " + repo.getActiveQuantumKeyId() + "\n" +
                    "Total Records: " + total + "\n" +
                    "Synced: " + synced + " | Queued: " + queued + " | Blocked: " + blocked + "\n" +
                    "====================================";

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Intent sendIntent = new Intent();
                    sendIntent.setAction(Intent.ACTION_SEND);
                    sendIntent.putExtra(Intent.EXTRA_TEXT, summaryText);
                    sendIntent.setType("text/plain");
                    Intent shareIntent = Intent.createChooser(sendIntent, "Export Q-Cloud Sentinel Audit Report");
                    startActivity(shareIntent);
                });
            }
        });
    }
}