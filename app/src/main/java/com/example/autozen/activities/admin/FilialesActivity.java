package com.example.autozen.activities.admin;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Menu;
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
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.activities.LoginActivity;
import com.example.autozen.activities.WorkerMainActivity;
import com.example.autozen.activities.WorkerProfileActivity;
import com.example.autozen.activities.filial.WorkerReservationsActivity;
import com.example.autozen.adapters.FilialAdapter;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Filial;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pantalla de gestión de filiales:
 * - Lista en RecyclerView
 * - Búsqueda por texto (nombre, ciudad, teléfono)
 * - Alta, edición y eliminación de filiales con diálogos
 * - Drawer con menú contextual según rol
 */
public class FilialesActivity extends AppCompatActivity {

    // UI principal
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    // Lista y estado vacío
    private RecyclerView recyclerViewFiliales;
    private FilialAdapter adapter;
    private TextView txtNoResults;
    private EditText searchBar;

    // Indicadores de carga
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;

    // Sesión
    private SharedPreferences prefs;
    private String rol; // rol del usuario logueado

    // Datos
    private final List<Filial> filialList = new ArrayList<>();
    private final List<Filial> fullList = new ArrayList<>();

    // Red
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filiales);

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
        fetchFiliales(); // Carga inicial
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

        navigationView.setCheckedItem(R.id.nav_manage_filiales);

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
            } else if (id == R.id.nav_manage_workers) {
                startActivity(new Intent(this, ManageWorkersActivity.class));
            } else if (id == R.id.nav_manage_vehicles) {
                startActivity(new Intent(this, VehicleAdminActivity.class));
            } else if (id == R.id.nav_worker_reservations) {
                startActivity(new Intent(this, WorkerReservationsActivity.class));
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
        swipeRefreshLayout = findViewById(R.id.swipeRefreshFiliales);
        progressBar = findViewById(R.id.progressBarFiliales);
        recyclerViewFiliales = findViewById(R.id.recyclerViewFiliales);
        txtNoResults = findViewById(R.id.txtNoResults);
        searchBar = findViewById(R.id.searchFilialText);

        recyclerViewFiliales.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FilialAdapter(filialList, new FilialAdapter.OnFilialActionListener() {
            @Override public void onEdit(Filial filial) {
                mostrarDialogoEditarFilial(filial);
            }

            @Override public void onDelete(Filial filial) {
                mostrarDialogoEliminarFilial(filial);
            }
        });

        recyclerViewFiliales.setAdapter(adapter);

        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                filter(s.toString());
            }
        });

        findViewById(R.id.btnAddFilial).setOnClickListener(v -> mostrarDialogoAgregarFilial());
        swipeRefreshLayout.setOnRefreshListener(this::fetchFiliales);
        updateEmptyState();
    }

    private void updateEmptyState() {
        boolean empty = filialList.isEmpty();
        txtNoResults.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void setWorkerNameHeader(TextView navUsername) {
        String nombre = prefs.getString("nombre", "");
        String apellidos = prefs.getString("apellidos", "");
        navUsername.setText(!nombre.isEmpty() ? nombre + " " + apellidos : "Trabajador");
    }

    private void configureDrawerMenuByRole(String rol) {
        Menu menu = navigationView.getMenu();
        if ("administrador".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(true);
            menu.findItem(R.id.nav_manage_filiales).setVisible(true);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(true);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);
        } else if ("administrador_filial".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(true);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);
        } else if ("mecanico".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(false);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);
        }
    }

    /**
     * Descarga lista completa de filiales
     */
    private void fetchFiliales() {
        if (!swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }

        String url = WebService.RAIZ + WebService.GET_FILIALS;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    fullList.clear();
                    try {
                        JSONArray arr = response.getJSONArray("filiales");
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject obj = arr.getJSONObject(i);

                            int id = obj.optInt("ID", 0);
                            String nombre = obj.optString("Nombre", "");
                            String direccion = obj.optString("Direccion", "");
                            String ciudad = obj.optString("Ciudad", "");
                            String encargado = obj.optString("Encargado", "");
                            String telefono = obj.optString("Telefono", "");
                            String email = obj.optString("Email", "");
                            String fechaCreacion = obj.optString("FechaCreacion", "");

                            Filial f = new Filial(id, nombre, direccion, ciudad, encargado, telefono, email, fechaCreacion);
                            fullList.add(f);
                        }

                        filialList.clear();
                        filialList.addAll(fullList);
                        adapter.filterList(new ArrayList<>(fullList));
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
     * Filtrado de filiales por nombre, ciudad o teléfono.
     */
    private void filter(String text) {
        String q = text == null ? "" : text.trim().toLowerCase();
        if (q.isEmpty()) {
            adapter.filterList(new ArrayList<>(fullList));
            txtNoResults.setVisibility(fullList.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }

        List<Filial> filteredList = new ArrayList<>();
        for (Filial f : fullList) {
            boolean match =
                    (f.getNombre() != null && f.getNombre().toLowerCase().contains(q)) ||
                            (f.getCiudad() != null && f.getCiudad().toLowerCase().contains(q)) ||
                            (f.getTelefono() != null && f.getTelefono().toLowerCase().contains(q));
            if (match) filteredList.add(f);
        }

        txtNoResults.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.filterList(filteredList);
    }

    /**
     * Muestra el diálogo emergente para agregar filial
     */
    private void mostrarDialogoEditarFilial(Filial filial) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_filial, null);

        EditText etNombre = dialogView.findViewById(R.id.etFilialNombre);
        EditText etDireccion = dialogView.findViewById(R.id.etFilialDireccion);
        EditText etCiudad = dialogView.findViewById(R.id.etFilialCiudad);
        EditText etTelefono = dialogView.findViewById(R.id.etFilialTelefono);

        // Pre-cargar datos completos
        etNombre.setText(filial.getNombre());
        etDireccion.setText(filial.getDireccion());
        etCiudad.setText(filial.getCiudad());
        etTelefono.setText(filial.getTelefono());

        TextView titulo = new TextView(this);
        titulo.setText("Editar Filial");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setView(dialogView)
                .setPositiveButton("Guardar cambios", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String direccion = etDireccion.getText().toString().trim();
                    String ciudad = etCiudad.getText().toString().trim();
                    String telefono = etTelefono.getText().toString().trim();

                    if (nombre.isEmpty() || direccion.isEmpty() || ciudad.isEmpty()) {
                        Toast.makeText(this, "Nombre, dirección y ciudad son obligatorios", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Validación de teléfono
                    if (!telefono.matches("\\d{9}")) {
                        Toast.makeText(this, "El teléfono debe tener exactamente 9 dígitos numéricos", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    actualizarFilialEnBackend(filial.getId(), nombre, direccion, ciudad, telefono);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void agregarFilialEnBackend(String nombre, String direccion, String ciudad, String telefono) {
        String url = WebService.RAIZ + "/android/filiales/addFilial.php";

        StringRequest request = new StringRequest(Request.Method.GET, // según tu backend actual
                url + "?nombre=" + nombre + "&direccion=" + direccion + "&ciudad=" + ciudad + "&telefono=" + telefono,
                response -> {
                    Toast.makeText(this, "Filial añadida correctamente", Toast.LENGTH_SHORT).show();
                    fetchFiliales();
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }

    /**
     * Muestra el diálogo de edición de filial
     */
    private void mostrarDialogoAgregarFilial() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_filial, null);

        EditText etNombre = dialogView.findViewById(R.id.etFilialNombre);
        EditText etDireccion = dialogView.findViewById(R.id.etFilialDireccion);
        EditText etCiudad = dialogView.findViewById(R.id.etFilialCiudad);
        EditText etTelefono = dialogView.findViewById(R.id.etFilialTelefono);

        TextView titulo = new TextView(this);
        titulo.setText("Agregar Filial");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setView(dialogView)
                .setPositiveButton("Guardar", null) // <-- Se pasa 'null' para tomar control manual
                .setNegativeButton("Cancelar", null)
                .create();

        //  Mostrar el diálogo y luego configurar el Listener
        dialog.show();

        //Sobrescribir el comportamiento del botón "Guardar"
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();
            String ciudad = etCiudad.getText().toString().trim();
            String telefono = etTelefono.getText().toString().trim();

            // 1. Validación de campos obligatorios
            if (nombre.isEmpty() || direccion.isEmpty() || ciudad.isEmpty()) {
                Toast.makeText(this, "Nombre, dirección y ciudad son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2. Validación de teléfono
            // Si se introduce más números de 9, el match falla y entra aquí
            if (!telefono.matches("\\d{9}")) {
                Toast.makeText(this, "El teléfono debe tener exactamente 9 dígitos numéricos", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3. SI LAS VALIDACIONES PASAN:
            agregarFilialEnBackend(nombre, direccion, ciudad, telefono);
            dialog.dismiss(); // cerramos el diálogo manualmente solo si fue exitoso
        });
    }

    private void actualizarFilialEnBackend(int id, String nombre, String direccion, String ciudad, String telefono) {
        String url = WebService.RAIZ + "/android/filiales/editFilial.php";

        StringRequest request = new StringRequest(Request.Method.POST,
                url,
                response -> {
                    Toast.makeText(this, "Filial actualizada correctamente", Toast.LENGTH_SHORT).show();
                    fetchFiliales();
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                params.put("nombre", nombre);
                params.put("direccion", direccion);
                params.put("ciudad", ciudad);
                params.put("telefono", telefono);
                return params;
            }
        };

        requestQueue.add(request);
    }

    /**
     * Muestra un diálogo de confirmación para eliminar una filial
     */
    private void mostrarDialogoEliminarFilial(Filial filial) {
        TextView titulo = new TextView(this);
        titulo.setText("Eliminar Filial");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setMessage("¿Estás seguro que deseas eliminar la filial seleccionada?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarFilialEnBackend(filial.getId());
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarFilialEnBackend(int id) {
        String url = WebService.RAIZ + "/android/filiales/deleteFilial.php";

        StringRequest request = new StringRequest(Request.Method.GET, // según tu backend actual
                url + "?id=" + id,
                response -> {
                    Toast.makeText(this, "Filial eliminada correctamente", Toast.LENGTH_SHORT).show();
                    fetchFiliales();
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }
}
