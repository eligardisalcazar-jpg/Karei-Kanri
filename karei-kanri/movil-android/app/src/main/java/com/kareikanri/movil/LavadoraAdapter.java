package com.kareikanri.movil;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/** Muestra cada lavadora como tarjeta con su estado y botón Reservar. */
public class LavadoraAdapter extends RecyclerView.Adapter<LavadoraAdapter.VH> {

    public interface OnReservar { void reservar(Lavadora l); }

    private final List<Lavadora> datos = new ArrayList<>();
    private final OnReservar listener;

    public LavadoraAdapter(OnReservar listener) { this.listener = listener; }

    public void setDatos(List<Lavadora> nuevos) {
        datos.clear();
        datos.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lavadora, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Lavadora l = datos.get(pos);
        h.codigo.setText(l.codigo);
        h.modelo.setText(l.modelo);
        h.estado.setText(l.estadoEtiqueta);
        int color = "DISPONIBLE".equals(l.estado) ? Color.parseColor("#16A34A")
                  : "EN_USO".equals(l.estado)     ? Color.parseColor("#DC2626")
                                                  : Color.parseColor("#6B7280");
        h.estado.setTextColor(color);
        boolean libre = "DISPONIBLE".equals(l.estado);
        h.btn.setVisibility(libre ? View.VISIBLE : View.GONE);
        h.btn.setOnClickListener(x -> listener.reservar(l));
    }

    @Override public int getItemCount() { return datos.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView codigo, modelo, estado;
        Button btn;
        VH(View v) {
            super(v);
            codigo = v.findViewById(R.id.tvCodigo);
            modelo = v.findViewById(R.id.tvModelo);
            estado = v.findViewById(R.id.tvEstado);
            btn = v.findViewById(R.id.btnReservar);
        }
    }
}
