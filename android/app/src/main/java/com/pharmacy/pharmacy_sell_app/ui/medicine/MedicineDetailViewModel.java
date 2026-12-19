package com.pharmacy.pharmacy_sell_app.ui.medicine;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pharmacy.pharmacy_sell_app.data.model.Batch;
import com.pharmacy.pharmacy_sell_app.data.model.Medicine;
import com.pharmacy.pharmacy_sell_app.data.repository.MedicineRepository;
import com.pharmacy.pharmacy_sell_app.util.Resource;

import java.util.List;

public class MedicineDetailViewModel extends AndroidViewModel {
    private final MedicineRepository repo;
    private final MutableLiveData<Resource<Medicine>> medicine = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Batch>>> batches = new MutableLiveData<>();

    public MedicineDetailViewModel(@NonNull Application app) {
        super(app);
        repo = new MedicineRepository(app);
    }

    public LiveData<Resource<Medicine>> getMedicine() { return medicine; }
    public LiveData<Resource<List<Batch>>> getBatches() { return batches; }

    public void load(long id) {
        repo.medicine(id, medicine);
        repo.batches(id, batches);
    }
}