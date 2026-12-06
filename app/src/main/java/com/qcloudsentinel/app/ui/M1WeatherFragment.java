package com.qcloudsentinel.app.ui;

import android.os.Bundle;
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
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.WeatherEngine;

import java.util.Locale;

public class M1WeatherFragment extends Fragment {

    private Spinner spnWeatherPresets;
    private Spinner spnVivaDemo;
    private TextView tvTempC, tvHumidity, tvStormIndex, tvAutoNoise;
    private MaterialButton btnApplyVivaDemo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m1_weather, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spnWeatherPresets = view.findViewById(R.id.spnWeatherPresets);
        spnVivaDemo = view.findViewById(R.id.spnVivaDemo);
        tvTempC = view.findViewById(R.id.tvTempC);
        tvHumidity = view.findViewById(R.id.tvHumidity);
        tvStormIndex = view.findViewById(R.id.tvStormIndex);
        tvAutoNoise = view.findViewById(R.id.tvAutoNoise);
        btnApplyVivaDemo = view.findViewById(R.id.btnApplyVivaDemo);

        if (getContext() == null) return;

        String[] presets = new String[]{"Clear Sky", "Haze/Heat", "Heavy Rain", "Thunderstorm"};
        ArrayAdapter<String> presetAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_item, presets);
        presetAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spnWeatherPresets.setAdapter(presetAdapter);

        String[] demoPresets = new String[]{"Demo 1: Clear Weather", "Demo 2: Storm + Eve Intercept", "Demo 3: Tamper Attack Test"};
        ArrayAdapter<String> demoAdapter = new ArrayAdapter<>(getContext(), R.layout.spinner_item, demoPresets);
        demoAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spnVivaDemo.setAdapter(demoAdapter);

        updateWeatherUi();

        spnWeatherPresets.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = presets[position];
                AppStateRepository.getInstance().setActiveWeather(WeatherEngine.getPreset(selected));
                updateWeatherUi();
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).updateSummaryDashboard();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnApplyVivaDemo.setOnClickListener(v -> {
            String selectedDemo = (String) spnVivaDemo.getSelectedItem();
            AppStateRepository.getInstance().applyVivaDemoPreset(selectedDemo);
            updateWeatherUi();
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).updateSummaryDashboard();
            }
        });
    }

    private void updateWeatherUi() {
        WeatherEngine.WeatherData data = AppStateRepository.getInstance().getActiveWeather();
        if (data != null) {
            tvTempC.setText(String.format(Locale.US, "%d °C", data.getTempC()));
            tvHumidity.setText(String.format(Locale.US, "%d %%", data.getHumidity()));
            tvStormIndex.setText(String.format(Locale.US, "%d / 10", data.getStormIndex()));
            tvAutoNoise.setText(String.format(Locale.US, "+%d%%", data.getAutoAtmosphericNoise()));
        }
    }
}