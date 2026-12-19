package com.pharmacy.pharmacy_sell_app.data.repository;

import android.content.Context;

import androidx.lifecycle.MutableLiveData;

import com.pharmacy.pharmacy_sell_app.data.api.ApiClient;
import com.pharmacy.pharmacy_sell_app.data.api.PharmacyApi;
import com.pharmacy.pharmacy_sell_app.data.model.Batch;
import com.pharmacy.pharmacy_sell_app.data.model.Medicine;
import com.pharmacy.pharmacy_sell_app.util.Resource;
import com.pharmacy.pharmacy_sell_app.util.ResourceCallback;

import java.util.List;

public class MedicineRepository {
    private final PharmacyApi api;

    public MedicineRepository(Context context) {
        this.api = ApiClient.get(context);
    }

    public void medicine(long id, MutableLiveData<Resource<Medicine>> out) {
        out.setValue(Resource.loading());
        api.medicine(id).enqueue(new ResourceCallback<>(out));
    }

    public void batches(long id, MutableLiveData<Resource<List<Batch>>> out) {
        out.setValue(Resource.loading());
        api.batches(id).enqueue(new ResourceCallback<>(out));
    }
}
