package ar.edu.davinci.demo2026.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface FeriadosApi {

    @GET("api/v4/Holidays/AR/{anio}")
    Call<List<Feriado>> obtenerFeriados(
            @Path("anio") int anio
    );
}