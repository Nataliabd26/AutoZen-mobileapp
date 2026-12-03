package com.example.autozen.activities;

import static android.text.TextUtils.isEmpty;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.activities.admin.FilialesActivity;
import com.example.autozen.activities.admin.ManageWorkersActivity;
import com.example.autozen.activities.admin.VehicleAdminActivity;
import com.example.autozen.activities.asesor.InboxActivity;
import com.example.autozen.activities.filial.WorkerReservationsActivity;
import com.example.autozen.controllers.WebService;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
Pantalla de perfil de trabajador:
- DrawerLayout + Toolbar con icono de menú (hamburger).
- Prefill desde Intent o SharedPreferences; si faltan datos, fetch al backend por ID.
- Campo de rol y filial siempre visibles (spinners), pero editables solo para "administrador".
- "administrador" puede editar todo; "administrador_filial" y "asesor" solo visualizan.
- Envía cambios a updateWorker.php (POST) con rol_solicitante.
- No envía contraseña si se deja como “••••••”.
- Si el trabajador editado es el mismo logueado, se actualiza WorkerPrefs tras guardar.
*/
public class WorkerProfileActivity extends AppCompatActivity {

    // Drawer & Toolbar
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private NavigationView navigationView;
    private Toolbar toolbar;

    // Campos
    private EditText etNombre, etApellidos, etEmail, etPass, etDni;
    private Spinner spinnerRol, spinnerFilial;
    private Button btGuardar, btVolver;
    private TextView tvError;
    private LinearLayout layoutAdmin; // Contenedor de spinners (rol/filial) para mostrar siempre

    // Listas para filiales (posición 0 = "Sin filial" = null)
    private final List<String> filialesList = new ArrayList<>();
    private final List<Integer> filialesIds = new ArrayList<>();

    // Datos a editar/mostrar
    private int workerId = 0;
    private String nombre = "", apellidos = "", email = "", dni = "";
    private String rolTrabajador = "", rolSolicitante = "";
    private Integer idFilialTrabajador = null;

    // Sesión
    private SharedPreferences workerPrefs;

    private static final String PASS_PLACEHOLDER = "••••••";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_profile);

        // Preferencias de sesión del trabajador logueado
        workerPrefs = getSharedPreferences("WorkerPrefs", Context.MODE_PRIVATE);

        // --- Toolbar + Drawer ---
        // --- Toolbar + Drawer ---
        drawerLayout = findViewById(R.id.drawer_layout_worker);
        navigationView = findViewById(R.id.nav_view_worker);
        toolbar = findViewById(R.id.toolbar_worker);
        setSupportActionBar(toolbar);

        toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Color del icono del menú
        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.Chocolate));

        // Listener de navegación
        navigationView.setNavigationItemSelectedListener(this::onNavigationItemSelected);

        // Bloque para el nombre en el header
        View headerView = navigationView.getHeaderView(0);
        TextView nombreUsuario = headerView.findViewById(R.id.nav_username);

        // Recupera nombre y apellidos desde WorkerPrefs
        String nombre = workerPrefs.getString("nombre", "");
        String apellidos = workerPrefs.getString("apellidos", "");

        // Muestra ambos en el menú lateral
        nombreUsuario.setText(nombre + " " + apellidos);




        toggle.getDrawerArrowDrawable().setColor(getResources().getColor(R.color.Chocolate)); // Icono del menú

        navigationView.setNavigationItemSelectedListener(this::onNavigationItemSelected);


        // --- Vistas ---
        bindViews();
        readIntentData();                 // 1) Intenta con datos del Intent
        fallbackFromPreferencesIfNeeded(); // 2) Si faltan, rellena desde WorkerPrefs

        setupRoleSpinner();
        cargarFiliales(); // Carga filiales y actualizará selección cuando llegue la data

        // 3) Si ya hay datos básicos, prefill inmediato; si no, fetch por ID
        if (hasBasicData()) {
            prefillFields();
        } else if (workerId > 0) {
            fetchWorkerById(workerId);
        } else {
            showError("No hay datos suficientes para cargar el perfil.");
        }

        // El contenedor de spinners (rol/filial) debe ser visible para todos, pero editable solo si admin
        layoutAdmin.setVisibility(View.VISIBLE);
        applyPermissionsUI();

        // Acciones
        btGuardar.setOnClickListener(v -> onSave());
        btVolver.setOnClickListener(v -> finish());
    }

    // Navegación del Drawer
    private boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_worker_main) {
            intent = new Intent(this, WorkerMainActivity.class);

        } else if (id == R.id.nav_worker_profile) {
            // Ya estamos en perfil, no hace falta recargar
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;

        } else if (id == R.id.nav_worker_logout) {
            // Logout real: limpiar WorkerPrefs y volver a Login
            getSharedPreferences("WorkerPrefs", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;

        } else if (id == R.id.nav_manage_workers) {
            intent = new Intent(this, ManageWorkersActivity.class);

        } else if (id == R.id.nav_manage_filiales) {
            intent = new Intent(this, FilialesActivity.class);

        } else if (id == R.id.nav_manage_vehicles) {
            intent = new Intent(this, VehicleAdminActivity.class);

        } else if (id == R.id.nav_worker_reservations) {
            intent = new Intent(this, WorkerReservationsActivity.class);

        } else if (id == R.id.nav_inbox) {
            intent = new Intent(this, InboxActivity.class);
        }

        if (intent != null) {
            startActivity(intent);
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }


    // Referencias de vistas
    private void bindViews() {
        etNombre = findViewById(R.id.editTextnombre);
        etApellidos = findViewById(R.id.editTextapellidos);
        etEmail = findViewById(R.id.editTextemail);
        etPass = findViewById(R.id.editTextcontraseña);
        etDni = findViewById(R.id.editTextdni);
        spinnerRol = findViewById(R.id.spinnerRol);
        spinnerFilial = findViewById(R.id.spinnerFilial);
        btGuardar = findViewById(R.id.btmodificar);
        btVolver = findViewById(R.id.btvolver);
        tvError = findViewById(R.id.errorModify);
        layoutAdmin = findViewById(R.id.layoutAdmin);
    }

    // Lee extras del Intent (p.ej., cuando vienes de un listado)
    private void readIntentData() {
        Intent it = getIntent();
        workerId = it.getIntExtra("worker_id", 0);
        nombre = safe(it.getStringExtra("nombre"));
        apellidos = safe(it.getStringExtra("apellidos"));
        email = safe(it.getStringExtra("email"));
        dni = safe(it.getStringExtra("dni"));
        rolTrabajador = safe(it.getStringExtra("rol"));
        rolSolicitante = safe(it.getStringExtra("rol_solicitante"));
        if (it.hasExtra("id_filial")) {
            int tmp = it.getIntExtra("id_filial", -1);
            idFilialTrabajador = tmp > 0 ? tmp : null;
        }
    }

    // Si no vino nada por Intent, rellenar desde WorkerPrefs (sesión del logueado)
    private void fallbackFromPreferencesIfNeeded() {
        if (workerId > 0 && (!isEmpty(nombre) || !isEmpty(email))) return;

        int idPref = workerPrefs.getInt("workerID", 0);
        if (idPref > 0) {
            workerId = idPref;
            nombre = workerPrefs.getString("nombre", "");
            apellidos = workerPrefs.getString("apellidos", "");
            email = workerPrefs.getString("email", "");
            dni = workerPrefs.getString("dni", "");
            rolTrabajador = workerPrefs.getString("rol", "");
            // rolSolicitante = rol del logueado (aplica permisos)
            rolSolicitante = workerPrefs.getString("rol", "");
            int f = workerPrefs.getInt("id_filial", -1);
            idFilialTrabajador = f > 0 ? f : null;
        }
    }

    // ¿Hay datos suficientes para pre-rellenar sin ir al backend?
    private boolean hasBasicData() {
        return workerId > 0 && (!isEmpty(nombre) || !isEmpty(email));
    }

    // Pinta en los campos lo que tengamos en memoria
    private void prefillFields() {
        etNombre.setText(nombre);
        etApellidos.setText(apellidos);
        etEmail.setText(email);
        etDni.setText(dni);
        etPass.setText(PASS_PLACEHOLDER);
        tvError.setVisibility(View.GONE);
        updateSpinnerSelections();
    }

    // Rol: lista fija
    private void setupRoleSpinner() {
        String[] roles = {"administrador", "administrador_filial", "mecanico"};

        ArrayAdapter<String> rolAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item_white, // vista seleccionada
                roles
        );
        rolAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_white); // desplegable
        spinnerRol.setAdapter(rolAdapter);

        if (!isEmpty(rolTrabajador)) {
            int pos = java.util.Arrays.asList(roles).indexOf(rolTrabajador);
            if (pos >= 0) spinnerRol.setSelection(pos);
        }
    }

    // Filiales: GET /filiales/getFiliales.php
    private void cargarFiliales() {
        String url = WebService.RAIZ + WebService.GET_FILIALS;
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (!obj.optBoolean("success", false)) return;
                        JSONArray arr = obj.optJSONArray("filiales");
                        filialesList.clear();
                        filialesIds.clear();

                        // Posición 0: Sin filial (NULL)
                        filialesList.add("Sin filial");
                        filialesIds.add(null);

                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject f = arr.getJSONObject(i);
                            filialesList.add(f.optString("Nombre", "Filial"));
                            filialesIds.add(f.optInt("ID"));
                        }

                        ArrayAdapter<String> filialAdapter = new ArrayAdapter<>(
                                this,
                                R.layout.spinner_item_white, // vista seleccionada
                                filialesList
                        );
                        filialAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item_white); // desplegable
                        spinnerFilial.setAdapter(filialAdapter);

                        updateSpinnerSelections();

                        spinnerFilial.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                                Integer filialId = filialesIds.get(position);
                                if (filialId != null && filialId > 0) fetchFilialDetail(filialId);
                            }
                            @Override public void onNothingSelected(AdapterView<?> parent) {}
                        });
                    } catch (Exception ignored) {}
                },
                error -> {}
        );
        queue.add(req);
    }

    // Ajusta selección de spinners a los valores actuales
    @SuppressWarnings("unchecked")
    private void updateSpinnerSelections() {
        if (!isEmpty(rolTrabajador) && spinnerRol.getAdapter() != null) {
            int pos = ((ArrayAdapter<String>) spinnerRol.getAdapter()).getPosition(rolTrabajador);
            if (pos >= 0) spinnerRol.setSelection(pos);
        }
        if (spinnerFilial.getAdapter() != null) {
            if (idFilialTrabajador == null) {
                spinnerFilial.setSelection(0); // "Sin filial"
            } else {
                int index = filialesIds.indexOf(idFilialTrabajador);
                if (index >= 0) spinnerFilial.setSelection(index);
            }
        }
    }

    // Carga de un trabajador por ID si no tenemos datos (GET /trabajadores/getWorkerById.php)
    private void fetchWorkerById(int id) {
        String url = WebService.RAIZ + WebService.GET_WORKER_BY_ID + "?id=" + id;
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest req = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.optBoolean("success", false)) {
                            JSONObject w = obj.getJSONObject("worker");
                            nombre = w.optString("nombre", "");
                            apellidos = w.optString("apellidos", "");
                            email = w.optString("email", "");
                            dni = w.optString("dni", "");
                            rolTrabajador = w.optString("rol", "");
                            int fId = w.optInt("id_filial", -1);
                            idFilialTrabajador = fId > 0 ? fId : null;
                            prefillFields();
                        }
                    } catch (Exception ignored) {}
                }, error -> {});
        queue.add(req);
    }

    private void fetchFilialDetail(int filialId) {
        // Opcional: GET /filiales/getFilial.php?id=...
        // Útil si quieres mostrar info contextual de la filial seleccionada.
    }

    // Aplica permisos visuales según el rol del solicitante (logueado)
    private void applyPermissionsUI() {
        boolean editable = "administrador".equalsIgnoreCase(rolSolicitante);

        etNombre.setEnabled(editable);
        etApellidos.setEnabled(editable);
        etEmail.setEnabled(editable);
        etPass.setEnabled(editable);
        etDni.setEnabled(editable);
        spinnerRol.setEnabled(editable);
        spinnerFilial.setEnabled(editable);

        // Los spinners de rol/filial siempre visibles (según requisito), pero solo editables si admin
        layoutAdmin.setVisibility(View.VISIBLE);

        btGuardar.setVisibility(editable ? View.VISIBLE : View.GONE);
    }

    // Guardado: POST /trabajadores/updateWorker.php
    private void onSave() {
        tvError.setVisibility(View.GONE);
        if (!validateFields()) return;

        String url = WebService.RAIZ + WebService.UPDATE_WORKER;
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest req = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.optBoolean("success", false)) {
                            Toast.makeText(this, "Cambios guardados", Toast.LENGTH_SHORT).show();

                            // Si se está editando el propio perfil, refrescar WorkerPrefs
                            int loggedId = workerPrefs.getInt("workerID", -1);
                            if (loggedId == workerId) {
                                Integer idFilialSel = filialesIds.get(spinnerFilial.getSelectedItemPosition());
                                workerPrefs.edit()
                                        .putString("nombre", etNombre.getText().toString().trim())
                                        .putString("apellidos", etApellidos.getText().toString().trim())
                                        .putString("email", etEmail.getText().toString().trim())
                                        .putString("dni", etDni.getText().toString().trim())
                                        .putString("rol", spinnerRol.getSelectedItem().toString())
                                        .putInt("id_filial", idFilialSel != null ? idFilialSel : -1)
                                        .apply();
                            }

                            finish();
                        } else {
                            showError(obj.optString("message", "Error desconocido"));
                        }
                    } catch (Exception e) {
                        showError("Error al procesar la respuesta");
                    }
                },
                error -> showError("Error de conexión")
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(workerId));
                params.put("nombre", etNombre.getText().toString().trim());
                params.put("apellidos", etApellidos.getText().toString().trim());
                params.put("email", etEmail.getText().toString().trim());

                // Solo enviamos password si el usuario ha tecleado una nueva (no placeholders)
                String pass = etPass.getText().toString();
                if (!PASS_PLACEHOLDER.equals(pass)) {
                    params.put("password", pass);
                }

                params.put("dni", etDni.getText().toString().trim());
                params.put("rol", spinnerRol.getSelectedItem().toString());

                // id_filial: enviar vacío ("") si "Sin filial" → backend lo cambia a NULL
                Integer idFilialSel = filialesIds.get(spinnerFilial.getSelectedItemPosition());
                params.put("id_filial", idFilialSel != null ? String.valueOf(idFilialSel) : "");

                // Rol de quien solicita (logueado)
                // Si viene por Intent úsalo; si no, cárgalo de prefs por robustez
                String solicitante = !isEmpty(rolSolicitante) ? rolSolicitante : workerPrefs.getString("rol", "");
                params.put("rol_solicitante", solicitante);

                return params;
            }
        };

        req.setRetryPolicy(new DefaultRetryPolicy(10000, 1, 1f));
        queue.add(req);
    }

    // Validaciones mínimas obligatorias (puedes ampliar: formato email/DNI)
    private boolean validateFields() {
        if (isEmpty(etNombre.getText().toString()) ||
                isEmpty(etApellidos.getText().toString()) ||
                isEmpty(etEmail.getText().toString())) {
            showError("Nombre, apellidos y email son obligatorios");
            return false;
        }
        // Tip opcional:
        // if (!Patterns.EMAIL_ADDRESS.matcher(etEmail.getText().toString().trim()).matches()) { ... }
        return true;
    }

    private void showError(String msg) {
        tvError.setVisibility(View.VISIBLE);
        tvError.setText(msg);
    }

    private String safe(String val) {
        return val != null ? val : "";
    }

    // Sombra del TextUtils.isEmpty para strings simples
    private boolean isEmpty(String val) {
        return TextUtils.isEmpty(val);
    }
}
