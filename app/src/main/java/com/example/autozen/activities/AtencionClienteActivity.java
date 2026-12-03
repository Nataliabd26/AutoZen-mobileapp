package com.example.autozen.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.autozen.activities.LoginActivity;
import com.example.autozen.activities.ContactAsesorActivity;
import com.example.myloginscreen.R;
import com.google.android.material.navigation.NavigationView;

public class AtencionClienteActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private TextView txtBienvenidaCliente;
    private Button btnVerEmails, btnRedactarCorreo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_atencion_cliente);

        // Inicializar vistas
        drawerLayout = findViewById(R.id.drawer_layout_cliente);
        navigationView = findViewById(R.id.nav_view_cliente);
        toolbar = findViewById(R.id.toolbar_cliente);
        txtBienvenidaCliente = findViewById(R.id.txtBienvenidaCliente);
        btnVerEmails = findViewById(R.id.btnVerEmails);
        btnRedactarCorreo = findViewById(R.id.btnRedactarCorreo);

        // Establecer Toolbar como ActionBar
        setSupportActionBar(toolbar);

        // Configurar Drawer toggle (hamburger)
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Configurar navegación lateral
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_main) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (id == R.id.nav_user) {
                startActivity(new Intent(this, UserProfileActivity.class));
            } else if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
            } else if (id == R.id.nav_reservations) {
                startActivity(new Intent(this, UserReservationsActivity.class));
            } else if (id == R.id.nav_customer_service) {
                startActivity(new Intent(this, AtencionClienteActivity.class));
            } else if (id == R.id.nav_logout) {
                SharedPreferences prefs = getSharedPreferences("ClientPrefs", MODE_PRIVATE);
                prefs.edit().clear().apply();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Acción: Ver emails recibidos del asesor
        btnVerEmails.setOnClickListener(v -> {
            startActivity(new Intent(this, BandejaClienteActivity.class));
        });

        // Acción: Redactar correo (pantalla actual de contacto)
        btnRedactarCorreo.setOnClickListener(v -> {
            startActivity(new Intent(this, ContactAsesorActivity.class));
        });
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
