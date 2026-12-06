package com.qcloudsentinel.app.worker;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.qcloudsentinel.app.data.AppDatabase;
import com.qcloudsentinel.app.data.TransmissionDao;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.LedgerManager;
import com.qcloudsentinel.app.engine.NetworkHttpSender;
import com.qcloudsentinel.app.engine.QuantumEavesdropChecker;
import com.qcloudsentinel.app.model.TransmissionRecord;

import java.util.List;
import java.util.Locale;

public class CloudSyncWorker extends Worker {

    public CloudSyncWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        AppStateRepository repository = AppStateRepository.getInstance();

        if (repository.isOfflineMode() || !isNetworkAvailable(context)) {
            return Result.success();
        }

        TransmissionDao dao = AppDatabase.getInstance(context).transmissionDao();
        List<TransmissionRecord> pendingRecords = dao.getPendingJobs();

        if (pendingRecords == null || pendingRecords.isEmpty()) {
            return Result.success();
        }

        QuantumEavesdropChecker checker = new QuantumEavesdropChecker();
        LedgerManager ledgerManager = new LedgerManager();

        for (TransmissionRecord record : pendingRecords) {
            QuantumEavesdropChecker.QberResult qberResult = checker.runCheck(
                    repository.isEavesdropEnabled(),
                    repository.getActiveWeather().getAutoAtmosphericNoise(),
                    repository.getManualNoiseLevel(),
                    record.getPriority(),
                    repository.getActiveQuantumKeyId()
            );

            record.setQberPercent(qberResult.getQberPercent());
            record.setChannelSafe(qberResult.isChannelSafe());

            if (record.isTampered()) {
                record.setSyncStatus("TAMPER_BLOCKED");
                record.setDecisionReason("Blocked by Entangled Integrity Guard: TAMPER DETECTED");
            } else if (!qberResult.isChannelSafe()) {
                record.setSyncStatus("BLOCKED_UNSAFE");
                record.setDecisionReason("Blocked by Sentinel: QBER (" + String.format(Locale.US, "%.1f", qberResult.getQberPercent()) + "%) exceeded threshold (" + String.format(Locale.US, "%.1f", qberResult.getThresholdUsed()) + "%)");
            } else {
                NetworkHttpSender.HttpResponse httpResponse = NetworkHttpSender.postPayloadSync(record.getPayloadText());
                record.setHttpStatus(httpResponse.getStatusCode());
                if (httpResponse.isSuccess()) {
                    record.setSyncStatus("SYNCED");
                    record.setDecisionReason("Transmitted via " + record.getSelectedRegion() + " -> " + httpResponse.getMessage());
                } else {
                    record.setSyncStatus("QUEUED");
                    record.setDecisionReason("HTTP Retry Pending: " + httpResponse.getMessage());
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

        return Result.success();
    }

    private boolean isNetworkAvailable(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
                return activeNetwork != null && activeNetwork.isConnected();
            }
        } catch (Exception ignored) {
        }
        return true;
    }
}