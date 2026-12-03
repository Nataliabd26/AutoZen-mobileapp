package com.example.autozen.activities.filial;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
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
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.activities.LoginActivity;
import com.example.autozen.activities.WorkerMainActivity;
import com.example.autozen.activities.WorkerProfileActivity;
import com.example.autozen.activities.admin.FilialesActivity;
import com.example.autozen.activities.admin.ManageWorkersActivity;
import com.example.autozen.activities.admin.VehicleAdminActivity;
import com.example.autozen.adapters.FilialReservationsAdapter;
import com.example.autozen.adapters.ReservationViewAdapter;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Filial;
import com.example.autozen.model.Reservation;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de gestión de reservas:
 * - Para ADMINISTRADOR: lista de filiales con buscador y diálogo de reservas por filial.
 * - Para ADMINISTRADOR_FILIAL y ASESOR: muestra directamente las reservas de su filial en pantalla, sin buscador ni diálogo.
 */
public class WorkerReservationsActivity extends AppCompatActivity {

    // UI principal
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    // Elementos comunes
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView txtNoResults;

    // Sesión
    private SharedPreferences prefs;
    private String rol;

    // --- Vista de filiales (solo para administrador) ---
    private RecyclerView recyclerViewFiliales;
    private FilialReservationsAdapter filialAdapter;
    private EditText searchBar;
    private final List<Filial> fullList = new ArrayList<>();
    private final List<Filial> filteredList = new ArrayList<>();

    // --- Vista de reservas directas (para admin_filial y mecánico) ---
    private RecyclerView recyclerViewReservations;
    private ReservationViewAdapter reservationsAdapter;
    private final List<Reservation> reservationsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_reservations);

        prefs = getSharedPreferences("WorkerPrefs", Context.MODE_PRIVATE);
        int workerId = prefs.getInt("workerID", -1);
        if (workerId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        rol = prefs.getString("rol", "");

        initializeUI();

        // Bifurcación de comportamiento según rol
        if ("administrador_filial".equalsIgnoreCase(rol) || "asesor".equalsIgnoreCase(rol)) {
            // Vista directa de reservas de su filial
            initializeReservationsView();
            fetchReservationsForOwnFilial();
        } else {
            // Vista de filiales con buscador y diálogo
            initializeRecyclerAndSearch();
            fetchFiliales();
        }
    }

    /**
     * Inicializa la interfaz: toolbar, drawer y menú lateral.
     */
    private void initializeUI() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setCheckedItem(R.id.nav_worker_reservations);

        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        String nombre = prefs.getString("nombre", "");
        String apellidos = prefs.getString("apellidos", "");
        navUsername.setText(!nombre.isEmpty() ? nombre + " " + apellidos : "Trabajador");

        navigationView.setNavigationItemSelectedListener(this::handleNavigation);
        configureDrawerMenuByRole(rol);
    }

    /**
     * Configura el menú lateral según el rol del trabajador.
     */
    private void configureDrawerMenuByRole(String rol) {
        Menu menu = navigationView.getMenu();

        if ("administrador".equalsIgnoreCase(rol)) {
            // Acceso completo, no ocultamos nada
            return;
        }

        if ("administrador_filial".equalsIgnoreCase(rol)) {
            // Ocultamos las opciones que no debe ver
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            // El resto (main, profile, vehicles, reservations, logout) quedan visibles
            return;
        }

        if ("asesor".equalsIgnoreCase(rol)) {
            // Ejemplo: ocultar todo menos perfil, reservas y logout
            menu.findItem(R.id.nav_worker_main).setVisible(false);
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(false);
            // Dejar visibles: perfil, reservas, logout
        }
    }

    /**
     * Maneja la navegación desde el menú lateral.
     */
    private boolean handleNavigation(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_worker_profile) {
            startActivity(new Intent(this, WorkerProfileActivity.class));
        } else if (id == R.id.nav_worker_main) {
            Intent intent = new Intent(this, WorkerMainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } else if (id == R.id.nav_manage_workers) {
            startActivity(new Intent(this, ManageWorkersActivity.class));
        } else if (id == R.id.nav_manage_filiales) {
            startActivity(new Intent(this, FilialesActivity.class));
        } else if (id == R.id.nav_manage_vehicles) {
            startActivity(new Intent(this, VehicleAdminActivity.class));
        } else if (id == R.id.nav_worker_reservations) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (id == R.id.nav_worker_logout) {
            prefs.edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // ============================
    //   MODO ADMINISTRADOR
    // ============================

    /**
     * Inicializa el RecyclerView y el campo de búsqueda para mostrar filiales.
     */
    private void initializeRecyclerAndSearch() {
        recyclerViewFiliales = findViewById(R.id.recyclerViewFiliales);
        searchBar = findViewById(R.id.searchFilialText);
        progressBar = findViewById(R.id.progressBarFiliales);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshFiliales);
        txtNoResults = findViewById(R.id.txtNoResults);

        recyclerViewFiliales.setLayoutManager(new LinearLayoutManager(this));
        filialAdapter = new FilialReservationsAdapter(filteredList, this::mostrarDialogoReservas);
        recyclerViewFiliales.setAdapter(filialAdapter);

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });

        swipeRefreshLayout.setOnRefreshListener(this::fetchFiliales);
    }

    /**
     * Carga la lista de filiales desde el backend (modo administrador).
     */
    private void fetchFiliales() {
        if (!swipeRefreshLayout.isRefreshing()) progressBar.setVisibility(View.VISIBLE);

        String url = WebService.RAIZ + WebService.GET_FILIALS;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    fullList.clear();
                    try {
                        if (response.optBoolean("success")) {
                            JSONArray filialesArray = response.getJSONArray("filiales");
                            for (int i = 0; i < filialesArray.length(); i++) {
                                JSONObject obj = filialesArray.getJSONObject(i);
                                Filial f = new Filial(
                                        obj.getInt("ID"),
                                        obj.getString("Nombre"),
                                        obj.getString("Ciudad"),
                                        obj.optString("Telefono", "")
                                );
                                fullList.add(f);
                            }
                            filter(searchBar.getText().toString());
                        } else {
                            Toast.makeText(this, "Error: " + response.optString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parseando datos", Toast.LENGTH_SHORT).show();
                    }
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                },
                error -> {
                    Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    /**
     * Filtra la lista de filiales por nombre o ciudad.
     */
    private void filter(String text) {
        String q = text.trim().toLowerCase();
        filteredList.clear();
        if (q.isEmpty()) {
            filteredList.addAll(fullList);
        } else {
            for (Filial f : fullList) {
                if (f.getNombre().toLowerCase().contains(q) ||
                        f.getCiudad().toLowerCase().contains(q)) {
                    filteredList.add(f);
                }
            }
        }
        filialAdapter.notifyDataSetChanged();
        txtNoResults.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * Muestra un diálogo con la lista de reservas de la filial seleccionada (modo administrador).
     */
    private void mostrarDialogoReservas(Filial filial) {
        TextView customTitle = new TextView(this);
        customTitle.setText("Reservas - " + filial.getNombre());
        customTitle.setPadding(40, 40, 40, 20);
        customTitle.setTextSize(20);
        customTitle.setTypeface(null, Typeface.BOLD);
        customTitle.setTextColor(Color.parseColor("#391b19"));

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_reservas_filial, null);
        RecyclerView rvReservas = dialogView.findViewById(R.id.recyclerViewReservas);
        ProgressBar pbReservas = dialogView.findViewById(R.id.progressBarReservas);
        TextView txtNoReservas = dialogView.findViewById(R.id.txtNoReservas);

        rvReservas.setLayoutManager(new LinearLayoutManager(this));
        List<Reservation> reservasList = new ArrayList<>();
        ReservationViewAdapter reservasAdapter = new ReservationViewAdapter(this, reservasList);
        rvReservas.setAdapter(reservasAdapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setCustomTitle(customTitle)
                .setView(dialogView)
                .setPositiveButton("Cerrar", null)
                .create();

        dialog.show();

        pbReservas.setVisibility(View.VISIBLE);
        String url = WebService.RAIZ + WebService.GET_RESERVATIONS_BY_FILIAL + "?id_filial=" + filial.getId();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    pbReservas.setVisibility(View.GONE);
                    reservasList.clear();
                    try {
                        if (response.optBoolean("success")) {
                            JSONArray arr = response.getJSONArray("reservas");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                JSONObject vehiculo = obj.getJSONObject("vehiculo");
                                JSONObject usuario = obj.getJSONObject("usuario");
                                JSONObject reserva = obj.getJSONObject("reserva");

                                reservasList.add(new Reservation(
                                        reserva.getInt("id"),
                                        usuario.getInt("id"),
                                        usuario.optString("nombre", ""),
                                        usuario.optString("apellidos", ""),
                                        usuario.optString("email", ""),
                                        usuario.optString("telefono", ""),
                                        reserva.optString("fecha_inicio", ""),
                                        reserva.optString("hora_inicio", ""),
                                        reserva.optString("fecha_fin", ""),
                                        reserva.optString("hora_fin", ""),
                                        vehiculo.getInt("id"),
                                        vehiculo.getString("marca") + " " + vehiculo.getString("modelo"),
                                        vehiculo.optString("imagenUrl", null)
                                ));
                            }
                            reservasAdapter.notifyDataSetChanged();
                            txtNoReservas.setVisibility(reservasList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(this, response.optString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parseando reservas", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    pbReservas.setVisibility(View.GONE);
                    Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    // ============================
    //   MODO ADMINISTRADOR_FILIAL / MECÁNICO
    // ============================

    /**
     * Inicializa la vista para mostrar directamente las reservas de la propia filial.
     */
    private void initializeReservationsView() {
        // Ocultar buscador y texto de no resultados de filiales
        findViewById(R.id.searchFilialText).setVisibility(View.GONE);
        txtNoResults = findViewById(R.id.txtNoResults);
        txtNoResults.setVisibility(View.GONE);

        progressBar = findViewById(R.id.progressBarFiliales);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshFiliales);

        // Reutilizamos el mismo RecyclerView de filiales para mostrar reservas
        recyclerViewReservations = findViewById(R.id.recyclerViewFiliales);
        recyclerViewReservations.setLayoutManager(new LinearLayoutManager(this));
        reservationsAdapter = new ReservationViewAdapter(this, reservationsList);
        recyclerViewReservations.setAdapter(reservationsAdapter);

        swipeRefreshLayout.setOnRefreshListener(this::fetchReservationsForOwnFilial);
    }

    /**
     * Carga las reservas de la filial del trabajador (modo administrador_filial/mecánico).
     */
    private void fetchReservationsForOwnFilial() {
        if (!swipeRefreshLayout.isRefreshing()) progressBar.setVisibility(View.VISIBLE);

        int idFilial = prefs.getInt("id_filial", -1);
        if (idFilial <= 0) {
            Toast.makeText(this, "No se encontró la filial del trabajador", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            swipeRefreshLayout.setRefreshing(false);
            return;
        }

        String url = WebService.RAIZ + WebService.GET_RESERVATIONS_BY_FILIAL + "?id_filial=" + idFilial;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    reservationsList.clear();
                    try {
                        if (response.optBoolean("success")) {
                            JSONArray arr = response.getJSONArray("reservas");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                JSONObject vehiculo = obj.getJSONObject("vehiculo");
                                JSONObject usuario = obj.getJSONObject("usuario");
                                JSONObject reserva = obj.getJSONObject("reserva");

                                reservationsList.add(new Reservation(
                                        reserva.getInt("id"),
                                        usuario.getInt("id"),
                                        usuario.optString("nombre", ""),
                                        usuario.optString("apellidos", ""),
                                        usuario.optString("email", ""),
                                        usuario.optString("telefono", ""),
                                        reserva.optString("fecha_inicio", ""),
                                        reserva.optString("hora_inicio", ""),
                                        reserva.optString("fecha_fin", ""),
                                        reserva.optString("hora_fin", ""),
                                        vehiculo.getInt("id"),
                                        vehiculo.getString("marca") + " " + vehiculo.getString("modelo"),
                                        vehiculo.optString("imagenUrl", null)
                                ));
                            }
                            reservationsAdapter.notifyDataSetChanged();
                            txtNoResults.setVisibility(reservationsList.isEmpty() ? View.VISIBLE : View.GONE);
                        } else {
                            Toast.makeText(this, response.optString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parseando reservas", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show();
                }
        );

        Volley.newRequestQueue(this).add(request);
    }

    /**
     * Cierra el menú lateral si está abierto al pulsar atrás.
     */
    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
