package com.pharmacy.pharmacy_sell_app.util;


import androidx.lifecycle.MutableLiveData;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResourceCallback<T> implements Callback<T> {

    private final MutableLiveData<Resource<T>> out;

    public ResourceCallback(MutableLiveData<Resource<T>> out) {
        this.out = out;
    }

    @Override
    public void onResponse(Call<T> call, Response<T> response) {
        if(response.isSuccessful() && response.body() != null) out.setValue(Resource.success(response.body()));
        else out.setValue(Resource.error(ErrorParser.message(response), response.code()));
    }

    @Override
    public void onFailure(Call<T> call, Throwable t) {
        out.setValue(Resource.error("Нет связи с сервером", 0));
    }
}
