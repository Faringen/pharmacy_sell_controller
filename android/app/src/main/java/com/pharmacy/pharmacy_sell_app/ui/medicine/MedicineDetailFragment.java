package com.pharmacy.pharmacy_sell_app.ui.medicine;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.pharmacy.pharmacy_sell_app.R;
import com.pharmacy.pharmacy_sell_app.data.local.TokenStorage;
import com.pharmacy.pharmacy_sell_app.data.model.Batch;
import com.pharmacy.pharmacy_sell_app.data.model.Medicine;
import com.pharmacy.pharmacy_sell_app.util.DateUtils;
import com.pharmacy.pharmacy_sell_app.util.Resource;
import com.pharmacy.pharmacy_sell_app.util.Session;

import java.util.List;
import java.util.Locale;

public class MedicineDetailFragment extends Fragment {
    private MedicineDetailViewModel vm;
    private LinearLayout llInfo, llBatches;
    private TextView tvTitle, tvBadge, tvError;
    private ProgressBar progress;
    private Medicine medicine;
    private List<Batch> batches;

    public MedicineDetailFragment() { super(R.layout.fragment_medicine_detail); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        long id = requireArguments().getLong("medicineId");
        llInfo = v.findViewById(R.id.llInfo);
        llBatches = v.findViewById(R.id.llBatches);
        tvTitle = v.findViewById(R.id.tvTitle);
        tvBadge = v.findViewById(R.id.tvBadge);
        tvError = v.findViewById(R.id.tvError);
        progress = v.findViewById(R.id.progress);

        v.findViewById(R.id.tvBack).setOnClickListener(x ->
                NavHostFragment.findNavController(this).popBackStack());

        boolean admin = "ADMIN".equals(new TokenStorage(requireContext()).getRole());
        v.findViewById(R.id.llAdmin).setVisibility(admin ? View.VISIBLE : View.GONE);
        v.findViewById(R.id.btnSale).setVisibility(admin ? View.GONE : View.VISIBLE);

        View.OnClickListener soon = x ->
                Toast.makeText(requireContext(), "Скоро будет", Toast.LENGTH_SHORT).show();
        v.findViewById(R.id.btnEdit).setOnClickListener(soon);
        v.findViewById(R.id.btnWriteOff).setOnClickListener(soon);
        v.findViewById(R.id.btnSale).setOnClickListener(soon);

        vm = new ViewModelProvider(this).get(MedicineDetailViewModel.class);

        vm.getMedicine().observe(getViewLifecycleOwner(), res -> {
            progress.setVisibility(res.status == Resource.Status.LOADING ? View.VISIBLE : View.GONE);
            if (res.status == Resource.Status.SUCCESS) {
                medicine = res.data;
                fillInfo();
                updateBadge();
            } else if (res.status == Resource.Status.ERROR) {
                handleError(res);
            }
        });

        vm.getBatches().observe(getViewLifecycleOwner(), res -> {
            if (res.status == Resource.Status.SUCCESS) {
                batches = res.data;
                fillBatches();
                updateBadge();
            } else if (res.status == Resource.Status.ERROR) {
                handleError(res);
            }
        });

        if (vm.getMedicine().getValue() == null) vm.load(id);
    }

    private void fillInfo() {
        tvTitle.setText(medicine.tradeName);
        llInfo.removeAllViews();
        addRow(llInfo, "МНН", medicine.innName);
        addRow(llInfo, "Категория", medicine.category != null ? medicine.category.name : "—");
        addRow(llInfo, "Форма, дозировка", medicine.dosageForm + ", " + medicine.dosage);
        addRow(llInfo, "Производитель", medicine.manufacturer);
        addRow(llInfo, "Штрихкод", medicine.barcode);
        addRow(llInfo, "Цена", String.format(Locale.getDefault(), "%.2f ₽", medicine.price));
        addRow(llInfo, "Рецептурный", medicine.prescription ? "Да" : "Нет");
    }

    private void fillBatches() {
        llBatches.removeAllViews();
        if (batches.isEmpty()) {
            addRow(llBatches, "Нет партий на складе", "");
            return;
        }
        for (Batch b : batches) {
            View row = addRow(llBatches, "Серия " + b.series + " · до " + DateUtils.format(b.expiryDate),
                    b.qtyLeft + " шт.");
            if (DateUtils.isExpired(b.expiryDate)) {
                ((TextView) row.findViewById(R.id.tvKey))
                        .setTextColor(requireContext().getColor(R.color.error));
            }
        }
    }

    private void updateBadge() {
        if (medicine == null || batches == null) return;
        int total = 0;
        for (Batch b : batches) total += b.qtyLeft;
        tvBadge.setVisibility(total < medicine.minStock ? View.VISIBLE : View.GONE);
    }

    private View addRow(LinearLayout parent, String key, String value) {
        View row = getLayoutInflater().inflate(R.layout.item_kv, parent, false);
        ((TextView) row.findViewById(R.id.tvKey)).setText(key);
        ((TextView) row.findViewById(R.id.tvValue)).setText(value);
        parent.addView(row);
        return row;
    }

    private void handleError(Resource<?> res) {
        if (res.code == 401) {
            Session.logout(requireActivity());
        } else {
            tvError.setText(res.message);
            tvError.setVisibility(View.VISIBLE);
        }
    }
}