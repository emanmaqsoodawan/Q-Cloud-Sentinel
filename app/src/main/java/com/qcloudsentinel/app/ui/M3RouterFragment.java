package com.qcloudsentinel.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.qcloudsentinel.app.R;
import com.qcloudsentinel.app.engine.AppStateRepository;
import com.qcloudsentinel.app.engine.QuantumProbabilityRouter;
import com.qcloudsentinel.app.model.CloudRegion;

import java.util.Locale;

public class M3RouterFragment extends Fragment {

    private TextView tvPrimaryRegion, tvPrimaryWeight, tvSecondaryRegion;
    private ProgressBar pbPrimaryWeight;
    private SwitchMaterial switchDualRegionSplit;
    private MaterialButton btnRecalculateRouter;

    private final QuantumProbabilityRouter router = new QuantumProbabilityRouter();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_m3_router, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvPrimaryRegion = view.findViewById(R.id.tvPrimaryRegion);
        tvPrimaryWeight = view.findViewById(R.id.tvPrimaryWeight);
        pbPrimaryWeight = view.findViewById(R.id.pbPrimaryWeight);
        switchDualRegionSplit = view.findViewById(R.id.switchDualRegionSplit);
        tvSecondaryRegion = view.findViewById(R.id.tvSecondaryRegion);
        btnRecalculateRouter = view.findViewById(R.id.btnRecalculateRouter);

        AppStateRepository repo = AppStateRepository.getInstance();
        switchDualRegionSplit.setChecked(repo.isDualRegionSplitEnabled());

        switchDualRegionSplit.setOnCheckedChangeListener((buttonView, isChecked) -> {
            repo.setDualRegionSplitEnabled(isChecked);
            updateRouterUi();
        });

        btnRecalculateRouter.setOnClickListener(v -> updateRouterUi());

        updateRouterUi();
    }

    private void updateRouterUi() {
        AppStateRepository repo = AppStateRepository.getInstance();
        router.calculateWeights(repo.getRegions());

        CloudRegion primary = router.selectOptimalRegion(repo.getRegions());
        if (primary != null) {
            tvPrimaryRegion.setText(primary.getRegionId() + " (" + primary.getRegionName() + ")");
            tvPrimaryWeight.setText(String.format(Locale.US, "Quantum Weight: %.1f%%", primary.getProbabilityWeight()));
            pbPrimaryWeight.setProgress((int) Math.round(primary.getProbabilityWeight()));
        } else {
            tvPrimaryRegion.setText("No Healthy Regions Available");
            tvPrimaryWeight.setText("Quantum Weight: 0.0%");
            pbPrimaryWeight.setProgress(0);
        }

        if (repo.isDualRegionSplitEnabled() && primary != null) {
            CloudRegion secondary = router.selectSecondaryRegion(repo.getRegions(), primary.getRegionId());
            if (secondary != null) {
                tvSecondaryRegion.setText(String.format(Locale.US, "Secondary Region: %s (%s - Weight: %.1f%%)",
                        secondary.getRegionId(), secondary.getRegionName(), secondary.getProbabilityWeight()));
            } else {
                tvSecondaryRegion.setText("Secondary Region: Single Path Fallback");
            }
        } else {
            tvSecondaryRegion.setText("Secondary Region: Disabled (Single-Path Mode)");
        }
    }
}