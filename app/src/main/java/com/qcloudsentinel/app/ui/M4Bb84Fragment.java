package com.qcloudsentinel.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.QuantumEavesdropChecker;

import java.util.Locale;

public class M4Bb84Fragment extends Fragment {

    private TextView tvManualNoiseM4, tvQberValueM4, tvThresholdM4, tvChannelSafetyM4, tvKeyIdM4;
    private SeekBar sbNoiseM4;
    private SwitchMaterial switchEveM4;
    private MaterialButton btnRotateKeyM4;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m4_bb84, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvManualNoiseM4 = view.findViewById(R.id.tvManualNoiseM4);
        sbNoiseM4 = view.findViewById(R.id.sbNoiseM4);
        switchEveM4 = view.findViewById(R.id.switchEveM4);
        tvQberValueM4 = view.findViewById(R.id.tvQberValueM4);
        tvThresholdM4 = view.findViewById(R.id.tvThresholdM4);
        tvChannelSafetyM4 = view.findViewById(R.id.tvChannelSafetyM4);
        tvKeyIdM4 = view.findViewById(R.id.tvKeyIdM4);
        btnRotateKeyM4 = view.findViewById(R.id.btnRotateKeyM4);

        AppStateRepository repo = AppStateRepository.getInstance();

        sbNoiseM4.setProgress(repo.getManualNoiseLevel());
        tvManualNoiseM4.setText(String.format(Locale.US, "%d%%", repo.getManualNoiseLevel()));
        switchEveM4.setChecked(repo.isEavesdropEnabled());

        updateBb84Ui();

        sbNoiseM4.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvManualNoiseM4.setText(String.format(Locale.US, "%d%%", progress));
                repo.setManualNoiseLevel(progress);
                updateBb84Ui();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        switchEveM4.setOnCheckedChangeListener((buttonView, isChecked) -> {
            repo.setEavesdropEnabled(isChecked);
            updateBb84Ui();
        });

        btnRotateKeyM4.setOnClickListener(v -> {
            repo.rotateQuantumKey();
            updateBb84Ui();
        });
    }

    private void updateBb84Ui() {
        AppStateRepository repo = AppStateRepository.getInstance();
        QuantumEavesdropChecker.QberResult result = repo.getLastQberResult();

        if (result != null) {
            tvQberValueM4.setText(String.format(Locale.US, "%.1f%%", result.getQberPercent()));
            tvThresholdM4.setText(String.format(Locale.US, "<= %.1f%% (%s)", result.getThresholdUsed(), repo.getActivePriority()));

            if (result.isChannelSafe()) {
                tvChannelSafetyM4.setText("SAFE");
                tvChannelSafetyM4.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_synced));
            } else {
                tvChannelSafetyM4.setText("UNSAFE");
                tvChannelSafetyM4.setTextColor(ContextCompat.getColor(requireContext(), R.color.quantum_status_blocked));
            }
        }

        tvKeyIdM4.setText("Key ID: " + repo.getActiveQuantumKeyId());

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateSummaryDashboard();
        }
    }
}