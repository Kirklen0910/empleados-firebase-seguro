package com.grupo5.empleados.data;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public final class AuthErrores {

    private AuthErrores() { }

    public static String mensaje(Exception e) {
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "La contraseña es muy débil: usa al menos 6 caracteres";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Ya existe una cuenta con ese correo";
        }
        if (e instanceof FirebaseAuthInvalidUserException
                || e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Correo o contraseña incorrectos";
        }
        if (e instanceof FirebaseNetworkException) {
            return "Sin conexión. Revisa tu Internet";
        }
        if (e instanceof FirebaseTooManyRequestsException) {
            return "Demasiados intentos. Espera unos minutos";
        }
        return "No se pudo completar: " + (e == null ? "error desconocido" : e.getMessage());
    }
}
