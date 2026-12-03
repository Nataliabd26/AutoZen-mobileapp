package com.example.autozen.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.adapters.VehicleAdapter;
import com.example.autozen.model.Vehicle;
import com.example.autozen.repository.FavoriteRepository;
import com.example.autozen.repository.VehicleRepository;
import com.example.autozen.util.SessionManager;
import com.example.autozen.util.Util;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

/**
 * Pantalla principal de AutoZen: muestra vehículos disponibles,
 * permite explorar, navegar entre actividades y gestionar favoritos.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Button btnExplorar;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "onCreate iniciado");

        // Evita fallos gráficos en algunos dispositivos
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        );

        // Verificamos si hay sesión activa con SessionManager
        if (!SessionManager.isLoggedIn(this)) {
            // Si no hay sesión, redirige a Login
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        } else {
            // Si hay sesión iniciada, inicializa interfaz visual
            initializeUI();
        }

        Log.d(TAG, "onCreate completado");
    }

    /**
     * Permite recargar contenido si se reinicia la Activity desde otra parte del menú.
     */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Log.d(TAG, "onNewIntent activado");
        initializeUI();
    }
    /**
     * Permite recargar contenido si se reinicia la Activity desde otra parte del menú.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (recyclerView != null) {
            fetchVehiclesFromApi(recyclerView);
        }
    }

    /**
     * Configura la Toolbar superior, el Drawer lateral,
     * muestra nombre de usuario y carga lista de vehículos.
     */
    private void initializeUI() {
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setCheckedItem(R.id.nav_main); // Marca "Inicio" como activo

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Icono hamburguesa para abrir menú lateral
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Gestiona navegación del menú lateral
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_user) {
                startActivity(new Intent(this, UserProfileActivity.class));
            } else if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, UserReservationsActivity.class));
            } else if (id == R.id.nav_customer_service) {
                startActivity(new Intent(MainActivity.this, AtencionClienteActivity.class));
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

        // Muestra nombre de usuario en el header del menú
        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        setCredentialsIfExist(navUsername);

        // Botón para explorar vehículos con filtros
        btnExplorar = findViewById(R.id.btnExplorar);
        btnExplorar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, VehicleListActivity.class);
            startActivity(intent);
        });

        // Configura el RecyclerView principal
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Consulta todos los vehículos desde el servidor y sincroniza favoritos/reservas
        fetchVehiclesFromApi(recyclerView);
    }

    /**
     * Extrae y muestra el nombre completo del usuario si está guardado.
     */
    private void setCredentialsIfExist(TextView navUsername) {
        String nombre = SessionManager.getUserNombre(this);     // SessionManager
        String apellidos = SessionManager.getUserApellidos(this);
        navUsername.setText(!nombre.isEmpty() ? nombre + " " + apellidos : "Usuario");
    }

    /**
     * Realiza tres llamadas:
     * - Obtiene todos los vehículos disponibles.
     * - Consulta cuáles están reservados.
     * - Consulta cuáles son favoritos del usuario.
     * Luego actualiza el RecyclerView con esos datos sincronizados.
     */
    private void fetchVehiclesFromApi(RecyclerView recyclerView) {
        VehicleRepository.fetchVehicles(this, new VehicleRepository.VehiclesCallback() {
            @Override
            public void onSuccess(List<Vehicle> vehicles) {
                Log.d(TAG, "Vehículos recibidos: " + vehicles.size());

                int userId = SessionManager.getUserId(MainActivity.this); // SessionManager
                if (userId == -1) {
                    Log.e(TAG, "UsuarioID no encontrado");
                    return;
                }

                // Primero: obtener favoritos del usuario
                FavoriteRepository.fetchUserFavoriteIds(MainActivity.this, userId, new FavoriteRepository.FavoriteIdsCallback() {
                    @Override
                    public void onSuccess(List<Integer> favoritosIds) {
                        Log.d(TAG, "Favoritos recibidos: " + favoritosIds.size());

                        // Segundo: obtener vehículos reservados
                        VehicleRepository.fetchReservedVehicleIds(MainActivity.this, new VehicleRepository.VehicleReservedCallback() {
                            @Override
                            public void onSuccess(List<Integer> reservadosIds) {
                                Log.d(TAG, "Reservados recibidos: " + reservadosIds.size());

                                // Tercero: aplicar ambos estados a la lista de vehículos
                                for (Vehicle v : vehicles) {
                                    if (favoritosIds.contains(v.getId())) {
                                        v.setFavorito(true); // Esto garantiza el corazón relleno
                                        Log.d(TAG, "Vehículo favorito marcado: ID=" + v.getId());
                                    }
                                    if (reservadosIds.contains(v.getId())) {
                                        v.setReservado(true);
                                    }
                                }

                                // Finalmente: renderizar el adaptador
                                VehicleAdapter adapter = new VehicleAdapter(MainActivity.this, vehicles);
                                recyclerView.setAdapter(adapter);
                                adapter.notifyDataSetChanged(); // Forzamos refresco visual
                            }

                            @Override
                            public void onError(String error) {
                                Log.e(TAG, "Error reservas: " + error);
                                recyclerView.setAdapter(new VehicleAdapter(MainActivity.this, vehicles));
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        Log.e(TAG, "Error favoritos: " + error);
                        recyclerView.setAdapter(new VehicleAdapter(MainActivity.this, vehicles));
                    }
                });
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error al obtener vehículos: " + error);
            }
        });
    }
}
