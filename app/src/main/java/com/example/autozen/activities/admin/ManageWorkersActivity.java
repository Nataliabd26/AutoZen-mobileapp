package com.example.autozen.activities.admin;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.activities.LoginActivity;
import com.example.autozen.activities.WorkerMainActivity;
import com.example.autozen.activities.WorkerProfileActivity;
import com.example.autozen.activities.filial.WorkerReservationsActivity;
import com.example.autozen.adapters.WorkerAdapter;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Worker;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;
import com.example.autozen.activities.asesor.InboxActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pantalla de gestión de trabajadores:
 * - Muestra lista en un RecyclerView
 * - Búsqueda por texto (nombre, apellidos, email, rol)
 * - Carga inicial con ProgressBar y recarga manual con SwipeRefreshLayout
 * - Drawer con menú contextual según rol
 * - Alta de trabajador con diálogo (spinners de Rol y Filial)
 * - Edición de trabajador con diálogo (campos pre-rellenados)
 */
public class ManageWorkersActivity extends AppCompatActivity {

    // UI principal
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    // Lista y estado vacío
    private RecyclerView recyclerViewWorkers;
    private WorkerAdapter adapter;
    private TextView txtNoResults;
    private EditText searchBar;

    // Indicadores de carga
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;

    // Sesión
    private SharedPreferences prefs;
    private String rol; // rol del usuario logueado (administrador, administrador_filial, mecanico)

    // Datos
    private final List<Worker> workerList = new ArrayList<>();
    private final List<Worker> fullList = new ArrayList<>();

    // Red
    private RequestQueue requestQueue;

    // Filiales dinámicas para los Spinners
    private final List<String> filialesList = new ArrayList<>();
    private final List<Integer> filialesIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_workers);

        prefs = getSharedPreferences("WorkerPrefs", Context.MODE_PRIVATE);
        int workerId = prefs.getInt("workerID", -1);
        if (workerId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        rol = prefs.getString("rol", "");

        requestQueue = Volley.newRequestQueue(this);

        initializeUI();
        initializeRecyclerAndSearch();
        fetchWorkers(); // Carga inicial
    }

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

        navigationView.setCheckedItem(R.id.nav_manage_workers);

        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        setWorkerNameHeader(navUsername);

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_worker_profile) {
                startActivity(new Intent(this, WorkerProfileActivity.class));
            } else if (id == R.id.nav_worker_main) {
                Intent intent = new Intent(this, WorkerMainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } else if (id == R.id.nav_manage_filiales) {
                startActivity(new Intent(this, FilialesActivity.class));
            } else if (id == R.id.nav_manage_vehicles) {
                startActivity(new Intent(this, VehicleAdminActivity.class));
            } else if (id == R.id.nav_worker_reservations) {
                startActivity(new Intent(this, WorkerReservationsActivity.class));
            } else if (id == R.id.nav_inbox) {
                startActivity(new Intent(this, InboxActivity.class));
            } else if (id == R.id.nav_worker_logout) {
                prefs.edit().clear().apply();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        configureDrawerMenuByRole(rol);
    }

    private void initializeRecyclerAndSearch() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshWorkers);
        progressBar = findViewById(R.id.progressBarWorkers);
        recyclerViewWorkers = findViewById(R.id.recyclerViewWorkers);
        txtNoResults = findViewById(R.id.txtNoResults);
        searchBar = findViewById(R.id.searchWorkerText);

        recyclerViewWorkers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new WorkerAdapter(workerList, new WorkerAdapter.OnWorkerActionListener() {
                @Override public void onEdit(Worker worker) {
                    mostrarDialogoEditarTrabajador(worker);
                }

                @Override public void onDelete(Worker worker) {
                    mostrarDialogoEliminarTrabajador(worker);
                }
            });

        recyclerViewWorkers.setAdapter(adapter);

        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                filter(s.toString());
            }
        });

        findViewById(R.id.btnAddWorker).setOnClickListener(v -> mostrarDialogoAgregarTrabajador());
        swipeRefreshLayout.setOnRefreshListener(this::fetchWorkers);
        updateEmptyState();
    }

    private void updateEmptyState() {
        boolean empty = workerList.isEmpty();
        txtNoResults.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void setWorkerNameHeader(TextView navUsername) {
        String nombre = prefs.getString("nombre", "");
        String apellidos = prefs.getString("apellidos", "");
        navUsername.setText(!nombre.isEmpty() ? nombre + " " + apellidos : "Trabajador");
    }

    private void configureDrawerMenuByRole(String rol) {
        Menu menu = navigationView.getMenu();
        android.view.MenuItem inboxItem = menu.findItem(R.id.nav_inbox);

        if ("administrador".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(true);
            menu.findItem(R.id.nav_manage_filiales).setVisible(true);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(true);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);

            // Hacer visible la Bandeja de Entrada para el administrador
            if (inboxItem != null) {
                inboxItem.setVisible(true);
            }

        } else if ("administrador_filial".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(true);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);
            // Ocultar Bandeja de Entrada
            if (inboxItem != null) {
                inboxItem.setVisible(false);
            }

        } else if ("asesor".equals(rol)) {
            // El asesor solo ve su Bandeja de entrada y Reservas (además de Perfil/Main/Logout)
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(false);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);

            // Hacer visible la Bandeja de Entrada para el asesor
            if (inboxItem != null) {
                inboxItem.setVisible(true);
            }

        } else {
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(false);
            menu.findItem(R.id.nav_worker_reservations).setVisible(false);
            if (inboxItem != null) {
                inboxItem.setVisible(false);
            }
        }
    }
    /**
     * Muestra el diálogo emergente para agregar trabajador con spinners
     */
    private void mostrarDialogoAgregarTrabajador() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_worker, null);

        EditText etEmail = dialogView.findViewById(R.id.etWorkerEmail);
        EditText etPassword = dialogView.findViewById(R.id.etWorkerPassword);
        EditText etNombre = dialogView.findViewById(R.id.etWorkerNombre);
        EditText etApellidos = dialogView.findViewById(R.id.etWorkerApellidos);
        EditText etDni = dialogView.findViewById(R.id.etWorkerDni);
        Spinner spinnerRol = dialogView.findViewById(R.id.spinnerWorkerRol);
        Spinner spinnerFilial = dialogView.findViewById(R.id.spinnerWorkerFilial);

        // Rol: opciones fijas
        String[] roles = {"administrador", "administrador_filial", "asesor"};
        ArrayAdapter<String> rolAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_white, roles);
        rolAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_white);
        spinnerRol.setAdapter(rolAdapter);

        // Filiales: cargar dinámicamente
        filialesList.clear();
        filialesIds.clear();
        filialesList.add("Sin filial");
        filialesIds.add(null);

        String url = WebService.RAIZ + WebService.GET_FILIALS;
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        JSONArray arr = obj.getJSONArray("filiales");
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject f = arr.getJSONObject(i);
                            filialesList.add(f.getString("Nombre"));
                            filialesIds.add(f.getInt("ID"));
                        }
                        ArrayAdapter<String> filialAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_white, filialesList);
                        filialAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_white);
                        spinnerFilial.setAdapter(filialAdapter);
                    } catch (Exception e) {
                        Toast.makeText(this, "Error al cargar filiales", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        );
        requestQueue.add(req);

        // Título personalizado
        TextView titulo = new TextView(this);
        titulo.setText("Agregar Trabajador");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setView(dialogView)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    try {
                        String email = etEmail.getText().toString().trim();
                        String password = etPassword.getText().toString().trim();
                        String nombre = etNombre.getText().toString().trim();
                        String apellidos = etApellidos.getText().toString().trim();
                        String dni = etDni.getText().toString().trim();
                        String rolNuevo = spinnerRol.getSelectedItem().toString();
                        Integer idFilial = filialesIds.get(spinnerFilial.getSelectedItemPosition());
                        int idFilialFinal = (idFilial != null) ? idFilial : -1;

                        if (nombre.isEmpty() || apellidos.isEmpty() || email.isEmpty()) {
                            Toast.makeText(this, "Nombre, apellidos y email son obligatorios", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Worker nuevo = new Worker(0, email, password, nombre, apellidos, dni, rolNuevo, idFilialFinal);
                        agregarTrabajadorEnBackend(nuevo);

                    } catch (Exception e) {
                        Toast.makeText(this, "Revisa los campos del formulario", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Envía un nuevo trabajador al backend usando Volley
     */
    private void agregarTrabajadorEnBackend(Worker worker) {
        String url = WebService.RAIZ + WebService.ADD_WORKERS;

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", "Sin mensaje");
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                        if (success) {
                            fetchWorkers(); // Refrescar lista
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error procesando respuesta", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nombre", worker.getNombre());
                params.put("apellidos", worker.getApellidos());
                params.put("email", worker.getEmail());
                params.put("password", worker.getPassword());
                params.put("dni", worker.getDni());
                params.put("rol", worker.getRol());
                params.put("id_filial", worker.getIdFilial() > 0 ? String.valueOf(worker.getIdFilial()) : "");
                // Rol del solicitante (respaldo si no hay sesión PHP)
                params.put("rol_solicitante", rol);
                return params;
            }
        };

        requestQueue.add(request);
    }

    /**
     * Descarga lista completa, mostrando ProgressBar o SwipeRefresh según el caso
     */
    private void fetchWorkers() {
        if (!swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }

        String url = WebService.RAIZ + WebService.GET_WORKERS;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    fullList.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            // Campos esperados del PHP getWorkers.php
                            int id = obj.optInt("id", 0);
                            String email = obj.optString("email", null);
                            String nombre = obj.optString("nombre", null);
                            String apellidos = obj.optString("apellidos", null);
                            String dni = obj.optString("dni", null);
                            String rolJson = obj.optString("rol", null);
                            int idFilial = obj.optInt("id_filial", -1);

                            Worker w = new Worker(id, email, null, nombre, apellidos, dni, rolJson, idFilial);
                            fullList.add(w);
                        }

                        workerList.clear();
                        workerList.addAll(fullList);
                        adapter.notifyDataSetChanged();
                        updateEmptyState();

                        String query = searchBar.getText() != null ? searchBar.getText().toString() : "";
                        if (!query.isEmpty()) filter(query);

                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parseando datos", Toast.LENGTH_SHORT).show();
                        updateEmptyState();
                    }

                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                },
                error -> {
                    Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                    progressBar.setVisibility(View.GONE);
                    swipeRefreshLayout.setRefreshing(false);
                }
        );

        requestQueue.add(request);
    }

    /**
     * Filtrado de trabajadores por nombre, apellidos, email o rol.
     */
    private void filter(String text) {
        String q = text == null ? "" : text.trim().toLowerCase();
        if (q.isEmpty()) {
            adapter.filterList(new ArrayList<>(fullList));
            txtNoResults.setVisibility(fullList.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        List<Worker> filteredList = new ArrayList<>();
        for (Worker w : fullList) {
            boolean match =
                    (w.getNombre() != null && w.getNombre().toLowerCase().contains(q)) ||
                            (w.getApellidos() != null && w.getApellidos().toLowerCase().contains(q)) ||
                            (w.getEmail() != null && w.getEmail().toLowerCase().contains(q)) ||
                            (w.getRol() != null && w.getRol().toLowerCase().contains(q));
            if (match) filteredList.add(w);
        }

        txtNoResults.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.filterList(filteredList);
    }

    /**
     * Muestra el diálogo de edición con datos pre-rellenados y spinners
     */
    private void mostrarDialogoEditarTrabajador(Worker worker) {
        // Puedes usar un layout específico para edición si lo prefieres
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_worker, null);

        EditText etEmail = dialogView.findViewById(R.id.etWorkerEmail);
        EditText etPassword = dialogView.findViewById(R.id.etWorkerPassword);
        EditText etNombre = dialogView.findViewById(R.id.etWorkerNombre);
        EditText etApellidos = dialogView.findViewById(R.id.etWorkerApellidos);
        EditText etDni = dialogView.findViewById(R.id.etWorkerDni);
        Spinner spinnerRol = dialogView.findViewById(R.id.spinnerWorkerRol);
        Spinner spinnerFilial = dialogView.findViewById(R.id.spinnerWorkerFilial);

        // Pre-cargar campos de texto
        etEmail.setText(worker.getEmail());
        etNombre.setText(worker.getNombre());
        etApellidos.setText(worker.getApellidos());
        etDni.setText(worker.getDni());
        etPassword.setText(""); // vacío: si no cambia, backend no actualiza

        // Rol: opciones fijas y selección actual
        String[] roles = {"administrador", "administrador_filial", "mecanico"};
        ArrayAdapter<String> rolAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_white, roles);
        rolAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_white);
        spinnerRol.setAdapter(rolAdapter);
        int rolIndex = Arrays.asList(roles).indexOf(worker.getRol());
        if (rolIndex >= 0) spinnerRol.setSelection(rolIndex);

        // Filiales: cargar dinámicamente y seleccionar la actual
        filialesList.clear();
        filialesIds.clear();
        filialesList.add("Sin filial");
        filialesIds.add(null);

        String url = WebService.RAIZ + WebService.GET_FILIALS;
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        JSONArray arr = obj.getJSONArray("filiales");
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject f = arr.getJSONObject(i);
                            filialesList.add(f.getString("Nombre"));
                            filialesIds.add(f.getInt("ID"));
                        }

                        ArrayAdapter<String> filialAdapter = new ArrayAdapter<>(this, R.layout.spinner_item_white, filialesList);
                        filialAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_white);
                        spinnerFilial.setAdapter(filialAdapter);

                        // Seleccionar filial actual del worker (o "Sin filial")
                        Integer currentId = (worker.getIdFilial() > 0) ? worker.getIdFilial() : null;
                        int index = filialesIds.indexOf(currentId);
                        if (index >= 0) spinnerFilial.setSelection(index);
                    } catch (Exception e) {
                        Toast.makeText(this, "Error al cargar filiales", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        );
        requestQueue.add(req);

        // Título personalizado
        TextView titulo = new TextView(this);
        titulo.setText("Editar Trabajador");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setView(dialogView)
                .setPositiveButton("Guardar cambios", (dialog, which) -> {
                    try {
                        String email = etEmail.getText().toString().trim();
                        String password = etPassword.getText().toString().trim();
                        String nombre = etNombre.getText().toString().trim();
                        String apellidos = etApellidos.getText().toString().trim();
                        String dni = etDni.getText().toString().trim();
                        String rolNuevo = spinnerRol.getSelectedItem().toString();
                        Integer idFilial = filialesIds.get(spinnerFilial.getSelectedItemPosition());
                        int idFilialFinal = (idFilial != null) ? idFilial : -1;

                        actualizarTrabajadorEnBackend(
                                worker.getId(),
                                email,
                                password,
                                nombre,
                                apellidos,
                                dni,
                                rolNuevo,
                                idFilialFinal
                        );

                    } catch (Exception e) {
                        Toast.makeText(this, "Revisa los campos del formulario", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Envía los datos modificados al backend para actualizar el trabajador
     */
    private void actualizarTrabajadorEnBackend(int id, String email, String password, String nombre, String apellidos, String dni, String rol, int idFilial) {
        String url = WebService.RAIZ + WebService.UPDATE_WORKER;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", "Sin mensaje");
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                        if (success) fetchWorkers(); // Refrescar lista
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error procesando respuesta", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                params.put("email", email);
                params.put("password", password); // si vacío, el backend no la actualiza
                params.put("nombre", nombre);
                params.put("apellidos", apellidos);
                params.put("dni", dni);
                params.put("rol", rol);
                params.put("id_filial", idFilial > 0 ? String.valueOf(idFilial) : "");
                params.put("rol_solicitante", prefs.getString("rol", ""));
                return params;
            }
        };

        requestQueue.add(request);
    }

    /**
     * Muestra un diálogo de confirmación para eliminar un trabajador
     */
    private void mostrarDialogoEliminarTrabajador(Worker worker) {
        TextView titulo = new TextView(this);
        titulo.setText("Eliminar Trabajador");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setMessage("¿Estás seguro que deseas eliminar el trabajador seleccionado?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarTrabajadorEnBackend(worker.getId());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
    /**
     * Envía la petición al backend para eliminar el trabajador
     */
    private void eliminarTrabajadorEnBackend(int id) {
        String url = WebService.RAIZ + WebService.DELETE_WORKER;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", "Sin mensaje");
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                        if (success) fetchWorkers(); // Refrescar lista
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error procesando respuesta", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                params.put("rol_solicitante", prefs.getString("rol", ""));
                return params;
            }
        };

        requestQueue.add(request);
    }

}