package com.example.autozen.activities;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.adapters.ReservationAdapter;
import com.example.autozen.model.Reservation;
import com.example.autozen.repository.ReservationRepository;
import com.example.autozen.util.SessionManager; // ✅ Usamos SessionManager
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;
import androidx.appcompat.app.ActionBarDrawerToggle;

import java.util.List;

/**
 * 🗂️ Pantalla que muestra las reservas del usuario en formato lista.
 * Incluye Toolbar, menú lateral funcional y lógica de carga de reservas.
 * Ahora con diseño compacto y espaciado entre tarjetas.
 */
public class UserReservationsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewReservas;
    private TextView txtSinReservas;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_reservations);

        // Configurar Toolbar como ActionBar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enlazar DrawerLayout y NavigationView
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        // Activar botón hamburguesa
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Recuperar ID del usuario logueado desde SessionManager
        userId = SessionManager.getUserId(this); // SessionManager

        if (userId == -1) {
            Toast.makeText(this, "Usuario no identificado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Manejo de clics del menú lateral
        navigationView.setNavigationItemSelectedListener(menuItem -> {
            int id = menuItem.getItemId();

            if (id == R.id.nav_main) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (id == R.id.nav_user) {
                startActivity(new Intent(this, UserProfileActivity.class));
            } else if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
            } else if (id == R.id.nav_reservations) {
            } else if (id == R.id.nav_customer_service) {
                startActivity(new Intent(UserReservationsActivity.this, AtencionClienteActivity.class));
            } else if (id == R.id.nav_logout) {
                // Cerrar sesión limpiando SessionManager
                SessionManager.clearSession(this); // Logout unificado
                startActivity(new Intent(this, LoginActivity.class));
                finish(); // Evita que el usuario vuelva atrás
            }

            drawerLayout.closeDrawers(); // Cerrar menú tras selección
            return true;
        });

        //️ Mensaje que se muestra si no hay reservas
        txtSinReservas = findViewById(R.id.txtSinReservas);

        // Configurar RecyclerView con distribución vertical y espaciado entre tarjetas
        recyclerViewReservas = findViewById(R.id.recyclerUserReservations);
        recyclerViewReservas.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewReservas.addItemDecoration(new SpacingItemDecoration(dpToPx(8))); // Espacio entre cards

        // Cargar reservas del usuario desde el servidor
        cargarReservasUsuario();
    }

    /**
     * Lógica para obtener y mostrar las reservas del usuario desde el servidor.
     */
    private void cargarReservasUsuario() {
        ReservationRepository.fetchReservationsByUser(this, userId, new ReservationRepository.ReservationsCallback() {
            @Override
            public void onSuccess(List<Reservation> reservas) {
                if (reservas != null && !reservas.isEmpty()) {
                    ReservationAdapter adapter = new ReservationAdapter(UserReservationsActivity.this, reservas);
                    recyclerViewReservas.setAdapter(adapter);
                    txtSinReservas.setVisibility(View.GONE);
                } else {
                    txtSinReservas.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String error) {
                txtSinReservas.setVisibility(View.VISIBLE);

                new AlertDialog.Builder(UserReservationsActivity.this)
                        .setTitle("Error al cargar reservas")
                        .setMessage(error)
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .setPositiveButton("Reintentar", (dialog, which) -> {
                            cargarReservasUsuario(); // Vuelve a intentar la carga
                        })
                        .setNegativeButton("Ir al inicio", (dialog, which) -> {
                            Intent intent = new Intent(UserReservationsActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish(); // 🧹 Cierra esta actividad
                        })
                        .show();
            }
        });
    }

    /**
     * Clase interna para agregar espacio entre ítems del RecyclerView.
     */
    private static class SpacingItemDecoration extends RecyclerView.ItemDecoration {
        private final int spacePx;

        public SpacingItemDecoration(int spacePx) {
            this.spacePx = spacePx;
        }

        @Override
        public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                   @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
            outRect.set(spacePx, spacePx, spacePx, spacePx); // Margen uniforme
        }
    }

    /**
     * Convertir DP a PX según densidad del dispositivo.
     */
    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
