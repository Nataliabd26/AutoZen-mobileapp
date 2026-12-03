package com.example.autozen.activities.asesor;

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

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.activities.LoginActivity;
import com.example.autozen.activities.WorkerMainActivity;
import com.example.autozen.activities.WorkerProfileActivity;
import com.example.autozen.adapters.MessageAdapter;
import com.example.autozen.model.Message;
import com.example.autozen.model.Reply;
import com.example.autozen.repository.MessageRepository;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

/**
 * Bandeja de entrada del asesor.
 * Muestra los mensajes enviados por clientes y permite gestionarlos (leer, eliminar, responder).
 */
public class InboxActivity extends AppCompatActivity {

    // UI principal
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView txtTitulo;
    private EditText searchInboxText;
    private ImageButton btnRefresh, btnMarkRead, btnDelete;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;

    // Adaptador y datos
    private MessageAdapter adapter;
    private List<Message> allMessages = new ArrayList<>();

    // Repositorio de mensajes
    private MessageRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox);

        // Inicializar vistas
        drawerLayout = findViewById(R.id.drawer_layout_inbox);
        navigationView = findViewById(R.id.nav_view_inbox);
        toolbar = findViewById(R.id.toolbar_inbox);
        txtTitulo = findViewById(R.id.txtTituloInbox);
        searchInboxText = findViewById(R.id.searchInboxText);
        btnRefresh = findViewById(R.id.btnRefreshInbox);
        btnMarkRead = findViewById(R.id.btnMarkRead);
        btnDelete = findViewById(R.id.btnDeleteMessage);
        progressBar = findViewById(R.id.progressBarInbox);
        recyclerView = findViewById(R.id.recyclerInbox);

        // Establecer la Toolbar como ActionBar
        setSupportActionBar(toolbar);

        // Configurar Drawer toggle (hamburger)
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Mostrar nombre del asesor en el encabezado del menú
        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        SharedPreferences prefs = getSharedPreferences("WorkerPrefs", Context.MODE_PRIVATE);
        String nombreAsesor = prefs.getString("nombre", "Asesor");
        navUsername.setText("Bienvenido, " + nombreAsesor);

        // Configurar navegación lateral
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_asesor_home) {
                // Menú principal del asesor
                startActivity(new Intent(this, WorkerMainActivity.class));
            } else if (id == R.id.nav_asesor_profile) {
                // Perfil del asesor
                startActivity(new Intent(this, WorkerProfileActivity.class));
            } else if (id == R.id.nav_asesor_logout) {
                // Cerrar sesión
                SharedPreferences workerPrefs = getSharedPreferences("WorkerPrefs", MODE_PRIVATE);
                workerPrefs.edit().clear().apply();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });


        // Inicializar repositorio
        repository = new MessageRepository(this);

        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter(allMessages, this::onMessageSelected);
        recyclerView.setAdapter(adapter);

        // Cargar mensajes desde el backend
        loadMessages();

        // Refrescar mensajes manualmente
        btnRefresh.setOnClickListener(v -> loadMessages());

        // Marcar como leído (múltiples seleccionados)
        btnMarkRead.setOnClickListener(v -> {
            List<Message> seleccionados = getMensajesSeleccionados();
            if (seleccionados.isEmpty()) {
                Toast.makeText(this, "Selecciona al menos un mensaje", Toast.LENGTH_SHORT).show();
                return;
            }
            for (Message m : seleccionados) {
                repository.markAsRead(m.getId(), success -> {
                    if (success) {
                        m.setLeido(true);
                        adapter.updateList(allMessages);
                    }
                });
            }
            Toast.makeText(this, "Mensajes marcados como leídos", Toast.LENGTH_SHORT).show();
        });

        // Eliminar mensaje (múltiples seleccionados)
        btnDelete.setOnClickListener(v -> {
            List<Message> seleccionados = getMensajesSeleccionados();
            if (seleccionados.isEmpty()) {
                Toast.makeText(this, "Selecciona al menos un mensaje", Toast.LENGTH_SHORT).show();
                return;
            }
            for (Message m : seleccionados) {
                repository.deleteMessage(m.getId(), success -> {
                    if (success) {
                        allMessages.remove(m);
                        adapter.updateList(allMessages);
                    }
                });
            }
            Toast.makeText(this, "Mensajes eliminados", Toast.LENGTH_SHORT).show();
        });

        // Filtrar mensajes al escribir en el buscador
        searchInboxText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Carga los mensajes desde el backend y actualiza la lista
     */
    private void loadMessages() {
        progressBar.setVisibility(View.VISIBLE);
        repository.getMessages(messages -> {
            allMessages.clear();
            allMessages.addAll(messages);
            adapter.updateList(allMessages);
            progressBar.setVisibility(View.GONE);

            // Mostrar mensaje si no hay resultados
            TextView txtNoResults = findViewById(R.id.txtNoResultsInbox);
            txtNoResults.setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    /**
     * Devuelve todos los mensajes seleccionados
     */
    private List<Message> getMensajesSeleccionados() {
        List<Message> seleccionados = new ArrayList<>();
        for (Message m : allMessages) {
            if (m.isSeleccionado()) {
                seleccionados.add(m);
            }
        }
        return seleccionados;
    }

    /**
     * Al seleccionar un mensaje, abrir el diálogo de lectura/respuesta
     */
    private void onMessageSelected(int messageId) {
        for (Message msg : allMessages) {
            if (msg.getId() == messageId) {
                showReplyDialog(msg);
                break;
            }
        }
    }

    /**
     * Muestra un diálogo para leer y responder al cliente
     */
    private void showReplyDialog(Message mensaje) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_reply_message, null);

        TextView txtDestinatario = dialogView.findViewById(R.id.txtDestinatario);
        EditText etContenidoRespuesta = dialogView.findViewById(R.id.etContenidoRespuesta);
        Button btnEnviarRespuesta = dialogView.findViewById(R.id.btnEnviarRespuesta); // ✅ corregido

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

            Reply reply = new Reply(mensaje.getId(), mensaje.getEmail(), contenido);
            repository.sendReply(reply, success -> {
                if (success) {
                    Toast.makeText(this, "Respuesta enviada correctamente", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();

                    // Marcar como leído tras responder
                    repository.markAsRead(mensaje.getId(), success2 -> {
                        if (success2) {
                            mensaje.setLeido(true);
                            adapter.updateList(allMessages);
                        }
                    });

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
