package com.example.autozen.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.activities.LoginActivity;
import com.example.autozen.adapters.MessageClientAdapter;
import com.example.autozen.model.Message;
import com.example.autozen.model.Reply;
import com.example.autozen.repository.MessageClientRepository;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

/**
 * Bandeja de entrada del cliente.
 * Muestra los mensajes enviados por el asesor y permite responder.
 */
public class BandejaClienteActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView txtTitulo;
    private EditText searchInboxText;
    private ImageButton btnRefresh;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;

    private MessageClientAdapter adapter;
    private List<Message> allMessages = new ArrayList<>();

    private MessageClientRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bandeja_cliente);

        // Inicializar vistas
        drawerLayout = findViewById(R.id.drawer_layout_cliente);
        navigationView = findViewById(R.id.nav_view_cliente);
        toolbar = findViewById(R.id.toolbar_cliente);
        txtTitulo = findViewById(R.id.txtBienvenidaCliente);
        searchInboxText = findViewById(R.id.searchInboxTextCliente);
        btnRefresh = findViewById(R.id.btnRefreshCliente);
        progressBar = findViewById(R.id.progressBarCliente);
        recyclerView = findViewById(R.id.recyclerCliente);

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

        // Listener del menú lateral (usa nav_options.xml)
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_main) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (id == R.id.nav_user) {
                startActivity(new Intent(this, UserProfileActivity.class));
            } else if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, UserReservationsActivity.class));
            } else if (id == R.id.nav_customer_service) {
                startActivity(new Intent(this, AtencionClienteActivity.class));
            } else if (id == R.id.nav_logout) {
                SharedPreferences prefs = getSharedPreferences("ClientPrefs", Context.MODE_PRIVATE);
                prefs.edit().clear().apply();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

    repository = new MessageClientRepository(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageClientAdapter(allMessages, this::onMessageSelected);
        recyclerView.setAdapter(adapter);

        loadMessages();

        btnRefresh.setOnClickListener(v -> loadMessages());

        searchInboxText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void loadMessages() {
        progressBar.setVisibility(View.VISIBLE);

        // Usamos UserPrefs a través de SessionManager
        String clienteEmail = com.example.autozen.util.SessionManager.getUserEmail(this);
        if (clienteEmail == null || clienteEmail.trim().isEmpty()) {
            // Log y salida temprana para evitar peticiones vacías
            android.util.Log.e("BandejaClienteActivity", "Email del cliente vacío. Revisa el guardado de sesión en LoginActivity.");
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "No se encontró email en la sesión del cliente", Toast.LENGTH_SHORT).show();
            return;
        }

        repository.getMessagesForClient(clienteEmail, messages -> {
            allMessages.clear();
            allMessages.addAll(messages);
            adapter.updateList(allMessages);
            progressBar.setVisibility(View.GONE);

            TextView txtNoResults = findViewById(R.id.txtNoResultsCliente);
            txtNoResults.setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void onMessageSelected(int messageId) {
        for (Message msg : allMessages) {
            if (msg.getId() == messageId) {
                showReplyDialog(msg);
                break;
            }
        }
    }

    private void showReplyDialog(Message mensaje) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_reply_message, null);

        TextView txtDestinatario = dialogView.findViewById(R.id.txtDestinatario);
        EditText etContenidoRespuesta = dialogView.findViewById(R.id.etContenidoRespuesta);
        Button btnEnviarRespuesta = dialogView.findViewById(R.id.btnEnviarRespuesta);

        txtDestinatario.setText("Responder a: " + mensaje.getEmail() +
                "\n\nAsunto: " + mensaje.getAsunto() +
                "\n\nContenido:\n" + mensaje.getContenido());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnEnviarRespuesta.setOnClickListener(v -> {
            String contenido = etContenidoRespuesta.getText().toString().trim();

            if (contenido.isEmpty()) {
                Toast.makeText(this, "Escribe una respuesta antes de enviar", Toast.LENGTH_SHORT).show();
                return;
            }

            // Email e ID del cliente (remitente de la respuesta)
            String emailCliente = com.example.autozen.util.SessionManager.getUserEmail(this);
            int idCliente = com.example.autozen.util.SessionManager.getUserId(this);

            if (emailCliente == null || emailCliente.trim().isEmpty()) {
                Toast.makeText(this, "No hay email del cliente en sesión", Toast.LENGTH_SHORT).show();
                return;
            }

            // Enviar respuesta como mensaje del cliente al asesor (sendClientMessage.php)
            repository.sendMessage(
                    new com.example.autozen.model.MessageToSend(
                            idCliente,
                            emailCliente,
                            "Re: " + mensaje.getAsunto(),
                            contenido
                    ),
                    success -> {
                        if (success) {
                            Toast.makeText(this, "Respuesta enviada correctamente", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                            Intent intent = new Intent(BandejaClienteActivity.this, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish(); // cierra BandejaClienteActivity
                        } else {
                            Toast.makeText(this, "Error al enviar la respuesta", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
        dialog.show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
