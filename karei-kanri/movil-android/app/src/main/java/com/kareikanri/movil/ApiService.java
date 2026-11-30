package com.kareikanri.movil;

import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/** Contrato Retrofit con el backend de Karei Kanri. */
public interface ApiService {
    @GET("api/lavadoras")
    Call<List<Lavadora>> listar(@Query("estado") String estado, @Query("q") String q);

    @POST("api/reservas")
    Call<ResponseBody> reservar(@Body ReservaRequest request);
}
