package com.pharmacy.pharmacy_sell_app.ui.stock;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pharmacy.pharmacy_sell_app.data.model.StockItem;
import com.pharmacy.pharmacy_sell_app.data.repository.StockRepository;
import com.pharmacy.pharmacy_sell_app.util.Resource;

import java.util.List;

public class StockViewModel extends AndroidViewModel {
    private final StockRepository repo;
    private final MutableLiveData<Resource<List<StockItem>>> state = new MutableLiveData<>();
    private boolean onlyLow = false;

    public StockViewModel(@NonNull Application app) {
        super(app);
        repo = new StockRepository(app);
    }

    public LiveData<Resource<List<StockItem>>> getState() { return state; }

    public void setOnlyLow(boolean value) { onlyLow = value; reload(); }

    public void reload() { repo.load(onlyLow, state); }
}
