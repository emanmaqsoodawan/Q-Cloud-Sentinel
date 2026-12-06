package com.qcloudsentinel.app.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.PayloadCostEstimator;
import com.qcloudsentinel.app.engine.WeatherEngine;

import java.util.Locale;

public class M5PayloadFragment extends Fragment {

    private Spinner spnPriorityM5;
    private MaterialButton btnGenJsonM5;
    private TextInputEditText etPayloadM5;
    private TextView tvRawSizeM5, tvGzipSizeM5, tvBatteryM5, tvGzipNoteM5, tvCostM5;

    private final PayloadCostEstimator estimator = new PayloadCostEstimator();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m5_payload, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spnPriorityM5 = view.findViewById(R.id.spnPriorityM5);
        btnGenJsonM5 = view.findViewById(R.id.btnGenJsonM5);
        etPayloadM5 = view.findViewById(R.id.etPayloadM5);
        tvRawSizeM5 = view.findViewById(R.id.tvRawSizeM5);
        tvGzipSizeM5 = view.findViewById(R.id.tvGzipSizeM5);
        tvBatteryM5 = view.findViewById(R.id.tvBatteryM5);
        tvGzipNoteM5 = view.findViewById(R.id.tvGzipNoteM5);
        tvCostM5 = view.findViewById(R.id.tvCostM5);

        if (getContext() == null) return;

        String[] priorities = new String[]{"NORMAL", "HIGH"};
        ArrayAdapter<String> priorityAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_item, priorities);
        priorityAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spnPriorityM5.setAdapter(priorityAdapter);

        AppStateRepository repo = AppStateRepository.getInstance();
        if ("HIGH".equalsIgnoreCase(repo.getActivePriority())) {
            spnPriorityM5.setSelection(1);
        } else {
            spnPriorityM5.setSelection(0);
        }

        spnPriorityM5.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                repo.setActivePriority(priorities[position]);
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).updateSummaryDashboard();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        generateTelemetryJson();

        btnGenJsonM5.setOnClickListener(v -> generateTelemetryJson());

        etPayloadM5.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                repo.setCurrentPayload(s != null ? s.toString() : "");
                updateEstimatorUi();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void generateTelemetryJson() {
        AppStateRepository repo = AppStateRepository.getInstance();
        WeatherEngine.WeatherData weather = repo.getActiveWeather();
        String json = estimator.generateStructuredTelemetryJson(
                repo.getActiveStationId(),
                weather != null ? weather.getPresetName() : "Clear Sky",
                weather != null ? weather.getTempC() : 22,
                weather != null ? weather.getHumidity() : 45,
                weather != null ? weather.getStormIndex() : 0,
                repo.getActivePriority()
        );
        etPayloadM5.setText(json);
        repo.setCurrentPayload(json);
        updateEstimatorUi();
    }

    private void updateEstimatorUi() {
        if (getContext() == null) return;
        String text = etPayloadM5.getText() != null ? etPayloadM5.getText().toString() : "";
        PayloadCostEstimator.ByteMetrics metrics = estimator.calculateByteMetrics(text);
        int battery = estimator.getBatteryPercent(getContext());
        double cost = estimator.calculateEstimatedCost(metrics.getEffectiveBytes());

        tvRawSizeM5.setText(String.format(Locale.US, "Raw: %d B", metrics.getRawBytes()));
        tvGzipSizeM5.setText(String.format(Locale.US, "GZIP: %d B", metrics.getGzipBytes()));
        tvBatteryM5.setText(String.format(Locale.US, "Battery: %d%%", battery));
        tvGzipNoteM5.setText(metrics.getNote());
        tvCostM5.setText(String.format(Locale.US, "Est. Transfer Cost: $%.5f", cost));
    }
}