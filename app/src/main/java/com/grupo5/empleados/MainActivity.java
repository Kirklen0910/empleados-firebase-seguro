package com.grupo5.empleados;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo5.empleados.adapter.EmpleadoAdapter;
import com.grupo5.empleados.data.FirebaseRepo;
import com.grupo5.empleados.data.Monitoreo;
import com.grupo5.empleados.data.Notificaciones;
import com.grupo5.empleados.model.Empleado;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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
    private FirebaseUser usuario;

    private final ActivityResultLauncher<String> permisoNotificaciones =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (!concedido) {
                    Toast.makeText(this, "Sin permiso no se mostrarán las notificaciones", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            irALogin();
            return;
        }
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setSubtitle("Sesión: " + usuario.getEmail());

        Monitoreo.usuario(usuario.getUid());
        Monitoreo.log("Lista de empleados abierta");

        tvVacio = findViewById(R.id.tvVacio);
        tvContador = findViewById(R.id.tvContador);
        tvSinConexion = findViewById(R.id.tvSinConexion);
        progress = findViewById(R.id.progress);
        etBuscar = findViewById(R.id.etBuscar);

        RecyclerView rv = findViewById(R.id.rvEmpleados);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmpleadoAdapter(this);
        adapter.setUidActual(usuario.getUid());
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

        Notificaciones.crearCanal(this);
        pedirPermisoNotificaciones();
        Notificaciones.guardarTokenActual(usuario.getUid());
    }

    private void pedirPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.accion_cerrar_sesion) {
            cerrarSesion();
            return true;
        }
        if (id == R.id.accion_error_no_fatal) {
            Monitoreo.log("El usuario registró un error no fatal de prueba");
            Monitoreo.error(new IllegalStateException("Error no fatal de prueba desde la lista de empleados"));
            Snackbar.make(findViewById(R.id.raiz), "Error no fatal enviado a Crashlytics", Snackbar.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.accion_fallo) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Provocar fallo de prueba")
                    .setMessage("La app se cerrará para generar un reporte en Crashlytics. El reporte se envía al volver a abrirla.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Provocar fallo", (d, w) -> {
                        Monitoreo.log("El usuario provocó un fallo de prueba");
                        throw new RuntimeException("Fallo de prueba de Crashlytics");
                    })
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void cerrarSesion() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Deseas cerrar tu sesión?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Cerrar sesión", (d, w) -> {
                    if (refEmpleados != null && escuchaEmpleados != null) {
                        refEmpleados.removeEventListener(escuchaEmpleados);
                        escuchaEmpleados = null;
                    }
                    Monitoreo.log("Sesión cerrada");
                    Monitoreo.usuario("");
                    FirebaseAuth.getInstance().signOut();
                    irALogin();
                })
                .show();
    }

    private void irALogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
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
                Monitoreo.error(error.toException());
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
                Monitoreo.error(error.toException());
                if (FirebaseRepo.esPermisoDenegado(error)) {
                    FirebaseRepo.mostrarDenegado(this);
                } else {
                    mostrarError("No se pudo eliminar. " + FirebaseRepo.mensajeError(error));
                }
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
