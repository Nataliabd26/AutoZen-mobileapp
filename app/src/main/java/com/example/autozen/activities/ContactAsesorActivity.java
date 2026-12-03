package com.example.autozen.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.autozen.model.MessageToSend;
import com.example.autozen.repository.MessageClientRepository;
import com.example.autozen.util.SessionManager;
import com.example.autozen.util.Util;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

/**
 * Actividad que permite al cliente enviar un mensaje al asesor.
 * Incluye menú lateral, campos de asunto y contenido, y envía los datos al backend.
 */
public class ContactAsesorActivity extends AppCompatActivity {

    private EditText etAsunto, etMensaje;
    private Button btnEnviarMensaje;
    private MessageClientRepository repository;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_asesor);

        // Inicializar vistas
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view_contact);
        toolbar = findViewById(R.id.toolbar);
        etAsunto = findViewById(R.id.etAsunto);
        etMensaje = findViewById(R.id.etMensaje);
        btnEnviarMensaje = findViewById(R.id.btnEnviarMensaje);

        // Configurar la Toolbar como ActionBar
        setSupportActionBar(toolbar);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24);
        }

        // Listener para la flecha de retroceso
        toolbar.setNavigationOnClickListener(v -> {
            onBackPressed(); // vuelve a la actividad anterior (AtencionClienteActivity)
        });

        // Mostrar nombre del cliente en el encabezado del menú
        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        String nombreCliente = SessionManager.getUserNombre(this);   // SessionManager
        String apellidosCliente = SessionManager.getUserApellidos(this);
        navUsername.setText("Bienvenido, " + (nombreCliente + " " + apellidosCliente).trim());

        // Navegación lateral del cliente
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_user) {
                startActivity(new Intent(this, UserProfileActivity.class));
            } else if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, UserReservationsActivity.class));
            } else if (id == R.id.nav_customer_service) {
                startActivity(new Intent(ContactAsesorActivity.this, ContactAsesorActivity.class));
            } else if (id == R.id.nav_main) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } else if (id == R.id.nav_logout) {
                SessionManager.clearSession(this);
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Inicializar repositorio
        repository = new MessageClientRepository(this);

        // Acción al pulsar "Enviar"
        btnEnviarMensaje.setOnClickListener(v -> enviarMensaje());
    }

    /**
     * Valida los campos y envía el mensaje al asesor
     */
    private void enviarMensaje() {
        String asunto = etAsunto.getText().toString().trim();
        String mensaje = etMensaje.getText().toString().trim();

        if (asunto.isEmpty() || mensaje.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int idUsuario = SessionManager.getUserId(this);     // SessionManager
        String email = SessionManager.getUserEmail(this);   // SessionManager

        if (idUsuario == -1 || email.isEmpty()) {
            Toast.makeText(this, "No se pudo obtener la información del usuario", Toast.LENGTH_SHORT).show();
            return;
        }

        MessageToSend message = new MessageToSend(idUsuario, email, asunto, mensaje);
        repository.sendMessage(message, success -> {
            if (success) {
                Toast.makeText(this, "Mensaje enviado correctamente", Toast.LENGTH_LONG).show();
                etAsunto.setText("");
                etMensaje.setText("");

                // Redirigir al MainActivity
                Intent intent = new Intent(ContactAsesorActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish(); //cierra ContactAsesorActivity
            } else {
                Toast.makeText(this, "Error al enviar el mensaje", Toast.LENGTH_LONG).show();
            }
        });
    }
}
