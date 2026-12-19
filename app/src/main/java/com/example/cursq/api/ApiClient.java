package com.example.cursq.api;

import android.content.Context;

import com.example.cursq.BuildConfig;
import com.example.cursq.model.ErrorResponse;
import com.example.cursq.storage.AuthStore;
import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static EventApi api;
    private static final Gson gson = new Gson();

    public static synchronized EventApi get(Context context) {
        if (api == null) {
            api = build(context.getApplicationContext());
        }
        return api;
    }

    private static EventApi build(Context context) {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    String token = AuthStore.token(context);
                    if (token == null) {
                        return chain.proceed(original);
                    }
                    Request withAuth = original.newBuilder()
                            .header("Authorization", "Bearer " + token)
                            .build();
                    return chain.proceed(withAuth);
                })
                .addInterceptor(logging)
                .build();

        return new Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(EventApi.class);
    }

    /** Текст ошибки из тела ответа вида {"message": "..."} или null. */
    public static String errorMessage(Response<?> response) {
        if (response.errorBody() == null) {
            return null;
        }
        try {
            String body = response.errorBody().string();
            ErrorResponse error = gson.fromJson(body, ErrorResponse.class);
            return error == null ? null : error.getMessage();
        } catch (Exception e) {
            return null;
        }
    }
}
