package com.example.autozen.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.adapters.VehicleAdapter;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Vehicle;
import com.example.autozen.util.SessionManager;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla que muestra los vehículos marcados como favoritos por el usuario logueado.
 * Integra menú lateral, Toolbar y adaptador de vehículos.
 */
public class FavoritesActivity extends AppCompatActivity {

    private static final String TAG = "FavoritesActivity";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private RecyclerView recyclerViewFavoritos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Log.d(TAG, "FavoritesActivity iniciada");

        // Mejora gráfica para dispositivos específicos
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        );

        // Verificamos sesión con SessionManager
        if (!SessionManager.isLoggedIn(this)) {
            // Redirige al login si no hay sesión activa
            startActivity(new Intent(FavoritesActivity.this, LoginActivity.class));
            finish();
        } else {
            initializeUI();
        }
    }

    /**
     * Configura Toolbar, menú lateral, título de usuario y carga favoritos.
     */
    private void initializeUI() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setCheckedItem(R.id.nav_favorites); // Marca "Favoritos" como activo

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Icono hamburguesa para desplegar menú lateral
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Navegación entre actividades desde el menú lateral
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_user) {
                startActivity(new Intent(this, UserProfileActivity.class));
            } else if (id == R.id.nav_favorites) {
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, UserReservationsActivity.class));
            } else if (id == R.id.nav_customer_service) {
                startActivity(new Intent(FavoritesActivity.this, AtencionClienteActivity.class));
            } else if (id == R.id.nav_main) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            } else if (id == R.id.nav_logout) {
                SessionManager.clearSession(this); // Logout unificado
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Muestra nombre completo del usuario en el encabezado del menú
        View header = navigationView.getHeaderView(0);
        TextView navUsername = header.findViewById(R.id.nav_username);
        String nombre = SessionManager.getUserNombre(this);
        String apellidos = SessionManager.getUserApellidos(this);
        navUsername.setText((nombre + " " + apellidos).trim());

        // Configura el RecyclerView para mostrar vehículos favoritos
        recyclerViewFavoritos = findViewById(R.id.recyclerFavoritos);
        recyclerViewFavoritos.setLayoutManager(new LinearLayoutManager(this));

        int userId = SessionManager.getUserId(this);
        if (userId != -1) {
            fetchFavoriteVehicles(userId);
        } else {
            Log.e(TAG, "No se encontró ID de usuario en sesión");
        }
    }

    /**
     * Consulta los vehículos favoritos del usuario desde el servidor,
     * construye los objetos Vehicle y asigna el adaptador al RecyclerView.
     */
    private void fetchFavoriteVehicles(int usuarioID) {
        String url = WebService.RAIZ + WebService.GET_FAVORITES + "?UsuarioID=" + usuarioID;
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        if (response.has("success") && response.getBoolean("success")) {
                            List<Vehicle> favoritos = new ArrayList<>();

                            if (response.has("favoritos")) {
                                JSONArray favoritosArray = response.getJSONArray("favoritos");

                                for (int i = 0; i < favoritosArray.length(); i++) {
                                    JSONObject obj = favoritosArray.getJSONObject(i);

                                    Vehicle v = new Vehicle();
                                    v.setId(obj.getInt("ID"));
                                    v.setMarca(obj.getString("Marca"));
                                    v.setModelo(obj.getString("Modelo"));
                                    v.setAno(obj.getInt("Ano"));
                                    v.setKilometros(obj.getInt("Kilometros"));
                                    v.setPrecio(obj.getDouble("Precio"));
                                    v.setCiudad(obj.getString("Ciudad"));
                                    v.setPlazas(obj.getInt("Plazas"));
                                    v.setTransmision(obj.getString("Transmision"));

                                    // Construcción segura de la ruta de imagen
                                    String ruta = obj.optString("imagenRuta", "car.png");
                                    v.setImagenRuta(ruta.startsWith("http") ? ruta :
                                            "http://10.0.2.2/AutoZen/vehicles_images/" + ruta);

                                    v.setFavorito(true);
                                    favoritos.add(v);
                                }
                            }

                            VehicleAdapter adapter = new VehicleAdapter(this, favoritos);
                            recyclerViewFavoritos.setAdapter(adapter);

                        } else {
                            String msg = response.has("message") ? response.getString("message") : "Error desconocido";
                            Log.e(TAG, "Error en favoritos: " + msg);
                            recyclerViewFavoritos.setAdapter(new VehicleAdapter(this, new ArrayList<>()));
                        }

                    } catch (JSONException e) {
                        Log.e(TAG, "Error al parsear favoritos JSON", e);
                    }
                },
                error -> Log.e(TAG, "Error en la petición de favoritos", error)
        );

        queue.add(request);
    }
}
