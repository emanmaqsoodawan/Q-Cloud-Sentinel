package com.qcloudsentinel.app.ui;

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
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.android.material.button.MaterialButton;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.data.AppDatabase;
import com.qcloudsentinel.app.data.TransmissionDao;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.EntangledIntegrityGuard;
import com.qcloudsentinel.app.engine.LedgerManager;
import com.qcloudsentinel.app.engine.NetworkHttpSender;
import com.qcloudsentinel.app.engine.PayloadCostEstimator;
import com.qcloudsentinel.app.engine.QuantumEavesdropChecker;
import com.qcloudsentinel.app.engine.QuantumProbabilityRouter;
import com.qcloudsentinel.app.model.CloudRegion;
import com.qcloudsentinel.app.model.TransmissionRecord;
import com.qcloudsentinel.app.worker.CloudSyncWorker;

import java.util.Locale;
import java.util.concurrent.Executors;

public class M6TamperFragment extends Fragment {

    private TextView tvSignatureM6, tvIntegrityStatusM6;
    private MaterialButton btnGenSigM6, btnVerifyM6, btnTamperM6, btnTransmitM6;

    private final EntangledIntegrityGuard integrityGuard = new EntangledIntegrityGuard();
    private final PayloadCostEstimator estimator = new PayloadCostEstimator();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m6_tamper, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvSignatureM6 = view.findViewById(R.id.tvSignatureM6);
        tvIntegrityStatusM6 = view.findViewById(R.id.tvIntegrityStatusM6);
        btnGenSigM6 = view.findViewById(R.id.btnGenSigM6);
        btnVerifyM6 = view.findViewById(R.id.btnVerifyM6);
        btnTamperM6 = view.findViewById(R.id.btnTamperM6);
        btnTransmitM6 = view.findViewById(R.id.btnTransmitM6);

        generateSignature();

        btnGenSigM6.setOnClickListener(v -> generateSignature());
        btnVerifyM6.setOnClickListener(v -> verifyIntegrity());
        btnTamperM6.setOnClickListener(v -> simulateTamperAttack());
        btnTransmitM6.setOnClickListener(v -> executeTransmission());
    }

    private void generateSignature() {
        AppStateRepository repo = AppStateRepository.getInstance();
        String payload = repo.getCurrentPayload();
        if (payload == null || payload.isEmpty()) {
            payload = "{\"stationId\":\"Q-SENTINEL-NODE-01\",\"weather\":\"Clear Sky\"}";
            repo.setCurrentPayload(payload);
        }

        CloudRegion region = new QuantumProbabilityRouter().selectOptimalRegion(repo.getRegions());
        String regionId = region != null ? region.getRegionId() : "us-east-1";
        long timestamp = System.currentTimeMillis();

        String signature = integrityGuard.generateEntangledSignature(payload, regionId, timestamp);
        repo.setLastGeneratedSignature(signature);
        repo.setTampered(false);

        tvSignatureM6.setText("SHA-256: " + signature);
        tvIntegrityStatusM6.setText("Status: SIGNATURE GENERATED");
        tvIntegrityStatusM6.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_accent));
    }

    private void verifyIntegrity() {
        AppStateRepository repo = AppStateRepository.getInstance();
        String payload = repo.getCurrentPayload();
        String sig = repo.getLastGeneratedSignature();

        CloudRegion region = new QuantumProbabilityRouter().selectOptimalRegion(repo.getRegions());
        String regionId = region != null ? region.getRegionId() : "us-east-1";
        long timestamp = System.currentTimeMillis();

        boolean valid = !repo.isTampered() && integrityGuard.verifyIntegrity(payload, regionId, timestamp, sig);

        if (valid) {
            tvIntegrityStatusM6.setText("Status: INTEGRITY VALIDATED");
            tvIntegrityStatusM6.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_synced));
            Toast.makeText(getContext(), "Payload & Entangled Signature Verified", Toast.LENGTH_SHORT).show();
        } else {
            tvIntegrityStatusM6.setText("Status: TAMPER DETECTED!");
            tvIntegrityStatusM6.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_blocked));
            Toast.makeText(getContext(), "ALERT: Payload Tampering / Signature Mismatch!", Toast.LENGTH_LONG).show();
        }
    }

    private void simulateTamperAttack() {
        AppStateRepository repo = AppStateRepository.getInstance();
        String tamperedPayload = integrityGuard.simulateTamper(repo.getCurrentPayload());
        repo.setCurrentPayload(tamperedPayload);
        repo.setTampered(true);

        tvIntegrityStatusM6.setText("Status: TAMPER ATTACK SIMULATED!");
        tvIntegrityStatusM6.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_blocked));
        Toast.makeText(getContext(), "Bit-flip applied to payload! Re-run verification.", Toast.LENGTH_SHORT).show();
    }

    private void executeTransmission() {
        if (getContext() == null) return;
        AppStateRepository repo = AppStateRepository.getInstance();
        String payload = repo.getCurrentPayload();
        if (payload == null || payload.trim().isEmpty()) {
            Toast.makeText(getContext(), "Payload empty", Toast.LENGTH_SHORT).show();
            return;
        }

        QuantumEavesdropChecker.QberResult qber = repo.getLastQberResult();
        CloudRegion selected = new QuantumProbabilityRouter().selectOptimalRegion(repo.getRegions());
        String regionId = selected != null ? selected.getRegionId() : "us-east-1";
        long timestamp = System.currentTimeMillis();

        PayloadCostEstimator.ByteMetrics metrics = estimator.calculateByteMetrics(payload);
        double cost = estimator.calculateEstimatedCost(metrics.getEffectiveBytes());

        boolean isTampered = repo.isTampered();
        boolean channelSafe = qber != null && qber.isChannelSafe();

        String initialStatus;
        String decisionReason;
        int httpStatus = 0;

        if (isTampered) {
            initialStatus = "TAMPER_BLOCKED";
            decisionReason = "Blocked by Entangled Integrity Guard: TAMPER DETECTED";
        } else if (!channelSafe) {
            initialStatus = "BLOCKED_UNSAFE";
            decisionReason = "Blocked by Sentinel: QBER (" + String.format(Locale.US, "%.1f", qber != null ? qber.getQberPercent() : 0.0) + "%) exceeded threshold";
        } else if (repo.isOfflineMode()) {
            initialStatus = "QUEUED";
            decisionReason = "Queued safely in Room database (Offline Mode active)";
        } else {
            NetworkHttpSender.HttpResponse httpResp = NetworkHttpSender.postPayloadSync(payload);
            httpStatus = httpResp.getStatusCode();
            if (httpResp.isSuccess()) {
                initialStatus = "SYNCED";
                decisionReason = "Transmitted via " + regionId + " -> " + httpResp.getMessage();
            } else {
                initialStatus = "QUEUED";
                decisionReason = "Queued locally: " + httpResp.getMessage();
            }
        }

        final int finalHttpStatus = httpStatus;
        final String finalStatus = initialStatus;
        final String finalReason = decisionReason;

        Executors.newSingleThreadExecutor().execute(() -> {
            TransmissionDao dao = AppDatabase.getInstance(requireContext()).transmissionDao();
            TransmissionRecord lastRecord = dao.getLastRecordSync();
            String prevHash = (lastRecord != null) ? lastRecord.getCurrentHash() : LedgerManager.GENESIS_HASH;

            LedgerManager ledgerManager = new LedgerManager();
            long newRecordId = (lastRecord != null) ? lastRecord.getId() + 1 : 1;
            String currentHash = ledgerManager.computeRecordHash(prevHash, newRecordId, payload, regionId, finalStatus, timestamp);

            TransmissionRecord record = new TransmissionRecord(
                    payload, metrics.getRawBytes(), metrics.getGzipBytes(), metrics.isGzipUsed(),
                    cost, regionId, repo.isDualRegionSplitEnabled(), "eu-west-1",
                    qber != null ? qber.getQberPercent() : 0.0, channelSafe, !isTampered,
                    isTampered, repo.getActivePriority(), repo.getActiveWeather().getPresetName(),
                    finalHttpStatus, finalStatus, finalReason, currentHash, prevHash, timestamp
            );

            dao.insert(record);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "Record Saved: " + finalStatus, Toast.LENGTH_SHORT).show();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).updateSummaryDashboard();
                    }
                    if ("QUEUED".equalsIgnoreCase(finalStatus) && getContext() != null) {
                        WorkManager.getInstance(getContext()).enqueue(OneTimeWorkRequest.from(CloudSyncWorker.class));
                    }
                });
            }
        });
    }
}