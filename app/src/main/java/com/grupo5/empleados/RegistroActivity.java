package com.grupo5.empleados;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.grupo5.empleados.data.AuthErrores;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class RegistroActivity extends AppCompatActivity {

    private TextInputLayout tilCorreo, tilClave, tilConfirmar;
    private TextInputEditText etCorreo, etClave, etConfirmar;
    private MaterialButton btnRegistrar;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Crear cuenta");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tilCorreo = findViewById(R.id.tilCorreo);
        tilClave = findViewById(R.id.tilClave);
        tilConfirmar = findViewById(R.id.tilConfirmar);
        etCorreo = findViewById(R.id.etCorreo);
        etClave = findViewById(R.id.etClave);
        etConfirmar = findViewById(R.id.etConfirmar);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        progress = findViewById(R.id.progress);

        btnRegistrar.setOnClickListener(v -> registrar());
    }

    private void registrar() {
        String correo = texto(etCorreo);
        String clave = texto(etClave);
        String confirmar = texto(etConfirmar);
        boolean ok = true;

        if (correo.isEmpty()) {
            tilCorreo.setError("Escribe tu correo"); ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError("Correo no válido"); ok = false;
        } else tilCorreo.setError(null);

        if (clave.length() < 6) {
            tilClave.setError("Mínimo 6 caracteres"); ok = false;
        } else tilClave.setError(null);

        if (!confirmar.equals(clave)) {
            tilConfirmar.setError("Las contraseñas no coinciden"); ok = false;
        } else tilConfirmar.setError(null);

        if (!ok) return;

        ocupado(true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(correo, clave)
                .addOnCompleteListener(this, tarea -> {
                    ocupado(false);
                    if (tarea.isSuccessful()) {
                        Toast.makeText(this, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show();
                        Intent i = new Intent(this, MainActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finish();
                    } else {
                        Toast.makeText(this, AuthErrores.mensaje(tarea.getException()), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void ocupado(boolean si) {
        progress.setVisibility(si ? View.VISIBLE : View.GONE);
        btnRegistrar.setEnabled(!si);
    }

    private static String texto(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
