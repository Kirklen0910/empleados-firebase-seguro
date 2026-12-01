package com.grupo5.empleados;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.grupo5.empleados.data.AuthErrores;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilCorreo, tilClave;
    private TextInputEditText etCorreo, etClave;
    private MaterialButton btnEntrar, btnIrRegistro;
    private ProgressBar progress;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            abrirLista();
            return;
        }
        setContentView(R.layout.activity_login);

        tilCorreo = findViewById(R.id.tilCorreo);
        tilClave = findViewById(R.id.tilClave);
        etCorreo = findViewById(R.id.etCorreo);
        etClave = findViewById(R.id.etClave);
        btnEntrar = findViewById(R.id.btnEntrar);
        btnIrRegistro = findViewById(R.id.btnIrRegistro);
        progress = findViewById(R.id.progress);

        btnEntrar.setOnClickListener(v -> entrar());
        btnIrRegistro.setOnClickListener(v -> startActivity(new Intent(this, RegistroActivity.class)));
    }

    private void entrar() {
        String correo = texto(etCorreo);
        String clave = texto(etClave);
        boolean ok = true;

        if (correo.isEmpty()) {
            tilCorreo.setError("Escribe tu correo"); ok = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            tilCorreo.setError("Correo no válido"); ok = false;
        } else tilCorreo.setError(null);

        if (clave.isEmpty()) {
            tilClave.setError("Escribe tu contraseña"); ok = false;
        } else tilClave.setError(null);

        if (!ok) return;

        ocupado(true);
        auth.signInWithEmailAndPassword(correo, clave).addOnCompleteListener(this, tarea -> {
            ocupado(false);
            if (tarea.isSuccessful()) {
                Toast.makeText(this, "Bienvenido", Toast.LENGTH_SHORT).show();
                abrirLista();
            } else {
                Toast.makeText(this, AuthErrores.mensaje(tarea.getException()), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void abrirLista() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void ocupado(boolean si) {
        progress.setVisibility(si ? View.VISIBLE : View.GONE);
        btnEntrar.setEnabled(!si);
        btnIrRegistro.setEnabled(!si);
    }

    private static String texto(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }
}
