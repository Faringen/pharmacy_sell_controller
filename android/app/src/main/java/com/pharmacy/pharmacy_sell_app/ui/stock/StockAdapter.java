package com.pharmacy.pharmacy_sell_app.ui.stock;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pharmacy.pharmacy_sell_app.R;
import com.pharmacy.pharmacy_sell_app.data.model.StockItem;

import java.util.ArrayList;
import java.util.List;

public class StockAdapter extends RecyclerView.Adapter<StockAdapter.Holder> {
    private List<StockItem> items = new ArrayList<>();

    public void submit(List<StockItem> list) {
        items = list;
        notifyDataSetChanged();
    }

    private OnItemClick listener;
    public void setOnItemClick(OnItemClick l) { listener = l; }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        StockItem item = items.get(position);
        h.tvName.setText(item.tradeName);
        h.tvMin.setText("Мин. остаток: " + item.minStock);
        if (item.isLow()) {
            h.tvStock.setText("Мало: " + item.stock + " шт.");
            h.tvStock.setBackgroundResource(R.drawable.bg_badge_low);
            h.tvStock.setTextColor(h.itemView.getContext().getColor(R.color.warn_text));
            h.tvStock.setPadding(24, 8, 24, 8);
        } else {
            h.tvStock.setText(item.stock + " шт.");
            h.tvStock.setBackground(null);
            h.tvStock.setTextColor(h.itemView.getContext().getColor(R.color.primary));
            h.tvStock.setPadding(0, 0, 0, 0);
        }
        h.itemView.setOnClickListener(v -> { if (listener != null) listener.onClick(item); });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView tvName, tvMin, tvStock;
        Holder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvName);
            tvMin = v.findViewById(R.id.tvMin);
            tvStock = v.findViewById(R.id.tvStock);
        }
    }

    public interface OnItemClick {
        void onClick(StockItem item);
    }
}
