package com.grupo5.empleados.data;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashMap;
import java.util.Map;

public final class Notificaciones {

    public static final String CANAL = "avisos_empleados";

    private Notificaciones() { }

    public static void crearCanal(Context context) {
        NotificationChannel canal = new NotificationChannel(CANAL, "Avisos de empleados",
                NotificationManager.IMPORTANCE_HIGH);
        canal.setDescription("Notificaciones enviadas desde Firebase Cloud Messaging");
        context.getSystemService(NotificationManager.class).createNotificationChannel(canal);
    }

    public static void guardarTokenActual(String uid) {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> guardarToken(uid, token))
                .addOnFailureListener(Monitoreo::error);
    }

    public static void guardarToken(String uid, String token) {
        if (uid == null || token == null) return;
        Map<String, Object> datos = new HashMap<>();
        datos.put("tokenFcm", token);
        datos.put("actualizado", ServerValue.TIMESTAMP);
        FirebaseDatabase.getInstance().getReference("usuarios").child(uid)
                .updateChildren(datos, (error, ref) -> {
                    if (error != null) Monitoreo.error(error.toException());
                    else Monitoreo.log("Token FCM guardado en usuarios/" + uid);
                });
    }
}
