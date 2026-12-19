package com.pharmacy.pharmacy_sell_app.ui.stock;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.pharmacy.pharmacy_sell_app.R;
import com.pharmacy.pharmacy_sell_app.data.local.TokenStorage;
import com.pharmacy.pharmacy_sell_app.data.model.StockItem;
import com.pharmacy.pharmacy_sell_app.ui.login.LoginActivity;
import com.pharmacy.pharmacy_sell_app.util.Resource;
import com.pharmacy.pharmacy_sell_app.util.Session;

import java.util.ArrayList;
import java.util.List;

public class StockFragment extends Fragment {
    private StockViewModel vm;
    private StockAdapter adapter;
    private List<StockItem> all = new ArrayList<>();
    private EditText etSearch;
    private TextView tvState;
    private ProgressBar progress;

    public StockFragment() { super(R.layout.fragment_stock); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(StockViewModel.class);
        etSearch = v.findViewById(R.id.etSearch);
        tvState = v.findViewById(R.id.tvState);
        progress = v.findViewById(R.id.progress);

        adapter = new StockAdapter();
        RecyclerView rv = v.findViewById(R.id.rvStock);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        ChipGroup chips = v.findViewById(R.id.chips);
        chips.setOnCheckedStateChangeListener((group, ids) ->
                vm.setOnlyLow(ids.contains(R.id.chipLow)));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) { }
        });

        vm.getState().observe(getViewLifecycleOwner(), res -> {
            progress.setVisibility(res.status == Resource.Status.LOADING ? View.VISIBLE : View.GONE);
            if (res.status == Resource.Status.SUCCESS) {
                all = res.data;
                applyFilter();
            } else if (res.status == Resource.Status.ERROR) {
                if (res.code == 401) {
                    Toast.makeText(requireContext(), "401: " + res.message, Toast.LENGTH_LONG).show();
                    Session.logout(requireActivity());
                }
                else showMessage(res.message);
            }
        });

        if (vm.getState().getValue() == null) vm.reload();

        adapter.setOnItemClick(item -> {
            Bundle args = new Bundle();
            args.putLong("medicineId", item.id);
            NavHostFragment.findNavController(this).navigate(R.id.medicineDetailFragment, args);
        });
    }

    private void applyFilter() {
        String q = etSearch.getText().toString().trim().toLowerCase();
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : all) {
            if (item.tradeName.toLowerCase().contains(q)) result.add(item);
        }
        adapter.submit(result);
        if (result.isEmpty()) showMessage("Ничего не найдено");
        else tvState.setVisibility(View.GONE);
    }

    private void showMessage(String text) {
        adapter.submit(new ArrayList<>());
        tvState.setText(text);
        tvState.setVisibility(View.VISIBLE);
    }
}