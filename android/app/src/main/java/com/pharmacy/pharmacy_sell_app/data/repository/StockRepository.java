package com.pharmacy.pharmacy_sell_app.data.repository;

import android.content.Context;

import androidx.lifecycle.MutableLiveData;

import com.pharmacy.pharmacy_sell_app.data.api.ApiClient;
import com.pharmacy.pharmacy_sell_app.data.api.PharmacyApi;
import com.pharmacy.pharmacy_sell_app.data.model.StockItem;
import com.pharmacy.pharmacy_sell_app.util.ErrorParser;
import com.pharmacy.pharmacy_sell_app.util.Resource;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StockRepository {
    private final PharmacyApi api;

    public StockRepository(Context context) { api = ApiClient.get(context); }

    public void load(boolean onlyLow, MutableLiveData<Resource<List<StockItem>>> out) {
        out.setValue(Resource.loading());
        Call<List<StockItem>> call = onlyLow ? api.stockLow() : api.stock();
        call.enqueue(new Callback<List<StockItem>>() {
            @Override
            public void onResponse(Call<List<StockItem>> c, Response<List<StockItem>> r) {
                if (r.isSuccessful() && r.body() != null) out.setValue(Resource.success(r.body()));
                else out.setValue(Resource.error(ErrorParser.message(r), r.code()));
            }
            @Override
            public void onFailure(Call<List<StockItem>> c, Throwable t) {
                out.setValue(Resource.error("Нет связи с сервером", 0));
            }
        });
    }
}
