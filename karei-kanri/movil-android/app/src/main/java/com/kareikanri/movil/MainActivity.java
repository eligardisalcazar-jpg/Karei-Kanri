package com.kareikanri.movil;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.time.LocalDate;
import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Pantalla principal: consulta de lavadoras (búsqueda y filtros) y reserva. */
public class MainActivity extends AppCompatActivity {

    private LavadoraAdapter adapter;
    private EditText etBuscar;
    private String estadoActual = null;   // null = Todos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etBuscar = findViewById(R.id.etBuscar);
        RecyclerView rv = findViewById(R.id.rvLavadoras);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new LavadoraAdapter(this::mostrarDialogoReserva);
        rv.setAdapter(adapter);

        findViewById(R.id.btnTodos).setOnClickListener(v -> filtrar(null));
        findViewById(R.id.btnDisp).setOnClickListener(v -> filtrar("DISPONIBLE"));
        findViewById(R.id.btnUso).setOnClickListener(v -> filtrar("EN_USO"));
        findViewById(R.id.btnMant).setOnClickListener(v -> filtrar("MANTENIMIENTO"));

        etBuscar.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { cargar(); }
            public void afterTextChanged(Editable s) {}
        });
        cargar();
    }

    private void filtrar(String estado) { estadoActual = estado; cargar(); }

    /** Consulta la API con el estado y texto de búsqueda actuales. */
    private void cargar() {
        String q = etBuscar.getText().toString().trim();
        RetrofitClient.get().listar(estadoActual, q.isEmpty() ? null : q)
                .enqueue(new Callback<List<Lavadora>>() {
                    @Override public void onResponse(Call<List<Lavadora>> c, Response<List<Lavadora>> r) {
                        if (r.isSuccessful() && r.body() != null) adapter.setDatos(r.body());
                    }
                    @Override public void onFailure(Call<List<Lavadora>> c, Throwable t) {
                        Toast.makeText(MainActivity.this, "Sin conexión con el servidor", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /** Pide el nombre del cliente y crea la reserva (hoy → mañana por defecto). */
    private void mostrarDialogoReserva(Lavadora l) {
        EditText et = new EditText(this);
        et.setHint("Nombre del cliente");
        new AlertDialog.Builder(this)
                .setTitle("Reservar " + l.codigo + " - " + l.modelo)
                .setView(et)
                .setPositiveButton("Reservar", (d, w) -> {
                    String nombre = et.getText().toString().trim();
                    if (nombre.isEmpty()) {
                        Toast.makeText(this, "Ingrese el nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    enviarReserva(new ReservaRequest(l.id, nombre,
                            LocalDate.now().toString(), LocalDate.now().plusDays(1).toString()));
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void enviarReserva(ReservaRequest req) {
        RetrofitClient.get().reservar(req).enqueue(new Callback<ResponseBody>() {
            @Override public void onResponse(Call<ResponseBody> c, Response<ResponseBody> r) {
                Toast.makeText(MainActivity.this,
                        r.isSuccessful() ? "Reserva creada" : "No se pudo reservar", Toast.LENGTH_SHORT).show();
                cargar();
            }
            @Override public void onFailure(Call<ResponseBody> c, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
