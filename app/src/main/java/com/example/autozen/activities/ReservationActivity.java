package com.example.autozen.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.autozen.model.Vehicle;
import com.example.autozen.util.SessionManager;
import com.example.myloginscreen.R;

import java.util.Calendar;

/**
 * Actividad para realizar una reserva de vehículo.
 * - Valida fechas y horas (no permite pasadas ni horas anteriores en el mismo día).
 * - Calcula días y precio total.
 * - Lanza PaymentActivity pasando todos los datos de la reserva y el objeto Vehicle.
 *
 * Flujo:
 *   Detalle vehículo -> ReservationActivity -> (Confirmar) -> PaymentActivity -> (Método de pago) -> Backend
 */
public class ReservationActivity extends AppCompatActivity {

    // Campos de fecha y hora
    private EditText etFechaInicio, etHoraInicio, etFechaFin, etHoraFin;

    // Botón principal
    private Button btnConfirmarReserva;

    // Datos del contexto
    private Vehicle vehicle;      // Objeto serializable recibido desde la pantalla de detalle
    private int usuarioId;        // ID del usuario autenticado

    // UI resumen
    private TextView txtInfoVehiculo;
    private ImageView imgMiniaturaVehiculo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        // 1) Recuperar ID del usuario desde SessionManager
        usuarioId = SessionManager.getUserId(this);

        if (usuarioId == -1) {
            Toast.makeText(this, "Usuario no identificado", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 2) Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.detail_toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitleTextColor(getResources().getColor(R.color.white));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reservar Vehículo");
        }

        // 3) Referencias UI
        etFechaInicio = findViewById(R.id.etFechaInicio);
        etHoraInicio  = findViewById(R.id.etHoraInicio);
        etFechaFin    = findViewById(R.id.etFechaFin);
        etHoraFin     = findViewById(R.id.etHoraFin);
        btnConfirmarReserva  = findViewById(R.id.btnConfirmarReserva);
        txtInfoVehiculo      = findViewById(R.id.txtInfoVehiculo);
        imgMiniaturaVehiculo = findViewById(R.id.imgMiniaturaVehiculo);

        // 4) Obtener el objeto Vehicle desde el Intent
        vehicle = (Vehicle) getIntent().getSerializableExtra("vehiculo");
        if (vehicle != null) {
            String resumen = vehicle.getMarca() + " " + vehicle.getModelo() + " - " +
                    vehicle.getCiudad() + " - " + vehicle.getPrecio() + " €/día";
            txtInfoVehiculo.setText(resumen);

            Glide.with(this)
                    .load(vehicle.getImagenRuta())
                    .placeholder(R.drawable.car)
                    .error(R.drawable.car)
                    .into(imgMiniaturaVehiculo);
        } else {
            Toast.makeText(this, "No se pudo cargar el vehículo seleccionado", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 5) Selector de fecha inicio (mínimo hoy)
        etFechaInicio.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> etFechaInicio.setText(
                            year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", day)
                    ),
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            );
            dp.getDatePicker().setMinDate(System.currentTimeMillis());
            dp.show();
        });

        // 6) Selector de fecha fin (mínimo hoy)
        etFechaFin.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> etFechaFin.setText(
                            year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", day)
                    ),
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            );
            dp.getDatePicker().setMinDate(System.currentTimeMillis());
            dp.show();
        });

        // 7) Selector de hora inicio
        etHoraInicio.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(
                    this,
                    (view, hour, minute) -> etHoraInicio.setText(String.format("%02d:%02d", hour, minute)),
                    c.get(Calendar.HOUR_OF_DAY),
                    c.get(Calendar.MINUTE),
                    true
            ).show();
        });

        // 8) Selector de hora fin
        etHoraFin.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(
                    this,
                    (view, hour, minute) -> etHoraFin.setText(String.format("%02d:%02d", hour, minute)),
                    c.get(Calendar.HOUR_OF_DAY),
                    c.get(Calendar.MINUTE),
                    true
            ).show();
        });

        // 9) Confirmar reserva: valida, calcula y lanza PaymentActivity con el Vehicle incluido
        btnConfirmarReserva.setOnClickListener(v -> {
            String fIni = etFechaInicio.getText().toString().trim();
            String hIni = etHoraInicio.getText().toString().trim();
            String fFin = etFechaFin.getText().toString().trim();
            String hFin = etHoraFin.getText().toString().trim();

            if (TextUtils.isEmpty(fIni) || TextUtils.isEmpty(hIni) ||
                    TextUtils.isEmpty(fFin) || TextUtils.isEmpty(hFin)) {
                Toast.makeText(this, "Completa fechas y horas para continuar", Toast.LENGTH_LONG).show();
                return;
            }

            Calendar ahora  = Calendar.getInstance();
            Calendar inicio = Calendar.getInstance();
            Calendar fin    = Calendar.getInstance();

            try {
                String[] fIniParts = fIni.split("-");
                String[] hIniParts = hIni.split(":");
                inicio.set(
                        Integer.parseInt(fIniParts[0]),
                        Integer.parseInt(fIniParts[1]) - 1,
                        Integer.parseInt(fIniParts[2]),
                        Integer.parseInt(hIniParts[0]),
                        Integer.parseInt(hIniParts[1])
                );

                String[] fFinParts = fFin.split("-");
                String[] hFinParts = hFin.split(":");
                fin.set(
                        Integer.parseInt(fFinParts[0]),
                        Integer.parseInt(fFinParts[1]) - 1,
                        Integer.parseInt(fFinParts[2]),
                        Integer.parseInt(hFinParts[0]),
                        Integer.parseInt(hFinParts[1])
                );
            } catch (Exception e) {
                Toast.makeText(this, "Formato de fecha/hora inválido", Toast.LENGTH_LONG).show();
                return;
            }

            // Validación: no permitir fecha/hora pasada
            if (inicio.before(ahora)) {
                Toast.makeText(this, "No puede seleccionar fecha/hora pasada", Toast.LENGTH_LONG).show();
                return;
            }

            // Validación extra: si la fecha de inicio es hoy, la hora debe ser >= hora actual
            Calendar hoy = Calendar.getInstance();
            if (inicio.get(Calendar.YEAR) == hoy.get(Calendar.YEAR) &&
                    inicio.get(Calendar.DAY_OF_YEAR) == hoy.get(Calendar.DAY_OF_YEAR)) {
                if (inicio.before(hoy)) {
                    Toast.makeText(this, "No puede seleccionar una hora anterior a la actual en el mismo día", Toast.LENGTH_LONG).show();
                    return;
                }
            }

            // Validación: fin debe ser posterior a inicio
            if (!fin.after(inicio)) {
                Toast.makeText(this, "La fecha/hora de fin debe ser posterior a la de inicio", Toast.LENGTH_LONG).show();
                return;
            }

            // Calcular número de días (mínimo 1)
            long diffMs = fin.getTimeInMillis() - inicio.getTimeInMillis();
            int dias = (int) Math.ceil(diffMs / (1000.0 * 60 * 60 * 24));
            dias = Math.max(dias, 1);

            // Calcular precio total
            double precioTotal = dias * vehicle.getPrecio();

            // Lanzar PaymentActivity con todos los datos
            Intent intent = new Intent(ReservationActivity.this, PaymentActivity.class);
            intent.putExtra("UsuarioID", usuarioId);
            intent.putExtra("VehiculoID", vehicle.getId());
            intent.putExtra("FechaInicio", fIni);
            intent.putExtra("HoraInicio", hIni);
            intent.putExtra("FechaFin", fFin);
            intent.putExtra("HoraFin", hFin);
            intent.putExtra("PrecioTotal", precioTotal);
            intent.putExtra("vehiculo", vehicle); // Serializable. Objeto completo para mostrar imagen y resumen
            startActivity(intent);
        });
    }

    /**
     * Soporte para la flecha de la toolbar (volver atrás con animación).
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        return true;
    }
}
