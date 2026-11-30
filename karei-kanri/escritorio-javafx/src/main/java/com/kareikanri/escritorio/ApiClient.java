package com.kareikanri.escritorio;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Cliente HTTP del escritorio hacia el backend de Karei Kanri. */
public class ApiClient {
    private static final String BASE = "http://localhost:8080/api";
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    /** Consulta lavadoras con filtro de estado (opcional) y texto de búsqueda (opcional). */
    public List<Lavadora> listar(String estado, String q) throws Exception {
        String url = BASE + "/lavadoras?estado=" + enc(estado) + "&q=" + enc(q);
        HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        return gson.fromJson(r.body(), new TypeToken<List<Lavadora>>() {}.getType());
    }

    /** Crea una reserva (hoy → mañana). Devuelve null si salió bien, o el mensaje de error. */
    public String reservar(Long lavadoraId, String cliente) throws Exception {
        String json = gson.toJson(Map.of(
                "lavadoraId", lavadoraId,
                "nombreCliente", cliente,
                "fechaInicio", LocalDate.now().toString(),
                "fechaFin", LocalDate.now().plusDays(1).toString()));
        HttpRequest req = HttpRequest.newBuilder(URI.create(BASE + "/reservas"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)).build();
        HttpResponse<String> r = http.send(req, HttpResponse.BodyHandlers.ofString());
        return r.statusCode() == 201 ? null : r.body();
    }

    private String enc(String s) {
        return s == null ? "" : URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
