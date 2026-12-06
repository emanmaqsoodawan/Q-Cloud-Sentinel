package com.qcloudsentinel.app.ui;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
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
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.data.AppDatabase;
import com.qcloudsentinel.app.data.TransmissionDao;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.LedgerManager;
import com.qcloudsentinel.app.engine.NetworkHttpSender;
import com.qcloudsentinel.app.engine.QuantumEavesdropChecker;
import com.qcloudsentinel.app.model.TransmissionRecord;
import com.qcloudsentinel.app.worker.CloudSyncWorker;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class M7QueueFragment extends Fragment {

    private TextView tvNetworkStatusM7;
    private SwitchMaterial switchOfflineM7;
    private MaterialButton btnRunSyncM7, btnPurgeM7;
    private RecyclerView rvPendingQueueM7;
    private AuditLogAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m7_queue, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvNetworkStatusM7 = view.findViewById(R.id.tvNetworkStatusM7);
        switchOfflineM7 = view.findViewById(R.id.switchOfflineM7);
        btnRunSyncM7 = view.findViewById(R.id.btnRunSyncM7);
        btnPurgeM7 = view.findViewById(R.id.btnPurgeM7);
        rvPendingQueueM7 = view.findViewById(R.id.rvPendingQueueM7);

        AppStateRepository repo = AppStateRepository.getInstance();

        adapter = new AuditLogAdapter();
        rvPendingQueueM7.setLayoutManager(new LinearLayoutManager(getContext()));
        rvPendingQueueM7.setAdapter(adapter);

        switchOfflineM7.setChecked(repo.isOfflineMode());
        switchOfflineM7.setOnCheckedChangeListener((buttonView, isChecked) -> {
            repo.setOfflineMode(isChecked);
            Toast.makeText(getContext(), isChecked ? "Offline Mode Enabled" : "Offline Mode Disabled", Toast.LENGTH_SHORT).show();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).updateSummaryDashboard();
            }
        });

        btnRunSyncM7.setOnClickListener(v -> triggerSync());
        btnPurgeM7.setOnClickListener(v -> clearLog());

        updateNetworkStatus();

        TransmissionDao dao = AppDatabase.getInstance(requireContext()).transmissionDao();
        dao.getAllLiveData().observe(getViewLifecycleOwner(), records -> {
            adapter.setRecords(records);
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).updateSummaryDashboard();
            }
        });
    }

    private void updateNetworkStatus() {
        if (getContext() == null) return;
        boolean connected = false;
        try {
            ConnectivityManager cm = (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                NetworkInfo active = cm.getActiveNetworkInfo();
                connected = active != null && active.isConnected();
            }
        } catch (Exception ignored) {
        }

        if (connected) {
            tvNetworkStatusM7.setText("ONLINE");
            tvNetworkStatusM7.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_synced));
        } else {
            tvNetworkStatusM7.setText("OFFLINE");
            tvNetworkStatusM7.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_blocked));
        }
    }

    private void triggerSync() {
        if (getContext() == null) return;
        WorkManager.getInstance(getContext()).enqueue(OneTimeWorkRequest.from(CloudSyncWorker.class));

        AppStateRepository repo = AppStateRepository.getInstance();
        Executors.newSingleThreadExecutor().execute(() -> {
            TransmissionDao dao = AppDatabase.getInstance(requireContext()).transmissionDao();
            List<TransmissionRecord> pending = dao.getPendingJobs();
            if (pending != null && !pending.isEmpty() && !repo.isOfflineMode()) {
                QuantumEavesdropChecker checker = new QuantumEavesdropChecker();
                LedgerManager ledgerManager = new LedgerManager();

                for (TransmissionRecord record : pending) {
                    QuantumEavesdropChecker.QberResult qber = checker.runCheck(
                            repo.isEavesdropEnabled(),
                            repo.getActiveWeather().getAutoAtmosphericNoise(),
                            repo.getManualNoiseLevel(),
                            record.getPriority(),
                            repo.getActiveQuantumKeyId()
                    );
                    record.setQberPercent(qber.getQberPercent());
                    record.setChannelSafe(qber.isChannelSafe());

                    if (record.isTampered()) {
                        record.setSyncStatus("TAMPER_BLOCKED");
                        record.setDecisionReason("Blocked by Entangled Integrity Guard: TAMPER DETECTED");
                    } else if (!qber.isChannelSafe()) {
                        record.setSyncStatus("BLOCKED_UNSAFE");
                        record.setDecisionReason("Blocked by Sentinel: QBER (" + String.format(Locale.US, "%.1f", qber.getQberPercent()) + "%) exceeded threshold");
                    } else {
                        NetworkHttpSender.HttpResponse httpResp = NetworkHttpSender.postPayloadSync(record.getPayloadText());
                        record.setHttpStatus(httpResp.getStatusCode());
                        if (httpResp.isSuccess()) {
                            record.setSyncStatus("SYNCED");
                            record.setDecisionReason("Transmitted via " + record.getSelectedRegion() + " -> " + httpResp.getMessage());
                        } else {
                            record.setSyncStatus("QUEUED");
                            record.setDecisionReason("HTTP Retry Pending: " + httpResp.getMessage());
                        }
                    }

                    TransmissionRecord lastRecord = dao.getLastRecordSync();
                    String prevHash = (lastRecord != null && lastRecord.getId() != record.getId()) ? lastRecord.getCurrentHash() : LedgerManager.GENESIS_HASH;
                    record.setPrevHash(prevHash);
                    String newHash = ledgerManager.computeRecordHash(
                            prevHash, record.getId(), record.getPayloadText(),
                            record.getSelectedRegion(), record.getSyncStatus(), record.getTimestamp()
                    );
                    record.setCurrentHash(newHash);

                    dao.update(record);
                }
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "WorkManager Sync Triggered", Toast.LENGTH_SHORT).show();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).updateSummaryDashboard();
                    }
                });
            }
        });
    }

    private void clearLog() {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase.getInstance(requireContext()).transmissionDao().deleteAll();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Queue & Audit Log Cleared", Toast.LENGTH_SHORT).show();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).updateSummaryDashboard();
                    }
                });
            }
        });
    }
}