package com.grupo5.empleados;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.grupo5.empleados.data.Monitoreo;
import com.grupo5.empleados.data.Notificaciones;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class EmpleadosMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario != null) Notificaciones.guardarToken(usuario.getUid(), token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage mensaje) {
        String titulo = "Empleados";
        String cuerpo = "Tienes un aviso nuevo";
        if (mensaje.getNotification() != null) {
            if (mensaje.getNotification().getTitle() != null) titulo = mensaje.getNotification().getTitle();
            if (mensaje.getNotification().getBody() != null) cuerpo = mensaje.getNotification().getBody();
        } else if (!mensaje.getData().isEmpty()) {
            if (mensaje.getData().get("titulo") != null) titulo = mensaje.getData().get("titulo");
            if (mensaje.getData().get("mensaje") != null) cuerpo = mensaje.getData().get("mensaje");
        }
        Monitoreo.log("Notificación recibida: " + titulo);
        mostrar(titulo, cuerpo);
    }

    private void mostrar(String titulo, String cuerpo) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Notificaciones.crearCanal(this);

        Intent abrir = new Intent(this, LoginActivity.class);
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendiente = PendingIntent.getActivity(this, 0, abrir,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder aviso = new NotificationCompat.Builder(this, Notificaciones.CANAL)
                .setSmallIcon(R.drawable.ic_notificacion)
                .setColor(getColor(R.color.azul))
                .setContentTitle(titulo)
                .setContentText(cuerpo)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(cuerpo))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendiente);

        NotificationManagerCompat.from(this).notify((int) System.currentTimeMillis(), aviso.build());
    }
}
