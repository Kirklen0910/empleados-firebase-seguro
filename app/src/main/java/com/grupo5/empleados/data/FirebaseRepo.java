package com.grupo5.empleados.data;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public final class FirebaseRepo {

    public static final String NODO_EMPLEADOS = "empleados";

    private static volatile boolean conectado = true;

    private FirebaseRepo() { }

    public static DatabaseReference empleados() {
        return FirebaseDatabase.getInstance().getReference(NODO_EMPLEADOS);
    }

    public static boolean estaConectado() {
        return conectado;
    }

    public static void escucharConexion(@NonNull EscuchaConexion escucha) {
        FirebaseDatabase.getInstance().getReference(".info/connected")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Boolean valor = snapshot.getValue(Boolean.class);
                        conectado = valor != null && valor;
                        escucha.onCambio(conectado);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) { }
                });
    }

    public static String mensajeError(DatabaseError error) {
        if (error == null) return "Error desconocido";
        switch (error.getCode()) {
            case DatabaseError.PERMISSION_DENIED:
                return "Permiso denegado: solo el usuario que creó este registro puede modificarlo o eliminarlo";
            case DatabaseError.DISCONNECTED:
            case DatabaseError.NETWORK_ERROR:
                return "Sin conexión con Firebase. Revisa tu Internet";
            case DatabaseError.UNAVAILABLE:
                return "Firebase no está disponible en este momento";
            default:
                return "Error de Firebase: " + error.getMessage();
        }
    }

    public static boolean esPermisoDenegado(DatabaseError error) {
        return error != null && error.getCode() == DatabaseError.PERMISSION_DENIED;
    }

    public static void mostrarDenegado(android.content.Context context) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                .setIcon(com.grupo5.empleados.R.drawable.ic_candado)
                .setTitle("Acceso denegado")
                .setMessage("Firebase rechazó el cambio porque este registro pertenece a otro usuario. "
                        + "Solo el usuario que lo creó puede modificarlo o eliminarlo.")
                .setPositiveButton("Entendido", null)
                .show();
    }

    public interface EscuchaConexion {
        void onCambio(boolean conectado);
    }
}
