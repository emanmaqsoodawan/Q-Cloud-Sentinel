package com.qcloudsentinel.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.CloudLatencyRadar;

public class M2RadarFragment extends Fragment {

    private MaterialButton btnProbeRadarM2, btnResetCircuitBreaker;
    private RecyclerView rvRegionsM2;
    private RegionAdapter adapter;
    private final CloudLatencyRadar radar = new CloudLatencyRadar();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m2_radar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        btnProbeRadarM2 = view.findViewById(R.id.btnProbeRadarM2);
        btnResetCircuitBreaker = view.findViewById(R.id.btnResetCircuitBreaker);
        rvRegionsM2 = view.findViewById(R.id.rvRegionsM2);

        adapter = new RegionAdapter();
        rvRegionsM2.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRegionsM2.setAdapter(adapter);

        AppStateRepository repo = AppStateRepository.getInstance();
        adapter.setRegions(repo.getRegions());

        btnProbeRadarM2.setOnClickListener(v -> probeRegions());
        btnResetCircuitBreaker.setOnClickListener(v -> {
            radar.resetCircuitBreakers(repo.getRegions());
            adapter.setRegions(repo.getRegions());
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).updateSummaryDashboard();
            }
        });
    }

    private void probeRegions() {
        AppStateRepository repo = AppStateRepository.getInstance();
        btnProbeRadarM2.setEnabled(false);
        int stormIndex = repo.getActiveWeather() != null ? repo.getActiveWeather().getStormIndex() : 0;
        radar.probeRegionsAsync(repo.getRegions(), stormIndex, repo.isOfflineMode(), newRegions -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    btnProbeRadarM2.setEnabled(true);
                    repo.setRegions(newRegions);
                    adapter.setRegions(newRegions);
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).updateSummaryDashboard();
                    }
                });
            }
        });
    }
}