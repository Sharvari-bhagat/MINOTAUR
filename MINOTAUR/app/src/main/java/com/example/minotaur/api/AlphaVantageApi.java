package com.example.minotaur.api;

import com.google.gson.JsonObject;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.QueryMap;

public interface AlphaVantageApi {
    @GET("query")
    Call<JsonObject> getStock(@QueryMap Map<String, String> options);
}
