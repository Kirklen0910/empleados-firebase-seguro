package com.grupo5.empleados;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo5.empleados.adapter.EmpleadoAdapter;
import com.grupo5.empleados.data.FirebaseRepo;
import com.grupo5.empleados.model.Empleado;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements EmpleadoAdapter.Acciones {

    private EmpleadoAdapter adapter;
    private TextView tvVacio, tvContador, tvSinConexion;
    private ProgressBar progress;
    private EditText etBuscar;

    private DatabaseReference refEmpleados;
    private ValueEventListener escuchaEmpleados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvVacio = findViewById(R.id.tvVacio);
        tvContador = findViewById(R.id.tvContador);
        tvSinConexion = findViewById(R.id.tvSinConexion);
        progress = findViewById(R.id.progress);
        etBuscar = findViewById(R.id.etBuscar);

        RecyclerView rv = findViewById(R.id.rvEmpleados);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmpleadoAdapter(this);
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAgregar);
        fab.setOnClickListener(v -> startActivity(new Intent(this, EmpleadoFormActivity.class)));

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override
            public void afterTextChanged(Editable s) {
                adapter.setFiltro(s.toString());
                actualizarEstado();
            }
        });

        FirebaseRepo.escucharConexion(conectado -> {
            if (conectado) {
                tvSinConexion.setVisibility(View.GONE);
            } else {
                tvSinConexion.postDelayed(() -> {
                    if (!FirebaseRepo.estaConectado()) tvSinConexion.setVisibility(View.VISIBLE);
                }, 3000);
            }
        });

        refEmpleados = FirebaseRepo.empleados();
        escucharEmpleados();
    }

    private void escucharEmpleados() {
        progress.setVisibility(View.VISIBLE);
        escuchaEmpleados = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Empleado> lista = new ArrayList<>();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    try {
                        Empleado e = hijo.getValue(Empleado.class);
                        if (e != null) {
                            e.setId(hijo.getKey());
                            lista.add(e);
                        }
                    } catch (Exception ex) {
                    }
                }
                lista.sort((a, b) -> a.nombreCompleto().compareToIgnoreCase(b.nombreCompleto()));
                adapter.setEmpleados(lista);
                progress.setVisibility(View.GONE);
                actualizarEstado();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progress.setVisibility(View.GONE);
                mostrarError(FirebaseRepo.mensajeError(error));
            }
        };
        refEmpleados.addValueEventListener(escuchaEmpleados);
    }

    private void actualizarEstado() {
        int total = adapter.getTotal();
        int visibles = adapter.getItemCount();
        tvContador.setText(visibles == total
                ? total + " empleado(s)"
                : visibles + " de " + total + " empleado(s)");
        if (visibles == 0) {
            tvVacio.setVisibility(View.VISIBLE);
            tvVacio.setText(total == 0
                    ? "Aún no hay empleados.\nToca + para agregar el primero."
                    : "Ningún empleado coincide con la búsqueda.");
        } else {
            tvVacio.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditar(Empleado e) {
        Intent i = new Intent(this, EmpleadoFormActivity.class);
        i.putExtra(EmpleadoFormActivity.EXTRA_ID, e.getId());
        startActivity(i);
    }

    @Override
    public void onEliminar(Empleado e) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar empleado")
                .setMessage("¿Seguro que deseas eliminar a " + e.nombreCompleto() + "? Esta acción no se puede deshacer.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (d, w) -> eliminar(e))
                .show();
    }

    private void eliminar(Empleado e) {
        if (!FirebaseRepo.estaConectado()) {
            Toast.makeText(this, "Sin conexión: se eliminará en Firebase cuando vuelva el Internet",
                    Toast.LENGTH_LONG).show();
        }
        refEmpleados.child(e.getId()).removeValue((error, ref) -> {
            if (error == null) {
                Snackbar.make(findViewById(R.id.raiz), "Empleado eliminado", Snackbar.LENGTH_SHORT).show();
            } else {
                mostrarError("No se pudo eliminar. " + FirebaseRepo.mensajeError(error));
            }
        });
    }

    private void mostrarError(String mensaje) {
        Snackbar.make(findViewById(R.id.raiz), mensaje, Snackbar.LENGTH_LONG)
                .setBackgroundTint(getColor(R.color.rojo))
                .setTextColor(getColor(R.color.blanco))
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (refEmpleados != null && escuchaEmpleados != null) {
            refEmpleados.removeEventListener(escuchaEmpleados);
        }
    }
}
