package com.example.autozen.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.autozen.model.Vehicle;
import com.example.autozen.util.SessionManager; // ✅ Usamos SessionManager
import com.example.myloginscreen.R;

/**
 * Pantalla de detalle de un vehículo.
 * Muestra la información completa y permite iniciar el proceso de reserva.
 */
public class VehicleDetailActivity extends AppCompatActivity {

    // Vistas para mostrar los datos del vehículo
    private ImageView imgVehiculo;
    private TextView txtMarcaModelo, txtCiudad, txtPrecio, txtKilometros, txtPlazas, txtAno, txtTransmision;
    private Button btnReservar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_detail); // Cargamos el layout con Toolbar

        // Configuramos Toolbar con flecha de retroceso
        Toolbar toolbar = findViewById(R.id.detail_toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitleTextColor(getResources().getColor(R.color.white)); // Color del título

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Muestra flecha
            getSupportActionBar().setTitle("Filtrar Vehículos");   // Título personalizado
        }

        // Asignamos vistas por ID desde el layout
        imgVehiculo = findViewById(R.id.imgVehiculo);
        txtMarcaModelo = findViewById(R.id.txtMarcaModelo);
        txtCiudad = findViewById(R.id.txtCiudad);
        txtPrecio = findViewById(R.id.txtPrecio);
        txtKilometros = findViewById(R.id.txtKilometros);
        txtPlazas = findViewById(R.id.txtPlazas);
        txtAno = findViewById(R.id.txtAno);
        txtTransmision = findViewById(R.id.txtTransmision);
        btnReservar = findViewById(R.id.btnReservar);

        // Recuperamos el vehículo pasado por Intent
        Vehicle vehicle = (Vehicle) getIntent().getSerializableExtra("vehiculo");

        // Comprobamos que el vehículo no sea nulo antes de usarlo
        if (vehicle != null) {
            txtMarcaModelo.setText(vehicle.getMarca() + " " + vehicle.getModelo());
            txtCiudad.setText("Ciudad: " + vehicle.getCiudad());
            txtPrecio.setText("Precio: " + vehicle.getPrecio() + " €/día");
            txtKilometros.setText("Kilómetros: " + vehicle.getKilometros() + " km");
            txtPlazas.setText("Plazas: " + vehicle.getPlazas());
            txtAno.setText("Año: " + vehicle.getAno());
            txtTransmision.setText("Transmisión: " + vehicle.getTransmision());

            // Cargamos la imagen del vehículo desde la URL usando Glide
            Glide.with(this)
                    .load(vehicle.getImagenRuta())
                    .placeholder(R.drawable.car)
                    .error(R.drawable.car)
                    .into(imgVehiculo);
        }

        // Acción del botón "Reservar"
        btnReservar.setOnClickListener(v -> {
            // Verificamos sesión antes de reservar
            if (!SessionManager.isLoggedIn(this)) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            // Creamos Intent para abrir ReservationActivity
            Intent intent = new Intent(this, ReservationActivity.class);

            // Le pasamos el vehículo seleccionado a través del Intent
            intent.putExtra("vehiculo", vehicle);

            // Lanzamos ReservationActivity
            startActivity(intent);

            // Aplicamos animación de entrada/salida personalizada
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    // Este método permite volver a la actividad anterior al pulsar la flecha del Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Cierra esta pantalla y vuelve a la anterior (MainActivity)
        return true;
    }
}
