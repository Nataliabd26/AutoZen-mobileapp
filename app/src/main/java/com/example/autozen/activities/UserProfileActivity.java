package com.example.autozen.activities;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.User;
import com.example.autozen.util.SessionManager; // ✅ Usamos SessionManager
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import java.util.HashMap;
import java.util.Map;

public class UserProfileActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private NavigationView navigationView;
    private EditText editTextDNI;
    private EditText editTextName;
    private EditText editTextSurnames;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private Spinner spinnerFilial;
    //private LinearLayout layoutAdmin;
    private Button backButton;
    private Button saveButton;
    private TextView error;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        // Inicializa las vistas
        editTextDNI = findViewById(R.id.editTextdni);
        editTextName = findViewById(R.id.editTextnombre);
        editTextSurnames = findViewById(R.id.editTextapellidos);
        editTextEmail = findViewById(R.id.editTextemail);
        editTextPassword = findViewById(R.id.editTextcontraseña);
        backButton = findViewById(R.id.btvolver);
        saveButton = findViewById(R.id.btmodificar);
        //layoutAdmin = findViewById(R.id.layoutAdmin);
        error = findViewById(R.id.errorModify);

        // Configurar el DrawerLayout y NavigationView
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Establecer el título fijo "AutoZen" en color blanco en la Toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("AutoZen");
            toolbar.setTitleTextColor(Color.WHITE);
        }

        toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Forzar que el icono del menú sea blanco
        toggle.getDrawerArrowDrawable().setColor(Color.WHITE);

        // Configurar el NavigationView y su listener para manejar la navegación entre pantallas
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                Intent intent = null;

                if (id == R.id.nav_main) {
                    intent = new Intent(UserProfileActivity.this, MainActivity.class);
                } else if (id == R.id.nav_user) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                    return true;
                } else if (id == R.id.nav_favorites) {
                    intent = new Intent(UserProfileActivity.this, FavoritesActivity.class);
                } else if (id == R.id.nav_reservations) {
                    intent = new Intent(UserProfileActivity.this, UserReservationsActivity.class);
                } else if (id == R.id.nav_customer_service) {
                    startActivity(new Intent(UserProfileActivity.this, AtencionClienteActivity.class));
                } else if (id == R.id.nav_logout) {
                    SessionManager.clearSession(UserProfileActivity.this); // Logout unificado
                    intent = new Intent(UserProfileActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                    drawerLayout.closeDrawer(GravityCompat.START);
                    return true;
                }

                if (intent != null) {
                    startActivity(intent);
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });

        // Establecer el nombre del usuario en el header del NavigationView
        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        setCredentialsIfExist(navUsername);

        // Dependiendo del rol del usuario, mostrar u ocultar el layout admin
        // (En clientes siempre oculto, pero mantenemos la lógica por compatibilidad)
        //layoutAdmin.setVisibility(View.GONE);

        // Rellenar los campos con los datos del usuario desde SessionManager
        editTextDNI.setText(SessionManager.getUserDni(this));
        editTextName.setText(SessionManager.getUserNombre(this));
        editTextSurnames.setText(SessionManager.getUserApellidos(this));
        editTextEmail.setText(SessionManager.getUserEmail(this));

        // Mostrar la contraseña como puntos, según su longitud
        String userPassword = SessionManager.getUserPassword(this);
        String maskedPassword = new String(new char[userPassword.length()]).replace("\0", "•");
        editTextPassword.setText(maskedPassword);

        // Configurar el botón de retroceso para volver a MainActivity
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UserProfileActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        // Configurar el botón de guardar cambios para modificar los datos
        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modify();
            }
        });
    }

    /**
     * Método para modificar los datos del usuario.
     * Valida que todos los campos estén completos y envía los datos al servidor.
     */
    private void modify() {
        String dni = editTextDNI.getText().toString();
        String name = editTextName.getText().toString();
        String surnames = editTextSurnames.getText().toString();
        String email = editTextEmail.getText().toString();
        String password = editTextPassword.getText().toString();

        // Validaciones de campos vacíos
        if (dni.isEmpty() || name.isEmpty() || surnames.isEmpty() || email.isEmpty() || password.isEmpty()) {
            error.setText("Todos los campos son obligatorios.");
            error.setVisibility(View.VISIBLE);
            return;
        }

        // Crear el objeto usuario con los nuevos datos
        User user = new User(SessionManager.getUserId(this), dni, name, surnames, email, password);

        // Enviar los datos al servidor mediante POST
        String url = WebService.RAIZ + WebService.UPDATE_USER;
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    if (response.equals("success")) {
                        // Guardar los nuevos datos en SessionManager
                        SessionManager.saveUserSession(
                                UserProfileActivity.this,
                                user.getId(),
                                user.getDni(),
                                user.getNombre(),
                                user.getApellidos(),
                                user.getEmail(),
                                user.getClave()
                        );

                        Toast.makeText(UserProfileActivity.this, "Datos actualizados correctamente", Toast.LENGTH_LONG).show();
                        error.setVisibility(View.GONE);
                    } else {
                        error.setText("Error al actualizar los datos.");
                        error.setVisibility(View.VISIBLE);
                    }
                },
                volleyError -> Toast.makeText(UserProfileActivity.this, "Error de conexión. Inténtalo nuevamente.", Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("dni", dni);
                params.put("name", name);
                params.put("surnames", surnames);
                params.put("email", email);
                params.put("password", password);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(stringRequest);
    }

    /**
     * Método para establecer el nombre completo del usuario en el header del NavigationView.
     * Si no existen credenciales guardadas, se muestra "Usuario".
     */
    private void setCredentialsIfExist(TextView navUsername) {
        String nombre = SessionManager.getUserNombre(this);   // SessionManager
        String apellidos = SessionManager.getUserApellidos(this);

        if (!nombre.isEmpty() && !apellidos.isEmpty()) {
            navUsername.setText(nombre + " " + apellidos);
        } else {
            navUsername.setText("Usuario");
        }
    }
}
