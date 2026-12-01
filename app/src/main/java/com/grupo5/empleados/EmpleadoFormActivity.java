package com.grupo5.empleados;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.grupo5.empleados.data.FirebaseRepo;
import com.grupo5.empleados.data.Monitoreo;
import com.grupo5.empleados.model.Empleado;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.Locale;

public class EmpleadoFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "empleado_id";

    private static final String[] DEPARTAMENTOS = {
            "Administracion", "Contabilidad", "Ventas", "Recursos Humanos",
            "Tecnologia", "Produccion", "Logistica", "Marketing"
    };

    private TextInputLayout tilNombre, tilApellido, tilPuesto, tilDepartamento,
            tilCorreo, tilTelefono, tilSalario, tilFecha;
    private TextInputEditText etNombre, etApellido, etPuesto, etCorreo, etTelefono, etSalario, etFecha;
    private AutoCompleteTextView acDepartamento;
    private MaterialButton btnGuardar, btnEliminar;
    private ProgressBar progress;

    private DatabaseReference refEmpleados;
    private String idEmpleado;
    private String uidDueno;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_empleado_form);

        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            finish();
            return;
        }
        refEmpleados = FirebaseRepo.empleados();
        idEmpleado = getIntent().getStringExtra(EXTRA_ID);
        uidDueno = usuario.getUid();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(idEmpleado == null ? "Nuevo empleado" : "Editar empleado");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        enlazarVistas();

        acDepartamento.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, DEPARTAMENTOS));

        etFecha.setOnClickListener(v -> elegirFecha());
        tilFecha.setEndIconOnClickListener(v -> elegirFecha());

        btnGuardar.setOnClickListener(v -> guardar());
        btnEliminar.setOnClickListener(v -> confirmarEliminar());

        if (idEmpleado == null) {
            btnEliminar.setVisibility(View.GONE);
            btnGuardar.setText("Guardar empleado");
        } else {
            btnGuardar.setText("Actualizar empleado");
            cargarEmpleado();
        }
    }

    private void enlazarVistas() {
        tilNombre = findViewById(R.id.tilNombre);
        tilApellido = findViewById(R.id.tilApellido);
        tilPuesto = findViewById(R.id.tilPuesto);
        tilDepartamento = findViewById(R.id.tilDepartamento);
        tilCorreo = findViewById(R.id.tilCorreo);
        tilTelefono = findViewById(R.id.tilTelefono);
        tilSalario = findViewById(R.id.tilSalario);
        tilFecha = findViewById(R.id.tilFecha);

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etPuesto = findViewById(R.id.etPuesto);
        acDepartamento = findViewById(R.id.acDepartamento);
        etCorreo = findViewById(R.id.etCorreo);
        etTelefono = findViewById(R.id.etTelefono);
        etSalario = findViewById(R.id.etSalario);
        etFecha = findViewById(R.id.etFecha);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnEliminar = findViewById(R.id.btnEliminar);
        progress = findViewById(R.id.progress);
    }

    private void cargarEmpleado() {
        ocupado(true);
        refEmpleados.child(idEmpleado).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ocupado(false);
                Empleado e = null;
                try {
                    e = snapshot.getValue(Empleado.class);
                } catch (Exception ignored) { }
                if (e == null) {
                    Toast.makeText(EmpleadoFormActivity.this,
                            "El empleado ya no existe (pudo ser eliminado)", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                uidDueno = e.getUid();
                etNombre.setText(e.getNombre());
                etApellido.setText(e.getApellido());
                etPuesto.setText(e.getPuesto());
                acDepartamento.setText(e.getDepartamento(), false);
                etCorreo.setText(e.getCorreo());
                etTelefono.setText(e.getTelefono());
                etSalario.setText(e.getSalario() == Math.rint(e.getSalario())
                        ? String.valueOf((long) e.getSalario())
                        : String.valueOf(e.getSalario()));
                etFecha.setText(e.getFechaIngreso());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                ocupado(false);
                Monitoreo.error(error.toException());
                Toast.makeText(EmpleadoFormActivity.this,
                        FirebaseRepo.mensajeError(error), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void elegirFecha() {
        Calendar c = Calendar.getInstance();
        String actual = texto(etFecha);
        if (actual.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String[] p = actual.split("-");
            c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]));
        }
        DatePickerDialog dlg = new DatePickerDialog(this, (view, y, m, d) -> {
            etFecha.setText(String.format(Locale.ROOT, "%04d-%02d-%02d", y, m + 1, d));
            tilFecha.setError(null);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dlg.getDatePicker().setMaxDate(System.currentTimeMillis());
        dlg.show();
    }

    private Empleado leerFormulario() {
        boolean ok = true;

        String nombre = texto(etNombre);
        String apellido = texto(etApellido);
        String puesto = texto(etPuesto);
        String departamento = acDepartamento.getText().toString().trim();
        String correo = texto(etCorreo);
        String telefono = texto(etTelefono);
        String salarioTxt = texto(etSalario);
        String fecha = texto(etFecha);

        ok &= requerido(tilNombre, nombre, "El nombre es obligatorio");
        ok &= requerido(tilApellido, apellido, "El apellido es obligatorio");
        ok &= requerido(tilPuesto, puesto, "El puesto es obligatorio");
        ok &= requerido(tilDepartamento, departamento, "Elige o escribe un departamento");

        if (correo.isEmpty()) {
            tilCorreo.setError("El correo es obligatorio"); ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError("Correo no válido (ej. nombre@empresa.com)"); ok = false;
        } else tilCorreo.setError(null);

        String soloDigitos = telefono.replaceAll("[^0-9]", "");
        if (telefono.isEmpty()) {
            tilTelefono.setError("El teléfono es obligatorio"); ok = false;
        } else if (soloDigitos.length() < 8) {
            tilTelefono.setError("Debe tener al menos 8 dígitos"); ok = false;
        } else tilTelefono.setError(null);

        double salario = 0;
        if (salarioTxt.isEmpty()) {
            tilSalario.setError("El salario es obligatorio"); ok = false;
        } else {
            try {
                salario = Double.parseDouble(salarioTxt);
                if (salario <= 0) { tilSalario.setError("Debe ser mayor que 0"); ok = false; }
                else tilSalario.setError(null);
            } catch (NumberFormatException ex) {
                tilSalario.setError("Número no válido"); ok = false;
            }
        }

        ok &= requerido(tilFecha, fecha, "Elige la fecha de ingreso");

        if (!ok) {
            Toast.makeText(this, "Revisa los campos marcados en rojo", Toast.LENGTH_SHORT).show();
            return null;
        }
        Empleado e = new Empleado(idEmpleado, nombre, apellido, puesto, departamento,
                correo, telefono, salario, fecha);
        e.setUid(uidDueno);
        return e;
    }

    private boolean requerido(TextInputLayout til, String valor, String error) {
        if (valor.isEmpty()) {
            til.setError(error);
            return false;
        }
        til.setError(null);
        return true;
    }

    private void guardar() {
        Empleado e = leerFormulario();
        if (e == null) return;

        avisarSiSinConexion();
        ocupado(true);

        if (idEmpleado == null) {
            DatabaseReference nuevo = refEmpleados.push();
            e.setId(nuevo.getKey());
            nuevo.setValue(e, (error, ref) -> terminar(error, "Empleado guardado correctamente"));
        } else {
            refEmpleados.child(idEmpleado).updateChildren(e.toMap(),
                    (error, ref) -> terminar(error, "Empleado actualizado correctamente"));
        }

        if (!FirebaseRepo.estaConectado()) finish();
    }

    private void confirmarEliminar() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar empleado")
                .setMessage("¿Seguro que deseas eliminar a " + texto(etNombre) + " " + texto(etApellido)
                        + "? Esta acción no se puede deshacer.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (d, w) -> {
                    avisarSiSinConexion();
                    ocupado(true);
                    refEmpleados.child(idEmpleado).removeValue(
                            (error, ref) -> terminar(error, "Empleado eliminado"));
                    if (!FirebaseRepo.estaConectado()) finish();
                })
                .show();
    }

    private void avisarSiSinConexion() {
        if (!FirebaseRepo.estaConectado()) {
            Toast.makeText(this,
                    "Sin conexión: el cambio se enviará a Firebase cuando vuelva el Internet",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void terminar(DatabaseError error, String exito) {
        if (isFinishing() || isDestroyed()) {
            Toast.makeText(getApplicationContext(),
                    error == null ? exito : FirebaseRepo.mensajeError(error), Toast.LENGTH_SHORT).show();
            return;
        }
        ocupado(false);
        if (error == null) {
            Monitoreo.log(exito);
            Toast.makeText(this, exito, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Monitoreo.error(error.toException());
            if (FirebaseRepo.esPermisoDenegado(error)) {
                FirebaseRepo.mostrarDenegado(this);
            } else {
                Toast.makeText(this, "No se pudo guardar. " + FirebaseRepo.mensajeError(error),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void ocupado(boolean si) {
        progress.setVisibility(si ? View.VISIBLE : View.GONE);
        btnGuardar.setEnabled(!si);
        btnEliminar.setEnabled(!si);
    }

    private static String texto(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
