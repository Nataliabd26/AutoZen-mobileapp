package com.example.autozen.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.adapters.VehicleAdapter;
import com.example.autozen.model.Vehicle;
import com.example.autozen.repository.VehicleRepository;
import com.example.myloginscreen.R;

import java.util.ArrayList;
import java.util.List;

public class VehicleListActivity extends AppCompatActivity {

    // Vistas para entrada de texto y precios
    private EditText searchText, minPrice, maxPrice;
    private Button btnFiltrar;
    private RecyclerView recyclerView;
    private VehicleAdapter adapter;
    private List<Vehicle> allVehicles = new ArrayList<>(); // Lista original completa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_list); // Asociamos layout XML

        // Configuramos Toolbar con flecha de retroceso
        Toolbar toolbar = findViewById(R.id.list_toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitleTextColor(getResources().getColor(R.color.violeta)); // Color del título

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Muestra flecha
            getSupportActionBar().setTitle("Filtrar Vehículos");   // Título personalizado
        }

        // Asignamos referencias visuales
        searchText = findViewById(R.id.searchText);
        minPrice = findViewById(R.id.minPrice);
        maxPrice = findViewById(R.id.maxPrice);
        btnFiltrar = findViewById(R.id.btnFiltrar);
        recyclerView = findViewById(R.id.recyclerViewFiltrado);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Cargamos lista completa desde el servidor
        VehicleRepository.fetchVehicles(this, new VehicleRepository.VehiclesCallback() {
            @Override
            public void onSuccess(List<Vehicle> vehicles) {
                allVehicles = vehicles;
                adapter = new VehicleAdapter(VehicleListActivity.this, vehicles);
                recyclerView.setAdapter(adapter);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(VehicleListActivity.this, "Error al cargar vehículos", Toast.LENGTH_SHORT).show();
            }
        });

        // Acción del botón de filtrado
        btnFiltrar.setOnClickListener(v -> aplicarFiltro());
    }

    // Filtrado de vehículos por marca/modelo y precios
    private void aplicarFiltro() {
        String query = searchText.getText().toString().toLowerCase();
        String min = minPrice.getText().toString();
        String max = maxPrice.getText().toString();

        double minVal = min.isEmpty() ? 0 : Double.parseDouble(min);
        double maxVal = max.isEmpty() ? Double.MAX_VALUE : Double.parseDouble(max);

        List<Vehicle> filtrados = new ArrayList<>();
        for (Vehicle v : allVehicles) {
            boolean coincideTexto = (v.getMarca() + " " + v.getModelo()).toLowerCase().contains(query);
            boolean dentroPrecio = v.getPrecio() >= minVal && v.getPrecio() <= maxVal;

            if (coincideTexto && dentroPrecio) {
                filtrados.add(v);
            }
        }

        adapter = new VehicleAdapter(this, filtrados);
        recyclerView.setAdapter(adapter);
    }

    // Método para volver atrás con la flecha del Toolbar
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Cierra esta Activity y regresa a MainActivity
        return true;
    }
}
