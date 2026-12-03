package com.example.autozen.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.controllers.WebService;
import com.example.myloginscreen.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Actividad que permite registrar un nuevo usuario en AutoZen.
 * Incluye validaciones locales de formato y comunicación con el backend.
 * Los mensajes de error se muestran de forma amigable para el cliente.
 */
public class SignUpActivity extends AppCompatActivity {

    private EditText editTextNombre, editTextApellidos, editTextEmail, editTextTelefono;
    private EditText editTextDni, editTextUsuario, editTextClave;
    private Button buttonRegistrar, buttonVolver;
    private TextView errorLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Inicializar campos
        editTextNombre = findViewById(R.id.txtnombre);
        editTextApellidos = findViewById(R.id.txtapellidos);
        editTextEmail = findViewById(R.id.txtemail);
        editTextTelefono = findViewById(R.id.editTextPhone);
        editTextDni = findViewById(R.id.txtdni);
        editTextUsuario = findViewById(R.id.txtusuario);
        editTextClave = findViewById(R.id.txtclave);

        buttonRegistrar = findViewById(R.id.btnregistrar);
        buttonVolver = findViewById(R.id.btnVolverLogin);
        errorLabel = findViewById(R.id.lblregistrar);

        buttonRegistrar.setOnClickListener(v -> registrarUsuario());
        buttonVolver.setOnClickListener(v -> irLogin());
    }

    private void irLogin() {
        Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void registrarUsuario() {
        String nombre = editTextNombre.getText().toString().trim();
        String apellidos = editTextApellidos.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String telefono = editTextTelefono.getText().toString().trim();
        String dni = editTextDni.getText().toString().trim().toUpperCase();
        String usuario = editTextUsuario.getText().toString().trim();
        String clave = editTextClave.getText().toString().trim();

        // Validaciones locales
        if (nombre.isEmpty() || apellidos.isEmpty() || email.isEmpty()
                || telefono.isEmpty() || usuario.isEmpty() || clave.isEmpty() || dni.isEmpty()) {
            mostrarError("Por favor, complete todos los campos.");
            return;
        }

        if (clave.length() < 4) {
            mostrarError("La contraseña debe tener al menos 4 caracteres.");
            return;
        }

        if (!telefono.matches("^\\d{9}$")) {
            mostrarError("El número de teléfono debe tener exactamente 9 dígitos.");
            return;
        }

        if (!dniValido(dni)) {
            mostrarError("Introduzca un DNI correcto (8 dígitos + 1 letra).");
            return;
        }

        errorLabel.setVisibility(TextView.GONE);

        String url = WebService.RAIZ + WebService.SIGNUP;

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", "Respuesta desconocida");

                        if (success) {
                            Toast.makeText(this, "Registro exitoso", Toast.LENGTH_LONG).show();
                            irLogin();
                        } else {
                            String mensajeUsuario;
                            String msgLower = message.toLowerCase();

                            if (msgLower.contains("correo")) {
                                mensajeUsuario = "Correo ya existente";
                            } else if (msgLower.contains("usuario")) {
                                mensajeUsuario = "Usuario ya existente";
                            } else if (msgLower.contains("teléfono") || msgLower.contains("telefono")) {
                                mensajeUsuario = "Teléfono ya existente";
                            } else if (msgLower.contains("dni")) {
                                mensajeUsuario = "DNI con formato incorrecto o existente";
                            } else if (msgLower.contains("campos") || msgLower.contains("obligatorios")) {
                                mensajeUsuario = "Campo inválido";
                            } else {
                                mensajeUsuario = "Error: " + message;
                            }

                            mostrarError(mensajeUsuario);
                        }
                    } catch (JSONException e) {
                        mostrarError("Respuesta inesperada del servidor.");
                        e.printStackTrace();
                    }
                },
                error -> mostrarError("ERROR de conexión: " + error.getMessage())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nombre", nombre);
                params.put("apellidos", apellidos);
                params.put("email", email);
                params.put("telefono", telefono);
                params.put("dni", dni);
                params.put("usuario", usuario);
                params.put("password", clave);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    /**
     * Valida solo el formato: 8 dígitos + 1 letra (A-Z)
     */
    private boolean dniValido(String dni) {
        if (dni == null) return false;
        dni = dni.trim().toUpperCase();
        return dni.matches("^\\d{8}[A-Z]$");
    }

    private void mostrarError(String mensaje) {
        errorLabel.setText(mensaje);
        errorLabel.setVisibility(TextView.VISIBLE);
    }
}
