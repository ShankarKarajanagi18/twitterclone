package com.example.twitterclone.api;

import android.util.Log;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    private static final String TAG = "RetrofitClient";
    private static volatile String BASE_URL = "http://10.0.2.2:5000/";
    private static volatile Retrofit retrofit;
    private static volatile ApiService apiService;
    private static final Object lock = new Object();

    private RetrofitClient() {}

    public static void initialize(String baseUrl) {
        if (baseUrl == null || baseUrl.isEmpty()) {
            Log.e(TAG, "Invalid base URL provided");
            return;
        }

        synchronized (lock) {
            BASE_URL = baseUrl;
            retrofit = null;
            apiService = null;
            Log.d(TAG, "BASE_URL set to: " + BASE_URL);
        }
    }

    public static Retrofit getClient() {
        if (retrofit == null) {
            synchronized (lock) {
                if (retrofit == null) {
                    try {
                        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
                        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

                        OkHttpClient client = new OkHttpClient.Builder()
                                .addInterceptor(logging)
                                .connectTimeout(30, TimeUnit.SECONDS)
                                .readTimeout(30, TimeUnit.SECONDS)
                                .writeTimeout(30, TimeUnit.SECONDS)
                                .build();

                        retrofit = new Retrofit.Builder()
                                .baseUrl(BASE_URL)
                                .client(client)
                                .addConverterFactory(GsonConverterFactory.create())
                                .build();

                        Log.d(TAG, "Retrofit client created successfully");
                    } catch (Exception e) {
                        Log.e(TAG, "Error creating Retrofit client: " + e.getMessage(), e);
                    }
                }
            }
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        if (apiService == null) {
            synchronized (lock) {
                if (apiService == null) {
                    try {
                        Retrofit client = getClient();
                        if (client != null) {
                            apiService = client.create(ApiService.class);
                            Log.d(TAG, "ApiService created successfully");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error creating ApiService: " + e.getMessage(), e);
                    }
                }
            }
        }
        return apiService;
    }
}
