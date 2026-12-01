package com.grupo5.empleados.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo5.empleados.R;
import com.grupo5.empleados.model.Empleado;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.VH> {

    public interface Acciones {
        void onEditar(Empleado e);
        void onEliminar(Empleado e);
    }

    private final List<Empleado> todos = new ArrayList<>();
    private final List<Empleado> visibles = new ArrayList<>();
    private final Acciones acciones;
    private String filtro = "";
    private String uidActual = "";
    private final NumberFormat moneda = NumberFormat.getNumberInstance(new Locale("es", "HN"));

    public EmpleadoAdapter(Acciones acciones) {
        this.acciones = acciones;
        moneda.setMinimumFractionDigits(2);
        moneda.setMaximumFractionDigits(2);
    }

    public void setEmpleados(List<Empleado> lista) {
        todos.clear();
        todos.addAll(lista);
        aplicarFiltro();
    }

    public void setUidActual(String uid) {
        uidActual = uid == null ? "" : uid;
    }

    public void setFiltro(String texto) {
        filtro = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        aplicarFiltro();
    }

    public int getTotal() {
        return todos.size();
    }

    @SuppressWarnings("NotifyDataSetChanged")
    private void aplicarFiltro() {
        visibles.clear();
        for (Empleado e : todos) {
            if (filtro.isEmpty() || contiene(e.nombreCompleto()) || contiene(e.getDepartamento())) {
                visibles.add(e);
            }
        }
        notifyDataSetChanged();
    }

    private boolean contiene(String campo) {
        return campo != null && campo.toLowerCase(Locale.ROOT).contains(filtro);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_empleado, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Empleado e = visibles.get(position);
        String nombre = e.nombreCompleto();
        h.tvInicial.setText(nombre.isEmpty() ? "?" : nombre.substring(0, 1).toUpperCase(Locale.ROOT));
        h.tvNombre.setText(nombre);
        h.tvPuesto.setText(texto(e.getPuesto()) + " · " + texto(e.getDepartamento()));
        h.tvContacto.setText(texto(e.getCorreo()) + "\nTel. " + texto(e.getTelefono()));
        h.tvSalario.setText("L " + moneda.format(e.getSalario()));
        h.tvFecha.setText("Ingreso: " + texto(e.getFechaIngreso()));

        boolean esMio = !uidActual.isEmpty() && uidActual.equals(e.getUid());
        h.tvDueno.setText(esMio ? "Registrado por ti" : "Registrado por otro usuario");
        h.tvDueno.getBackground().mutate().setTint(h.itemView.getContext().getColor(esMio ? R.color.verde : R.color.gris));

        h.itemView.setOnClickListener(v -> acciones.onEditar(e));
        h.btnEliminar.setOnClickListener(v -> acciones.onEliminar(e));
    }

    private static String texto(String s) {
        return s == null || s.isEmpty() ? "—" : s;
    }

    @Override
    public int getItemCount() {
        return visibles.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvInicial, tvNombre, tvPuesto, tvContacto, tvSalario, tvFecha, tvDueno;
        final ImageButton btnEliminar;

        VH(@NonNull View v) {
            super(v);
            tvInicial = v.findViewById(R.id.tvInicial);
            tvNombre = v.findViewById(R.id.tvNombre);
            tvPuesto = v.findViewById(R.id.tvPuesto);
            tvContacto = v.findViewById(R.id.tvContacto);
            tvSalario = v.findViewById(R.id.tvSalario);
            tvFecha = v.findViewById(R.id.tvFecha);
            tvDueno = v.findViewById(R.id.tvDueno);
            btnEliminar = v.findViewById(R.id.btnEliminar);
        }
    }
}
