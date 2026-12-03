package com.example.autozen.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.User;
import com.example.autozen.model.Worker; // 👈 Modelo de trabajador
import com.example.autozen.util.SessionManager; // ✅ Usamos SessionManager
import com.example.myloginscreen.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Pantalla de inicio de sesión del usuario o trabajador.
 * Valida las credenciales contra el backend y guarda la sesión en SessionManager (clientes)
 * o en SharedPreferences (trabajadores).
 * Redirige según el tipo: clientes al MainActivity y trabajadores al WorkerMainActivity.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText txtusuario, txtclave;
    private Button btnIngresar;
    private TextView txtRegistrar;
    private TextView txtRecuperar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        txtusuario = findViewById(R.id.txtusuario);
        txtclave = findViewById(R.id.txtclave);
        btnIngresar = findViewById(R.id.btIngresar);
        txtRegistrar = findViewById(R.id.txtRegistrar);
        txtRecuperar = findViewById(R.id.txtRecuperar);

        // Se auto-rellenan el email y contraseña si ya estaban guardados
        setCredentialsIfExist();

        // Iniciar login al pulsar el botón
        btnIngresar.setOnClickListener(v -> login());

        // Enlaces a registro y recuperación
        txtRegistrar.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        txtRecuperar.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RecoverActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Realiza la solicitud de login al servidor con las credenciales introducidas.
     * Si son correctas, guarda el usuario/trabajador en SessionManager o SharedPreferences
     * y redirige a la pantalla correspondiente.
     * 1) Intenta login de CLIENTE.
     * 2) Si no hay resultados, intenta login de TRABAJADOR.
     */
    private void login() {
        String email = txtusuario.getText().toString();
        String password = txtclave.getText().toString();

        // Validación de campos
        if (!email.isEmpty() && !password.isEmpty()) {
            RequestQueue queue = Volley.newRequestQueue(this);

            // 1) Intento de login como CLIENTE
            String urlUser = WebService.RAIZ + WebService.LOGIN + "?email=" + email + "&password=" + password;
            Log.d("LoginActivity", "URL cliente: " + urlUser);

            JsonArrayRequest reqUser = new JsonArrayRequest(urlUser,
                    response -> {
                        Log.d("LoginActivity", "Resp cliente: " + response.toString());
                        try {
                            if (response.length() == 0) {
                                // 2) Si no es cliente, intentamos como TRABAJADOR
                                loginAsWorker(queue, email, password);
                            } else {
                                JSONObject userJson = response.getJSONObject(0);

                                // Login de cliente
                                int id = userJson.getInt("id"); // Clave que devuelve login.php
                                String nombre = userJson.getString("nombre");
                                String apellidos = userJson.getString("apellidos");
                                String emailRes = userJson.getString("email");
                                String dni = userJson.getString("dni");

                                // Creamos el objeto usuario con ID correctamente incluido
                                User user = new User(id, dni, nombre, apellidos, emailRes, password);

                                // Guardamos el usuario en SessionManager (clientes)
                                SessionManager.saveUserSession(
                                        this,
                                        user.getId(),
                                        user.getDni(),
                                        user.getNombre(),
                                        user.getApellidos(),
                                        user.getEmail(),
                                        user.getClave()
                                );

                                Log.d("LoginActivity", "UsuarioID guardado: " + user.getId());
                                Toast.makeText(getApplicationContext(), "Bienvenida " + nombre, Toast.LENGTH_LONG).show();

                                // Redirigir al MainActivity (clientes)
                                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            }
                        } catch (JSONException e) {
                            Log.e("LoginActivity", "JSON Exception (cliente)", e);
                            Toast.makeText(LoginActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_LONG).show();
                        }
                    },
                    error -> {
                        Log.e("LoginActivity", "Volley Error (cliente)", error);
                        Toast.makeText(LoginActivity.this, "Error de conexión con el servidor", Toast.LENGTH_LONG).show();
                    });

            queue.add(reqUser);

        } else {
            Toast.makeText(this, "Por favor, complete los campos", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Segundo intento: login como TRABAJADOR.
     * Si el backend devuelve datos, se parsea Worker y se redirige a WorkerMainActivity.
     */
    private void loginAsWorker(RequestQueue queue, String email, String password) {
        String urlWorker = WebService.RAIZ + WebService.WORKER_LOGIN + "?email=" + email + "&password=" + password;
        Log.d("LoginActivity", "URL trabajador: " + urlWorker);

        JsonArrayRequest reqWorker = new JsonArrayRequest(urlWorker,
                response -> {
                    Log.d("LoginActivity", "Resp trabajador: " + response.toString());
                    try {
                        if (response.length() == 0) {
                            Toast.makeText(getApplicationContext(), "Usuario o contraseña incorrectos", Toast.LENGTH_LONG).show();
                            return;
                        }

                        JSONObject json = response.getJSONObject(0);

                        // Login de trabajador
                        int id = json.getInt("id");
                        String nombre = json.getString("nombre");
                        String apellidos = json.getString("apellidos");
                        String emailRes = json.getString("email");
                        String dni = json.getString("dni");
                        String rol = json.getString("rol");
                        int idFilial = json.isNull("id_filial") ? -1 : json.getInt("id_filial");

                        Worker worker = new Worker(id, emailRes, password, nombre, apellidos, dni, rol, idFilial);

                        // Mantengo la lógica de trabajadores como estaba (WorkerPrefs)
                        saveWorkerOnPreferences(worker);

                        Toast.makeText(getApplicationContext(), "Bienvenido " + nombre + " (" + rol + ")", Toast.LENGTH_LONG).show();

                        // Redirigir al panel común de trabajadores
                        Intent intent = new Intent(LoginActivity.this, WorkerMainActivity.class);
                        startActivity(intent);
                        finish();

                    } catch (JSONException e) {
                        Log.e("LoginActivity", "JSON Exception (trabajador)", e);
                        Toast.makeText(LoginActivity.this, "Error en la respuesta del servidor", Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Log.e("LoginActivity", "Volley Error (trabajador)", error);
                    Toast.makeText(LoginActivity.this, "Error de conexión con el servidor", Toast.LENGTH_LONG).show();
                });

        queue.add(reqWorker);
    }

    /**
     * Carga las credenciales guardadas si existen (modo cliente)
     */
    private void setCredentialsIfExist() {
        String email = SessionManager.getUserEmail(this);   // ✅ Ahora desde SessionManager
        String password = SessionManager.getUserPassword(this);

        if (!email.isEmpty() && !password.isEmpty()) {
            txtusuario.setText(email);
            txtclave.setText(password);
        }
    }

    /**
     * Guarda los datos del trabajador en SharedPreferences bajo "WorkerPrefs"
     * (Se mantiene igual que antes, ya que los trabajadores funcionan correctamente).
     */
    private void saveWorkerOnPreferences(Worker worker) {
        getSharedPreferences("WorkerPrefs", Context.MODE_PRIVATE)
                .edit()
                .putInt("workerID", worker.getId())
                .putString("email", worker.getEmail())
                .putString("password", worker.getPassword())
                .putString("nombre", worker.getNombre())
                .putString("apellidos", worker.getApellidos())
                .putString("dni", worker.getDni())
                .putString("rol", worker.getRol())
                .putInt("id_filial", worker.getIdFilial())
                .apply();
    }
}
