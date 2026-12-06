package com.qcloudsentinel.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.data.AppDatabase;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.QuantumEavesdropChecker;
import com.qcloudsentinel.app.model.TransmissionRecord;

import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private Spinner spnModuleSwitcher;
    private TextView tvTotalJobs, tvQueuedJobs, tvWeatherSummary, tvChannelSafety;
    private TextView tvModuleIndicator;
    private MaterialButton btnPrevModule, btnNextModule;

    private final Fragment[] fragments = new Fragment[]{
            new M1WeatherFragment(),
            new M2RadarFragment(),
            new M3RouterFragment(),
            new M4Bb84Fragment(),
            new M5PayloadFragment(),
            new M6TamperFragment(),
            new M7QueueFragment(),
            new M8AuditFragment()
    };

    private final String[] moduleNames = new String[]{
            "Weather & Detector",
            "Latency Radar",
            "Quantum Router",
            "BB84 Key Guard",
            "Payload Builder",
            "SHA-256 Tamper Lab",
            "Priority Queue",
            "Audit Ledger"
    };

    private int currentScreenIndex = 0;
    private boolean isSpinnerUserSelect = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spnModuleSwitcher = findViewById(R.id.spnModuleSwitcher);
        tvTotalJobs = findViewById(R.id.tvTotalJobs);
        tvQueuedJobs = findViewById(R.id.tvQueuedJobs);
        tvWeatherSummary = findViewById(R.id.tvWeatherSummary);
        tvChannelSafety = findViewById(R.id.tvChannelSafety);
        tvModuleIndicator = findViewById(R.id.tvModuleIndicator);
        btnPrevModule = findViewById(R.id.btnPrevModule);
        btnNextModule = findViewById(R.id.btnNextModule);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, moduleNames);
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spnModuleSwitcher.setAdapter(spinnerAdapter);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container, fragments[7], "7").hide(fragments[7])
                    .add(R.id.fragment_container, fragments[6], "6").hide(fragments[6])
                    .add(R.id.fragment_container, fragments[5], "5").hide(fragments[5])
                    .add(R.id.fragment_container, fragments[4], "4").hide(fragments[4])
                    .add(R.id.fragment_container, fragments[3], "3").hide(fragments[3])
                    .add(R.id.fragment_container, fragments[2], "2").hide(fragments[2])
                    .add(R.id.fragment_container, fragments[1], "1").hide(fragments[1])
                    .add(R.id.fragment_container, fragments[0], "0")
                    .commit();
        }

        spnModuleSwitcher.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isSpinnerUserSelect) {
                    navigateToScreen(position);
                }
                isSpinnerUserSelect = true;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnPrevModule.setOnClickListener(v -> {
            if (currentScreenIndex > 0) {
                navigateToScreen(currentScreenIndex - 1);
            }
        });

        btnNextModule.setOnClickListener(v -> {
            if (currentScreenIndex < fragments.length - 1) {
                navigateToScreen(currentScreenIndex + 1);
            }
        });

        updateNavUi();
        updateSummaryDashboard();
    }

    public void navigateToScreen(int targetIndex) {
        if (targetIndex >= 0 && targetIndex < fragments.length && targetIndex != currentScreenIndex) {
            getSupportFragmentManager().beginTransaction()
                    .hide(fragments[currentScreenIndex])
                    .show(fragments[targetIndex])
                    .commit();
            currentScreenIndex = targetIndex;
            updateNavUi();
        }
    }

    private void updateNavUi() {
        isSpinnerUserSelect = false;
        spnModuleSwitcher.setSelection(currentScreenIndex);
        tvModuleIndicator.setText(moduleNames[currentScreenIndex]);

        if (currentScreenIndex == 0) {
            btnPrevModule.setVisibility(View.INVISIBLE);
            btnPrevModule.setEnabled(false);
        } else {
            btnPrevModule.setVisibility(View.VISIBLE);
            btnPrevModule.setEnabled(true);
        }

        if (currentScreenIndex == fragments.length - 1) {
            btnNextModule.setVisibility(View.INVISIBLE);
            btnNextModule.setEnabled(false);
        } else {
            btnNextModule.setVisibility(View.VISIBLE);
            btnNextModule.setEnabled(true);
        }
    }

    public void updateSummaryDashboard() {
        AppStateRepository repo = AppStateRepository.getInstance();

        if (repo.getActiveWeather() != null) {
            tvWeatherSummary.setText(repo.getActiveWeather().getPresetName());
        }

        QuantumEavesdropChecker.QberResult qberResult = repo.getLastQberResult();
        if (qberResult != null && qberResult.isChannelSafe()) {
            tvChannelSafety.setText(R.string.status_safe);
            tvChannelSafety.setTextColor(ContextCompat.getColor(this, R.color.quantum_status_synced));
        } else {
            tvChannelSafety.setText(R.string.status_unsafe);
            tvChannelSafety.setTextColor(ContextCompat.getColor(this, R.color.quantum_status_blocked));
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            List<TransmissionRecord> allRecords = AppDatabase.getInstance(getApplicationContext()).transmissionDao().getAllSync();
            int total = allRecords != null ? allRecords.size() : 0;
            int queued = 0;
            if (allRecords != null) {
                for (TransmissionRecord r : allRecords) {
                    if ("QUEUED".equalsIgnoreCase(r.getSyncStatus())) {
                        queued++;
                    }
                }
            }
            final int finalTotal = total;
            final int finalQueued = queued;
            runOnUiThread(() -> {
                tvTotalJobs.setText(String.valueOf(finalTotal));
                tvQueuedJobs.setText(String.valueOf(finalQueued));
            });
        });
    }
}