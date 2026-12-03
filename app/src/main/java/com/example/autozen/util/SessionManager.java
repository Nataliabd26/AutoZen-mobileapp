package com.example.autozen.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Clase SessionManager
 * --------------------
 * Gestiona la sesión del usuario cliente mediante SharedPreferences.
 * Permite guardar y recuperar datos básicos del usuario autenticado
 * (ID, DNI, nombre, apellidos, email, contraseña y teléfono).
 *
 * Se usa en LoginActivity para guardar la sesión y en otras Activities
 * (ReservationActivity, PaymentActivity, etc.) para recuperar datos.
 */
public class SessionManager {

    private static final String PREFS_NAME = "UserPrefs";

    // Claves de los campos
    private static final String KEY_USER_ID = "usuarioID";
    private static final String KEY_DNI = "dni";
    private static final String KEY_NOMBRE = "nombre";
    private static final String KEY_APELLIDOS = "apellidos";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "clave";
    private static final String KEY_FILIAL_ID = "filialId";
    private static final String KEY_TELEFONO = "telefono";

    /**
     * Guarda la sesión del usuario cliente en SharedPreferences.
     */
    public static void saveUserSession(Context context, int id, String dni, String nombre,
                                       String apellidos, String email, String password) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_USER_ID, id);
        editor.putString(KEY_DNI, dni);
        editor.putString(KEY_NOMBRE, nombre);
        editor.putString(KEY_APELLIDOS, apellidos);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PASSWORD, password);
        editor.putInt(KEY_FILIAL_ID, -1); // Clientes no tienen filial
        editor.apply();
    }

    // Getters
    public static int getUserId(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_USER_ID, -1);
    }

    public static String getUserEmail(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_EMAIL, "");
    }

    public static String getUserNombre(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_NOMBRE, "");
    }

    public static String getUserApellidos(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_APELLIDOS, "");
    }

    public static String getUserDni(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_DNI, "");
    }

    public static String getUserPassword(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_PASSWORD, "");
    }


    /**
     * Verifica si hay sesión activa.
     * @return true si existe un usuario con ID válido, false en caso contrario.
     */
    public static boolean isLoggedIn(Context context) {
        return getUserId(context) != -1;
    }

    /**
     * Cierra sesión borrando todos los datos guardados.
     */
    public static void clearSession(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
