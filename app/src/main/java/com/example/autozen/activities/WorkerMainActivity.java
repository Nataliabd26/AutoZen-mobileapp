package com.example.autozen.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.autozen.activities.admin.FilialesActivity;
import com.example.autozen.activities.admin.ManageWorkersActivity;
import com.example.autozen.activities.admin.VehicleAdminActivity;
import com.example.autozen.activities.filial.WorkerReservationsActivity;
import com.example.autozen.activities.asesor.InboxActivity; // Nueva clase para asesor
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

public class WorkerMainActivity extends AppCompatActivity {

    // UI principal
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView txtBienvenida;

    // Botones del panel central
    private Button btnGestionTrabajadores;
    private Button btnGestionFiliales;
    private Button btnGestionVehiculos;
    private Button btnReservas;
    private Button btnTaller;

    // Sesión del trabajador
    private SharedPreferences prefs;
    private String rol;
    private String nombre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_main);

        // Acelera rendering (opcional)
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        );

        // Carga preferencias de sesión
        prefs = getSharedPreferences("WorkerPrefs", Context.MODE_PRIVATE);

        // Si no hay sesión, vuelve al Login
        int workerId = prefs.getInt("workerID", -1);
        if (workerId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Datos básicos
        rol = prefs.getString("rol", "");
        nombre = prefs.getString("nombre", "");

        // 🚀 Redirección directa si es asesor
        if ("asesor".equals(rol)) {
            Intent intent = new Intent(this, InboxActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        initializeUI();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        initializeUI();
    }

    /**
     * Inicializa vistas, toolbar, drawer y listeners
     */
    private void initializeUI() {
        // Referencias del layout
        drawerLayout = findViewById(R.id.drawer_layout_worker);
        navigationView = findViewById(R.id.nav_view_worker);
        toolbar = findViewById(R.id.toolbar_worker);

        setSupportActionBar(toolbar);

        // Toggle del Drawer
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Marcar pantalla principal activa
        navigationView.setCheckedItem(R.id.nav_worker_main);

        // Header del NavigationView: nombre trabajador
        View headerView = navigationView.getHeaderView(0);
        TextView navUsername = headerView.findViewById(R.id.nav_username);
        setWorkerNameHeader(navUsername);

        // Botones del panel central
        txtBienvenida = findViewById(R.id.txtBienvenida);
        txtBienvenida.setText("Panel de trabajadores — " + (nombre == null ? "" : nombre));

        btnGestionTrabajadores = findViewById(R.id.btnGestionTrabajadores);
        btnGestionFiliales = findViewById(R.id.btnGestionFiliales);
        btnGestionVehiculos = findViewById(R.id.btnGestionVehiculos);
        btnReservas = findViewById(R.id.btnReservas);

        // Visibilidad según rol
        configureCenterButtonsByRole(rol);

        // Abrir Activities según botón
        btnGestionTrabajadores.setOnClickListener(v ->
                startActivity(new Intent(this, ManageWorkersActivity.class))
        );
        btnGestionFiliales.setOnClickListener(v ->
                startActivity(new Intent(this, FilialesActivity.class))
        );
        btnGestionVehiculos.setOnClickListener(v ->
                startActivity(new Intent(this, VehicleAdminActivity.class))
        );
        btnReservas.setOnClickListener(v ->
                startActivity(new Intent(this, WorkerReservationsActivity.class))
        );

        // Listener del menú lateral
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

        // Ajustar visibilidad del menú lateral según rol
        configureDrawerMenuByRole(rol);
    }

    /**
     * Coloca el nombre del trabajador en el header del NavigationView
     */
    private void setWorkerNameHeader(TextView navUsername) {
        String nombre = prefs.getString("nombre", "");
        String apellidos = prefs.getString("apellidos", "");
        navUsername.setText(!nombre.isEmpty() ? nombre + " " + apellidos : "Trabajador");
    }

    /**
     * Configura los botones centrales según el rol del trabajador
     */
    private void configureCenterButtonsByRole(String rol) {
        if ("administrador".equals(rol)) {
            setVisible(btnGestionTrabajadores, true);
            setVisible(btnGestionFiliales, true);
            setVisible(btnGestionVehiculos, true);
            setVisible(btnReservas, true);
            setVisible(btnTaller, true);

        } else if ("administrador_filial".equals(rol)) {
            setVisible(btnGestionTrabajadores, false);
            setVisible(btnGestionFiliales, false);
            setVisible(btnGestionVehiculos, true);
            setVisible(btnReservas, true);
            setVisible(btnTaller, true);

        } else if ("asesor".equals(rol)) {
            setVisible(btnGestionTrabajadores, false);
            setVisible(btnGestionFiliales, false);
            setVisible(btnGestionVehiculos, false);
            setVisible(btnReservas, false);
            setVisible(btnTaller, false);

        } else {
            setVisible(btnGestionTrabajadores, false);
            setVisible(btnGestionFiliales, false);
            setVisible(btnGestionVehiculos, false);
            setVisible(btnReservas, false);
            setVisible(btnTaller, false);
        }
    }

    /**
     * Configura la visibilidad de las opciones del NavigationView según rol
     */
    private void configureDrawerMenuByRole(String rol) {
        Menu menu = navigationView.getMenu();

        if ("administrador".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(true);
            menu.findItem(R.id.nav_manage_filiales).setVisible(true);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(true);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);
            menu.findItem(R.id.nav_inbox).setVisible(false);

        } else if ("administrador_filial".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(true);
            menu.findItem(R.id.nav_worker_reservations).setVisible(true);
            menu.findItem(R.id.nav_inbox).setVisible(false);

        } else if ("asesor".equals(rol)) {
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(false);
            menu.findItem(R.id.nav_worker_reservations).setVisible(false);
            menu.findItem(R.id.nav_inbox).setVisible(true);

        } else {
            menu.findItem(R.id.nav_manage_workers).setVisible(false);
            menu.findItem(R.id.nav_manage_filiales).setVisible(false);
            menu.findItem(R.id.nav_manage_vehicles).setVisible(false);
            menu.findItem(R.id.nav_worker_reservations).setVisible(false);
            menu.findItem(R.id.nav_inbox).setVisible(false);
        }
    }

    /**
     * Muestra u oculta una vista
     */
    private void setVisible(View view, boolean visible) {
        if (view != null) {
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }
}
