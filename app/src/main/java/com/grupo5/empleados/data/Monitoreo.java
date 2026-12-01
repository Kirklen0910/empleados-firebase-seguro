package com.grupo5.empleados.data;

import com.google.firebase.crashlytics.FirebaseCrashlytics;

public final class Monitoreo {

    private Monitoreo() { }

    public static void usuario(String uid) {
        FirebaseCrashlytics.getInstance().setUserId(uid == null ? "" : uid);
    }

    public static void log(String mensaje) {
        FirebaseCrashlytics.getInstance().log(mensaje);
    }

    public static void error(Throwable error) {
        if (error != null) FirebaseCrashlytics.getInstance().recordException(error);
    }
}
