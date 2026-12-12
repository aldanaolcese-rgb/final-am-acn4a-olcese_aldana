package ar.edu.davinci.demo2026.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL =
            "https://nagerholidays.com/";

    private static final Retrofit retrofit =
            new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();

    public static FeriadosApi getFeriadosApi() {

        return retrofit.create(FeriadosApi.class);
    }
}