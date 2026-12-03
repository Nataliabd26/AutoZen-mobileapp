package com.example.autozen.activities.admin;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.example.autozen.activities.LoginActivity;
import com.example.autozen.activities.WorkerMainActivity;
import com.example.autozen.activities.WorkerProfileActivity;
import com.example.autozen.activities.filial.WorkerReservationsActivity;
import com.example.autozen.adapters.VehicleAdminAdapter;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Vehicle;
import com.example.autozen.util.VolleyMultipartRequest;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VehicleAdminActivity extends AppCompatActivity {

    // UI principal
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;

    // Lista y búsqueda
    private RecyclerView recyclerViewVehicles;
    private VehicleAdminAdapter adapter;
    private TextView txtNoResults;
    private EditText searchBar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;

    // Sesión
    private SharedPreferences prefs;
    private String rol;

    // Datos
    private final List<Vehicle> vehicleList = new ArrayList<>();
    private final List<Vehicle> fullList = new ArrayList<>();

    // Red
    private RequestQueue requestQueue;

    // Imagen
    private Uri selectedImageUri;
    private ImageView imgPreviewGlobal; // referencia global para actualizar vista previa
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_admin);

        // Verificar sesión
        prefs = getSharedPreferences("WorkerPrefs", Context.MODE_PRIVATE);
        if (prefs.getInt("workerID", -1) == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        rol = prefs.getString("rol", "");

        requestQueue = com.android.volley.toolbox.Volley.newRequestQueue(this);

        // Inicializar selector de imágenes
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            selectedImageUri = uri;
                            if (imgPreviewGlobal != null) {
                                imgPreviewGlobal.setImageURI(selectedImageUri);
                            }
                        }
                    }
                }
        );

        initializeUI();
        initializeRecyclerAndSearch();
        fetchVehicles();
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

        navigationView.setCheckedItem(R.id.nav_manage_vehicles);

        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        navUsername.setText(prefs.getString("nombre", "") + " " + prefs.getString("apellidos", ""));

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_worker_profile) {
                startActivity(new Intent(this, WorkerProfileActivity.class));
            } else if (id == R.id.nav_worker_main) {
                startActivity(new Intent(this, WorkerMainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
            } else if (id == R.id.nav_manage_workers) {
                startActivity(new Intent(this, ManageWorkersActivity.class));
            } else if (id == R.id.nav_manage_filiales) {
                startActivity(new Intent(this, FilialesActivity.class));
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

        if ("mecanico".equalsIgnoreCase(rol)) {
            // Ejemplo: ocultar todo menos perfil, reservas y logout
            menu.findItem(R.id.nav_worker_main).setVisible(false);
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(false);
            // Dejar visibles: perfil, reservas, logout
        }
    }

    private void initializeRecyclerAndSearch() {
        swipeRefreshLayout = findViewById(R.id.swipeRefreshVehicles);
        progressBar = findViewById(R.id.progressBarVehicles);
        recyclerViewVehicles = findViewById(R.id.recyclerViewVehicles);
        txtNoResults = findViewById(R.id.txtNoResults);
        searchBar = findViewById(R.id.searchVehicleText);

        recyclerViewVehicles.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VehicleAdminAdapter(vehicleList, new VehicleAdminAdapter.OnVehicleActionListener() {
            @Override public void onEdit(Vehicle vehicle) {
                mostrarDialogoEditarVehiculo(vehicle);
            }
            @Override public void onDelete(Vehicle vehicle) {
                mostrarDialogoEliminarVehiculo(vehicle);
            }
        });
        recyclerViewVehicles.setAdapter(adapter);

        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                filter(s.toString());
            }
        });

        //Control de visibilidad del botón según el rol
        View btnAddVehicle = findViewById(R.id.btnAddVehicle);
        if ("administrador".equalsIgnoreCase(rol)) {
            btnAddVehicle.setVisibility(View.VISIBLE);
            btnAddVehicle.setOnClickListener(v -> mostrarDialogoAgregarVehiculo());
        } else {
            btnAddVehicle.setVisibility(View.GONE);
        }

        swipeRefreshLayout.setOnRefreshListener(this::fetchVehicles);
    }

    private void fetchVehicles() {
        if (!swipeRefreshLayout.isRefreshing()) progressBar.setVisibility(View.VISIBLE);

        String url = WebService.RAIZ + WebService.GET_CARS;
        if ("administrador_filial".equalsIgnoreCase(rol)) {
            int idFilial = prefs.getInt("id_filial", -1);
            if (idFilial > 0) {
                url += "?id_filial=" + idFilial;
            }
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    fullList.clear();
                    try {
                        if (response.optBoolean("success")) {
                            JSONArray arr = response.getJSONArray("vehiculos");
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject obj = arr.getJSONObject(i);
                                Vehicle v = new Vehicle(
                                        obj.getInt("ID"),
                                        obj.getString("Marca"),
                                        obj.getString("Modelo"),
                                        obj.optInt("Ano"),
                                        obj.optInt("Kilometros"),
                                        obj.optDouble("Precio"),
                                        obj.getString("Ciudad"),
                                        obj.optInt("Plazas"),
                                        obj.getString("Transmision"),
                                        obj.getString("imagenRuta")
                                );
                                fullList.add(v);
                            }
                            vehicleList.clear();
                            vehicleList.addAll(fullList);
                            adapter.filterList(new ArrayList<>(fullList));
                            filter(searchBar.getText().toString());
                        } else {
                            Toast.makeText(this, response.optString("message"), Toast.LENGTH_SHORT).show();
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
        requestQueue.add(request);
    }

    /**
     * Filtra la lista de vehículos por cualquier campo relevante.
     */
    private void filter(String text) {
        String q = text.trim().toLowerCase();
        if (q.isEmpty()) {
            adapter.filterList(new ArrayList<>(fullList));
            txtNoResults.setVisibility(fullList.isEmpty() ? View.VISIBLE : View.GONE);
            return;
        }
        List<Vehicle> filtered = new ArrayList<>();
        for (Vehicle v : fullList) {
            if ((v.getMarca() != null && v.getMarca().toLowerCase().contains(q)) ||
                    (v.getModelo() != null && v.getModelo().toLowerCase().contains(q)) ||
                    String.valueOf(v.getAno()).contains(q) ||
                    String.valueOf(v.getKilometros()).contains(q) ||
                    (v.getCiudad() != null && v.getCiudad().toLowerCase().contains(q)) ||
                    String.valueOf(v.getPrecio()).toLowerCase().contains(q) ||
                    String.valueOf(v.getPlazas()).contains(q) ||
                    (v.getTransmision() != null && v.getTransmision().toLowerCase().contains(q))) {
                filtered.add(v);
            }
        }
        txtNoResults.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.filterList(filtered);
    }

    /**
     * Convierte un InputStream en un array de bytes (compatible con minSdk 26).
     */
    private byte[] getBytesFromInputStream(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[4096];
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return buffer.toByteArray();
    }


    /**
     * Diálogo para agregar vehículo con selección de imagen.
     */
    private void mostrarDialogoAgregarVehiculo() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_vehicle, null);

        EditText etMarca       = dialogView.findViewById(R.id.etMarca);
        EditText etModelo      = dialogView.findViewById(R.id.etModelo);
        EditText etAno         = dialogView.findViewById(R.id.etAno);
        EditText etKilometros  = dialogView.findViewById(R.id.etKilometros);
        EditText etPrecio      = dialogView.findViewById(R.id.etPrecio);
        EditText etCiudad      = dialogView.findViewById(R.id.etCiudad);
        EditText etPlazas      = dialogView.findViewById(R.id.etPlazas);
        EditText etTransmision = dialogView.findViewById(R.id.etTransmision);
        Button btnSelectImage  = dialogView.findViewById(R.id.btnSelectImage);
        ImageView imgPreview   = dialogView.findViewById(R.id.imgPreview);

        imgPreviewGlobal = imgPreview;
        selectedImageUri = null; // Reiniciamos para la nueva adición

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        TextView titulo = new TextView(this);
        titulo.setText("Agregar Vehículo");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        // 1. Creamos el diálogo (pasando 'null' en el botón positivo)
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setView(dialogView)
                .setPositiveButton("Guardar", null) // Tomamos control manual
                .setNegativeButton("Cancelar", null)
                .create();

        // 2. Mostramos el diálogo
        dialog.show();

        // 3. Sobrescribimos el Listener del botón positivo
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String marca = etMarca.getText().toString().trim();
            String modelo = etModelo.getText().toString().trim();
            String ano = etAno.getText().toString().trim();
            String kilometros = etKilometros.getText().toString().trim();
            String precio = etPrecio.getText().toString().trim();
            String ciudad = etCiudad.getText().toString().trim();
            String plazas = etPlazas.getText().toString().trim();
            String transmision = etTransmision.getText().toString().trim();

            // Validación de campos de texto/número
            if (!validarCamposVehiculo(marca, modelo, ano, kilometros, precio, ciudad, plazas, transmision)) {
                return; // Falla la validación, el diálogo permanece abierto
            }

            // Validación de la imagen (obligatoria al agregar)
            if (selectedImageUri == null) {
                Toast.makeText(this, "Debe seleccionar una imagen para el vehículo.", Toast.LENGTH_LONG).show();
                return; // Falla la validación, el diálogo permanece abierto
            }

            // Si todas las validaciones son exitosas:
            agregarVehiculoEnBackend(marca, modelo, ano, kilometros, precio, ciudad, plazas, transmision);
            dialog.dismiss(); // Cerramos el diálogo manualmente
        });
    }

    /**
     * Llama a addVehicleWithImage.php enviando datos + imagen seleccionada desde la galería.
     * Valida la imagen, envía todo en formato multipart/form-data y procesa la respuesta JSON.
     */
    private void agregarVehiculoEnBackend(String marca, String modelo, String ano, String kilometros,
                                          String precio, String ciudad, String plazas, String transmision) {

        // URL del endpoint PHP que maneja la inserción con imagen
        String url = WebService.RAIZ + "/android/vehiculos/addVehicleWithImage.php";

        // 1) Parámetros de texto que se enviarán en la petición
        Map<String, String> params = new HashMap<>();
        params.put("marca", marca);
        params.put("modelo", modelo);
        params.put("ano", ano);
        params.put("kilometros", kilometros);
        params.put("precio", precio);
        params.put("ciudad", ciudad);
        params.put("plazas", plazas);
        params.put("transmision", transmision);

        // 2) Datos binarios (imagen) que se enviarán en la petición
        Map<String, VolleyMultipartRequest.DataPart> imageData = new HashMap<>();
        if (selectedImageUri != null) {
            try (InputStream is = getContentResolver().openInputStream(selectedImageUri)) {
                // Convertimos la imagen seleccionada a byte[]
                byte[] imageBytes = getBytesFromInputStream(is);
                // Generamos un nombre único para el archivo
                String fileName = "vehiculo_" + System.currentTimeMillis() + ".jpg";
                // Añadimos la imagen al mapa de datos binarios
                imageData.put("imagen", new VolleyMultipartRequest.DataPart(fileName, imageBytes, "image/jpeg"));
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al leer la imagen", Toast.LENGTH_SHORT).show();
                return; // Cancelamos si no se pudo leer la imagen
            }
        }

        // 3) Creamos la petición Multipart
        VolleyMultipartRequest request = new VolleyMultipartRequest(
                Request.Method.POST,
                url,
                response -> {
                    try {
                        // Convertimos la respuesta en String y luego a JSON
                        String jsonStr = new String(response.data, java.nio.charset.StandardCharsets.UTF_8);
                        org.json.JSONObject json = new org.json.JSONObject(jsonStr);

                        // Si el servidor devuelve success=true
                        if (json.optBoolean("success")) {
                            Toast.makeText(this, json.optString("message", "Vehículo añadido correctamente"), Toast.LENGTH_SHORT).show();
                            fetchVehicles(); // Recargamos la lista
                        } else {
                            // Si success=false, mostramos el mensaje de error del servidor
                            Toast.makeText(this, "Error: " + json.optString("message"), Toast.LENGTH_LONG).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error procesando la respuesta del servidor", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                return params; // Parámetros de texto
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                return imageData; // Datos binarios (imagen)
            }
        };

        // 4) Añadimos la petición a la cola de Volley para ejecutarla
        requestQueue.add(request);
    }

    /**
     * Diálogo para editar vehículo con opción de cambiar imagen.
     */
    private void mostrarDialogoEditarVehiculo(Vehicle vehicle) {
        // Si el rol es asesor, no permitimos abrir el diálogo
        if ("asesor".equalsIgnoreCase(rol)) {
            Toast.makeText(this, "No tienes permisos para editar vehículos", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_vehicle, null);

        EditText etMarca       = dialogView.findViewById(R.id.etMarca);
        EditText etModelo      = dialogView.findViewById(R.id.etModelo);
        EditText etAno         = dialogView.findViewById(R.id.etAno);
        EditText etKilometros  = dialogView.findViewById(R.id.etKilometros);
        EditText etPrecio      = dialogView.findViewById(R.id.etPrecio);
        EditText etCiudad      = dialogView.findViewById(R.id.etCiudad);
        EditText etPlazas      = dialogView.findViewById(R.id.etPlazas);
        EditText etTransmision = dialogView.findViewById(R.id.etTransmision);
        Button btnSelectImage  = dialogView.findViewById(R.id.btnSelectImage);
        ImageView imgPreview   = dialogView.findViewById(R.id.imgPreview);

        imgPreviewGlobal = imgPreview;
        selectedImageUri = null;

        etMarca.setText(vehicle.getMarca());
        etModelo.setText(vehicle.getModelo());
        etAno.setText(String.valueOf(vehicle.getAno()));
        etKilometros.setText(String.valueOf(vehicle.getKilometros()));
        etPrecio.setText(String.valueOf(vehicle.getPrecio()));
        etCiudad.setText(vehicle.getCiudad());
        etPlazas.setText(String.valueOf(vehicle.getPlazas()));
        etTransmision.setText(vehicle.getTransmision());

        Glide.with(this)
                .load(vehicle.getImagenRuta())
                .placeholder(R.drawable.car)
                .into(imgPreview);

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        TextView titulo = new TextView(this);
        titulo.setText("Editar Vehículo");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        // 1. Crear el diálogo sin Listener en el botón positivo
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setView(dialogView)
                .setPositiveButton("Guardar cambios", null) // Se pasa 'null' para control manual
                .setNegativeButton("Cancelar", null)
                .create();

        // 2. Mostrar el diálogo
        dialog.show();

        // 3. Sobrescribir el Listener del botón positivo
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String marca = etMarca.getText().toString().trim();
            String modelo = etModelo.getText().toString().trim();
            String ano = etAno.getText().toString().trim();
            String kilometros = etKilometros.getText().toString().trim();
            String precio = etPrecio.getText().toString().trim();
            String ciudad = etCiudad.getText().toString().trim();
            String plazas = etPlazas.getText().toString().trim();
            String transmision = etTransmision.getText().toString().trim();

            // Validación (Se usa la versión estricta de la función)
            if (!validarCamposVehiculo(marca, modelo, ano, kilometros, precio, ciudad, plazas, transmision)) {
                // Si la validación falla, el código retorna y el diálogo permanece abierto.
                return;
            }

            // Si la validación es exitosa:
            actualizarVehiculoEnBackend(vehicle.getId(), marca, modelo, ano, kilometros, precio, ciudad, plazas, transmision);
            dialog.dismiss(); // Cierra el diálogo manualmente
        });
    }

    /**
     * Llama a editVehicleWithImage.php enviando datos + imagen opcional.
     */
    private void actualizarVehiculoEnBackend(int id, String marca, String modelo, String ano, String kilometros,
                                             String precio, String ciudad, String plazas, String transmision) {

        String url = WebService.RAIZ + "/android/vehiculos/editVehicleWithImage.php";

        Map<String, String> params = new HashMap<>();
        params.put("id", String.valueOf(id));
        params.put("marca", marca);
        params.put("modelo", modelo);
        params.put("ano", ano);
        params.put("kilometros", kilometros);
        params.put("precio", precio);
        params.put("ciudad", ciudad);
        params.put("plazas", plazas);
        params.put("transmision", transmision);
        params.put("rol_solicitante", rol);
        params.put("id_filial_solicitante", String.valueOf(prefs.getInt("id_filial", -1)));

        Map<String, VolleyMultipartRequest.DataPart> imageData = new HashMap<>();
        if (selectedImageUri != null) {
            try (InputStream is = getContentResolver().openInputStream(selectedImageUri)) {
                byte[] imageBytes = getBytesFromInputStream(is);
                String fileName = "vehiculo_" + System.currentTimeMillis() + ".jpg";
                imageData.put("imagen", new VolleyMultipartRequest.DataPart(fileName, imageBytes, "image/jpeg"));
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al leer la imagen", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        VolleyMultipartRequest request = new VolleyMultipartRequest(
                Request.Method.POST,
                url,
                response -> {
                    Toast.makeText(this, "Vehículo actualizado correctamente", Toast.LENGTH_SHORT).show();
                    fetchVehicles();
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                return imageData;
            }
        };

        requestQueue.add(request);
    }

    /**
     * Diálogo de confirmación para eliminar un vehículo.
     */
    private void mostrarDialogoEliminarVehiculo(Vehicle vehicle) {
        // Bloqueo total para asesores
        if ("asesor".equalsIgnoreCase(rol)) {
            Toast.makeText(this, "No tienes permisos para eliminar vehículos", Toast.LENGTH_SHORT).show();
            return;
        }

        TextView titulo = new TextView(this);
        titulo.setText("Eliminar Vehículo");
        titulo.setPadding(40, 40, 40, 20);
        titulo.setTextSize(20);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setTextColor(Color.parseColor("#391b19"));

        new AlertDialog.Builder(this)
                .setCustomTitle(titulo)
                .setMessage("¿Estás seguro que deseas eliminar el vehículo seleccionado?")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarVehiculoEnBackend(vehicle.getId()))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Llama a deleteVehicle.php (GET en tu backend actual).
     */
    private void eliminarVehiculoEnBackend(int id) {
        String url = WebService.RAIZ + WebService.DELETE_CAR;

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    Toast.makeText(this, "Vehículo eliminado correctamente", Toast.LENGTH_SHORT).show();
                    fetchVehicles();
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id));
                params.put("rol_solicitante", rol);
                params.put("id_filial_solicitante", String.valueOf(prefs.getInt("id_filial", -1)));
                return params;
            }
        };

        requestQueue.add(request);
    }

    /**
     * Validación de campos básicos del vehículo con comprobación de formato estricto.
     */
    private boolean validarCamposVehiculo(String marca, String modelo, String ano, String kilometros,
                                          String precio, String ciudad, String plazas, String transmision) {

        // 1. Validaciones de Obligatoriedad
        if (marca.isEmpty() || modelo.isEmpty() || ano.isEmpty() || kilometros.isEmpty() ||
                precio.isEmpty() || ciudad.isEmpty() || plazas.isEmpty() || transmision.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios.", Toast.LENGTH_LONG).show();
            return false;
        }

        // 2. Validaciones de Formato Específico (usando Regex)

        // Marca y Modelo: Debe contener al menos una letra, permite números y espacios (Ej: Ford F-150).
        // Evita que sean solo números o símbolos.
        if (!marca.matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ]+.*")) {
            Toast.makeText(this, "Marca debe contener letras.", Toast.LENGTH_LONG).show();
            return false;
        }
        if (!modelo.matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ]+.*")) {
            Toast.makeText(this, "Modelo debe contener letras.", Toast.LENGTH_LONG).show();
            return false;
        }

        // Año: Exactamente 4 dígitos numéricos y con valor razonable.
        if (!ano.matches("^\\d{4}$")) {
            Toast.makeText(this, "Año debe ser un número de 4 dígitos (Ej: 2024).", Toast.LENGTH_LONG).show();
            return false;
        }
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        if (Integer.parseInt(ano) > currentYear || Integer.parseInt(ano) < 1900) {
            Toast.makeText(this, "El año no es un valor válido.", Toast.LENGTH_LONG).show();
            return false;
        }

        // Kilómetros: Solo números enteros no negativos.
        if (!kilometros.matches("^\\d+$")) {
            Toast.makeText(this, "Kilómetros inválidos. Solo se permiten números enteros.", Toast.LENGTH_LONG).show();
            return false;
        }

        // Precio: Formato decimal o entero.
        if (!precio.matches("^\\d+(\\.\\d{1,2})?$")) {
            Toast.makeText(this, "Precio inválido. Use formato numérico con punto decimal (Ej: 45 o 45.50).", Toast.LENGTH_LONG).show();
            return false;
        }
        if (Double.parseDouble(precio) <= 0) {
            Toast.makeText(this, "El precio por día debe ser mayor a 0.", Toast.LENGTH_LONG).show();
            return false;
        }

        // Ciudad y Transmisión: Solo letras y espacios.
        if (!ciudad.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            Toast.makeText(this, "Ciudad solo debe contener letras y espacios.", Toast.LENGTH_LONG).show();
            return false;
        }
        if (!transmision.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            Toast.makeText(this, "Transmisión solo debe contener letras y espacios (Ej: Manual, Automática).", Toast.LENGTH_LONG).show();
            return false;
        }

        // Plazas: Solo números enteros mayores a 0.
        if (!plazas.matches("^[1-9]\\d*$")) {
            Toast.makeText(this, "Plazas debe ser un número entero mayor a 0.", Toast.LENGTH_LONG).show();
            return false;
        }

        return true;
    }
}
