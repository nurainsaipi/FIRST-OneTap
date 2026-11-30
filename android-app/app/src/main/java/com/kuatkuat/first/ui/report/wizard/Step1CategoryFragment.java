package com.kuatkuat.first.ui.report.wizard;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.kuatkuat.first.R;

public class Step1CategoryFragment extends Fragment {

    private ReportDraftViewModel viewModel;

    private LinearLayout cardTraffic, cardMedical, cardFire, cardCrime, cardDisaster, cardOther;
    private ImageView iconTraffic, iconMedical, iconFire, iconCrime, iconDisaster, iconOther;
    private TextView tvTraffic, tvMedical, tvFire, tvCrime, tvDisaster, tvOther;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wizard_step1, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ReportDraftViewModel.class);

        initViews(view);
        setupClickListeners();

        viewModel.getCategory().observe(getViewLifecycleOwner(), this::updateSelectionUi);
    }

    private void initViews(View view) {
        cardTraffic = view.findViewById(R.id.cardCatTraffic);
        cardMedical = view.findViewById(R.id.cardCatMedical);
        cardFire = view.findViewById(R.id.cardCatFire);
        cardCrime = view.findViewById(R.id.cardCatCrime);
        cardDisaster = view.findViewById(R.id.cardCatDisaster);
        cardOther = view.findViewById(R.id.cardCatOther);

        iconTraffic = view.findViewById(R.id.iconCatTraffic);
        iconMedical = view.findViewById(R.id.iconCatMedical);
        iconFire = view.findViewById(R.id.iconCatFire);
        iconCrime = view.findViewById(R.id.iconCatCrime);
        iconDisaster = view.findViewById(R.id.iconCatDisaster);
        iconOther = view.findViewById(R.id.iconCatOther);

        tvTraffic = view.findViewById(R.id.tvCatTraffic);
        tvMedical = view.findViewById(R.id.tvCatMedical);
        tvFire = view.findViewById(R.id.tvCatFire);
        tvCrime = view.findViewById(R.id.tvCatCrime);
        tvDisaster = view.findViewById(R.id.tvCatDisaster);
        tvOther = view.findViewById(R.id.tvCatOther);
    }

    private void setupClickListeners() {
        cardTraffic.setOnClickListener(v -> viewModel.setCategory("traffic", getString(R.string.cat_traffic)));
        cardMedical.setOnClickListener(v -> viewModel.setCategory("medical", getString(R.string.cat_medical)));
        cardFire.setOnClickListener(v -> viewModel.setCategory("fire", getString(R.string.cat_fire)));
        cardCrime.setOnClickListener(v -> viewModel.setCategory("crime", getString(R.string.cat_crime)));
        cardDisaster.setOnClickListener(v -> viewModel.setCategory("disaster", getString(R.string.cat_disaster)));
        cardOther.setOnClickListener(v -> viewModel.setCategory("other", getString(R.string.cat_other)));
    }

    private void updateSelectionUi(String selectedCategory) {
        setCardState(cardTraffic, iconTraffic, tvTraffic, "traffic".equals(selectedCategory), ContextCompat.getColor(requireContext(), R.color.primary_blue));
        setCardState(cardMedical, iconMedical, tvMedical, "medical".equals(selectedCategory), ContextCompat.getColor(requireContext(), R.color.emergency_red));
        setCardState(cardFire, iconFire, tvFire, "fire".equals(selectedCategory), Color.parseColor("#EA580C"));
        setCardState(cardCrime, iconCrime, tvCrime, "crime".equals(selectedCategory), Color.parseColor("#4338CA"));
        setCardState(cardDisaster, iconDisaster, tvDisaster, "disaster".equals(selectedCategory), Color.parseColor("#0D9488"));
        setCardState(cardOther, iconOther, tvOther, "other".equals(selectedCategory), ContextCompat.getColor(requireContext(), R.color.text_secondary));
    }

    private void setCardState(LinearLayout card, ImageView icon, TextView label, boolean isSelected, int defaultIconColor) {
        if (isSelected) {
            card.setBackgroundResource(R.drawable.bg_card_selected);
            icon.setColorFilter(Color.WHITE);
            label.setTextColor(Color.WHITE);
        } else {
            card.setBackgroundResource(R.drawable.bg_card_selectable);
            icon.setColorFilter(defaultIconColor);
            label.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        }
    }
}
