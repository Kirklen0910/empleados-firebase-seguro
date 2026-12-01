# Empleados seguro · Firebase

Tarea 3.2 de Programación Móvil I (UTH). Parte de la app de empleados de la Tarea 3.1 (CRUD en Firebase Realtime Database) y la convierte en una app segura con inicio de sesión, reglas de seguridad, notificaciones y monitoreo de fallos.

**Autor:** Carlos Roberto Cárdenas Martínez (202430010599)

## Qué agrega la Tarea 3.2

| Requerimiento | Implementación |
|---|---|
| Authentication | Correo y contraseña. Pantallas `LoginActivity` (inicio) y `RegistroActivity` (registro); cierre de sesión en el menú de la lista. Sin sesión no se puede entrar al CRUD. |
| Dueño del registro | Cada empleado guarda el `uid` del usuario que lo creó. La lista indica «Registrado por ti» o «Registrado por otro usuario». |
| Reglas | [`database.rules.json`](database.rules.json): nada abierto en la raíz, lectura solo con `auth != null`, modificar o eliminar solo el dueño (`auth.uid` = `uid` guardado) y validación de nombre, correo, salario y demás campos. |
| Cloud Messaging | El token del dispositivo se guarda en `usuarios/{uid}`. `EmpleadosMessagingService` extiende `FirebaseMessagingService` y muestra la notificación; en Android 13+ se pide `POST_NOTIFICATIONS`. |
| Crashlytics | Plugin y dependencia agregados. Se registra el `uid` (nunca el correo ni la contraseña), logs de las acciones y errores no fatales con `recordException()`. El menú tiene «Registrar error no fatal» y «Provocar fallo de prueba». |

## Reglas de seguridad

```json
"empleados": {
  ".read": "auth != null",
  "$empleadoId": {
    ".write": "auth != null && ((!data.exists() && newData.child('uid').val() === auth.uid) || (data.exists() && data.child('uid').val() === auth.uid && (!newData.exists() || newData.child('uid').val() === auth.uid)))",
    "nombre":  { ".validate": "newData.isString() && newData.val().length > 0 && newData.val().length <= 60" },
    "correo":  { ".validate": "newData.isString() && newData.val().matches(/^[^@ ]+@[^@ ]+[.][^@ ]+$/)" },
    "salario": { ".validate": "newData.isNumber() && newData.val() > 0" }
  }
}
```

La carpeta [`pruebas-reglas`](pruebas-reglas) prueba las reglas con el emulador de Firebase: 25 casos (permitidos y denegados), todos correctos.

```bash
cd pruebas-reglas
npm install
npm test
```

## Cómo ejecutarlo

1. En la consola de Firebase: **Authentication → Método de acceso → Correo electrónico/contraseña → Habilitar**.
2. En **Realtime Database → Reglas**, pegar el contenido de `database.rules.json` y publicar.
3. Descargar `google-services.json` de la app Android con paquete `com.grupo5.empleados` y copiarlo en `app/` (no se sube al repositorio).
4. Abrir el proyecto en Android Studio y ejecutar.

## Tecnologías

- Android (Java 11), minSdk 26, Material Design 3
- Firebase BoM 35.2.0: `firebase-database`, `firebase-auth`, `firebase-messaging`, `firebase-crashlytics`
- Plugins `com.google.gms.google-services` 4.6.0 y `com.google.firebase.crashlytics` 3.0.8
