package com.example.autozen.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Vehicle;
import com.example.autozen.util.SessionManager;
import com.example.myloginscreen.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Pantalla de método de pago.
 * Permite elegir entre:
 *  - Efectivo al recoger el vehículo (muestra resguardo y confirma la reserva)
 *  - Tarjeta débito/crédito (valida campos y confirma la reserva)
 *
 * Recibe por Intent:
 *  - UsuarioID, VehiculoID, FechaInicio, HoraInicio, FechaFin, HoraFin, PrecioTotal, Vehicle
 * Además muestra y valida datos personales del pagador.
 */
public class PaymentActivity extends AppCompatActivity {

    // Selección de método
    private RadioGroup rgMetodoPago;
    private RadioButton rbEfectivo, rbTarjeta;
    private LinearLayout layoutTarjeta;
    private Button btnConfirmarPago;

    // Campos tarjeta
    private EditText etNumeroTarjeta, etFechaVencimiento, etCVV, etTitular;

    // Datos personales del pagador
    private EditText etNombrePagador, etApellidosPagador, etDniPagador, etTelefonoPagador;

    // Resumen y vehículo
    private TextView txtResumenImporte, txtInfoVehiculo;
    private ImageView imgVehiculo;

    // Datos recibidos
    private int usuarioId;
    private int vehiculoId;
    private String fechaInicio, horaInicio, fechaFin, horaFin;
    private double precioTotal;
    private Vehicle vehicle;

    private final SimpleDateFormat sdfFecha = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.detail_toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Método de pago");
            }
            toolbar.setTitleTextColor(getResources().getColor(R.color.Chocolate));
        }

        // Referencias UI
        rgMetodoPago     = findViewById(R.id.rgMetodoPago);
        rbEfectivo       = findViewById(R.id.rbEfectivo);
        rbTarjeta        = findViewById(R.id.rbTarjeta);
        layoutTarjeta    = findViewById(R.id.layoutTarjeta);
        btnConfirmarPago = findViewById(R.id.btnConfirmarPago);

        etNumeroTarjeta    = findViewById(R.id.etNumeroTarjeta);
        etFechaVencimiento = findViewById(R.id.etFechaVencimiento);
        etCVV              = findViewById(R.id.etCVV);
        etTitular          = findViewById(R.id.etTitular);

        etNombrePagador    = findViewById(R.id.etNombrePagador);
        etApellidosPagador = findViewById(R.id.etApellidosPagador);
        etDniPagador       = findViewById(R.id.etDniPagador);
        etTelefonoPagador  = findViewById(R.id.etTelefonoPagador);

        txtResumenImporte = findViewById(R.id.txtResumenImporte);
        txtInfoVehiculo   = findViewById(R.id.txtInfoVehiculo);
        imgVehiculo       = findViewById(R.id.imgMiniaturaVehiculo);

        // Recuperar extras
        Intent i = getIntent();
        usuarioId   = i.getIntExtra("UsuarioID", -1);
        vehiculoId  = i.getIntExtra("VehiculoID", -1);
        fechaInicio = i.getStringExtra("FechaInicio");
        horaInicio  = i.getStringExtra("HoraInicio");
        fechaFin    = i.getStringExtra("FechaFin");
        horaFin     = i.getStringExtra("HoraFin");
        precioTotal = i.getDoubleExtra("PrecioTotal", 0.0);
        vehicle     = (Vehicle) i.getSerializableExtra("vehiculo");

        if (usuarioId == -1 || vehiculoId == -1 ||
                TextUtils.isEmpty(fechaInicio) || TextUtils.isEmpty(horaInicio) ||
                TextUtils.isEmpty(fechaFin) || TextUtils.isEmpty(horaFin)) {
            Toast.makeText(this, "Datos de reserva incompletos", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Mostrar resumen importe
        int dias = calcularDias(fechaInicio, fechaFin);
        txtResumenImporte.setText("Importe total: " +
                String.format(Locale.getDefault(), "%.2f", precioTotal) +
                " € (" + dias + " día/s)");

        // Mostrar vehículo
        if (vehicle != null) {
            String resumen = vehicle.getMarca() + " " + vehicle.getModelo() + " - " +
                    vehicle.getCiudad() + " - " + vehicle.getPrecio() + " €/día";
            txtInfoVehiculo.setText(resumen);

            Glide.with(this)
                    .load(vehicle.getImagenRuta())
                    .placeholder(R.drawable.car)
                    .error(R.drawable.car)
                    .into(imgVehiculo);
        }

        // Precargar datos personales desde SessionManager
        etNombrePagador.setText(SessionManager.getUserNombre(this));
        etApellidosPagador.setText(SessionManager.getUserApellidos(this));
        etDniPagador.setText(SessionManager.getUserDni(this));
        // Teléfono no se guarda en sesión, se deja vacío

        // Mostrar/ocultar tarjeta
        rgMetodoPago.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbTarjeta) {
                layoutTarjeta.setVisibility(View.VISIBLE);
            } else {
                layoutTarjeta.setVisibility(View.GONE);
            }
        });

        // Confirmar pago
        btnConfirmarPago.setOnClickListener(v -> {
            if (rbEfectivo.isChecked()) {
                mostrarResguardoYConfirmar();
            } else if (rbTarjeta.isChecked()) {
                if (validarTarjeta()) {
                    enviarReserva("TARJETA");
                }
            } else {
                Toast.makeText(this, "Seleccione un método de pago", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarResguardoYConfirmar() {
        int dias = calcularDias(fechaInicio, fechaFin);
        String resumen = "Resguardo de pago en efectivo\n\n" +
                "Vehículo: " + (vehicle != null ? (vehicle.getMarca() + " " + vehicle.getModelo()) : ("ID " + vehiculoId)) + "\n" +
                "Fecha inicio: " + fechaInicio + " " + horaInicio + "\n" +
                "Fecha fin: " + fechaFin + " " + horaFin + "\n" +
                "Días: " + dias + "\n" +
                "Importe a abonar: " + String.format(Locale.getDefault(), "%.2f", precioTotal) + " €";

        new AlertDialog.Builder(this)
                .setTitle("Resguardo")
                .setMessage(resumen)
                .setPositiveButton("Aceptar y confirmar", (dialog, which) -> enviarReserva("EFECTIVO"))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private boolean validarTarjeta() {
        String numero  = etNumeroTarjeta.getText().toString().trim();
        String fecha   = etFechaVencimiento.getText().toString().trim();
        String cvv     = etCVV.getText().toString().trim();
        String titular = etTitular.getText().toString().trim();

        String nombrePagador    = etNombrePagador.getText().toString().trim();
        String apellidosPagador = etApellidosPagador.getText().toString().trim();
        String dniPagador       = etDniPagador.getText().toString().trim();
        String telefonoPagador  = etTelefonoPagador.getText().toString().trim();

        if (!numero.matches("^\\d{16}$")) {
            etNumeroTarjeta.setError("Número inválido (16 dígitos)");
            etNumeroTarjeta.requestFocus();
            return false;
        }
        if (!fecha.matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
            etFechaVencimiento.setError("Formato inválido (MM/YY)");
            etFechaVencimiento.requestFocus();
            return false;
        }
        if (!cvv.matches("^\\d{3}$")) {
            etCVV.setError("CVV inválido (3 dígitos)");
            etCVV.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(titular) || !titular.matches("^[A-Za-zÁÉÍÓÚÑáéíóúñ]+\\s+[A-Za-zÁÉÍÓÚÑáéíóúñ]+$")) {
            etTitular.setError("Titular (Nombre y Apellido)");
            etTitular.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(nombrePagador)) {
            etNombrePagador.setError("Nombre requerido");
            etNombrePagador.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(apellidosPagador)) {
            etApellidosPagador.setError("Apellidos requeridos");
            etApellidosPagador.requestFocus();
            return false;
        }
        if (!dniPagador.matches("^[0-9]{8}[A-Za-z]$")) {
            etDniPagador.setError("DNI inválido (8 números + letra)");
            etDniPagador.requestFocus();
            return false;
        }
        if (!telefonoPagador.matches("^[0-9]{9}$")) {
            etTelefonoPagador.setError("Teléfono inválido (9 dígitos)");
            etTelefonoPagador.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Envía la reserva al backend con el método de pago seleccionado.
     * Tras confirmar, redirige a MainActivity limpiando la pila.
     */
    private void enviarReserva(String metodoPago) {
        btnConfirmarPago.setEnabled(false);

        String url = WebService.RAIZ + WebService.ADD_RESERVATION;
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    btnConfirmarPago.setEnabled(true);
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.optBoolean("success", false)) {
                            Toast.makeText(this, "✅ Reserva confirmada", Toast.LENGTH_SHORT).show();

                            // Redirigir a la pantalla principal
                            Intent intent = new Intent(PaymentActivity.this, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();

                        } else if (obj.has("error")) {
                            Toast.makeText(this, "❌ " + obj.getString("error"), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "⚠️ Respuesta inesperada del servidor", Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "⚠️ Respuesta inesperada: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    btnConfirmarPago.setEnabled(true);
                    Toast.makeText(this, "❌ Error de conexión: " + error.toString(), Toast.LENGTH_LONG).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("UsuarioID", String.valueOf(usuarioId));
                p.put("VehiculoID", String.valueOf(vehiculoId));
                p.put("FechaInicio", fechaInicio);
                p.put("HoraInicio", horaInicio);
                p.put("FechaFin", fechaFin);
                p.put("HoraFin", horaFin);
                p.put("MetodoPago", metodoPago); // "EFECTIVO" o "TARJETA"
                p.put("ImporteTotal", String.valueOf(precioTotal));

                // Datos del pagador
                p.put("NombrePagador", etNombrePagador.getText().toString().trim());
                p.put("ApellidosPagador", etApellidosPagador.getText().toString().trim());
                p.put("DniPagador", etDniPagador.getText().toString().trim());
                p.put("TelefonoPagador", etTelefonoPagador.getText().toString().trim());

                return p;
            }

            @Override
            public String getBodyContentType() {
                return "application/x-www-form-urlencoded; charset=UTF-8";
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(
                10_000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        queue.add(request);
    }

    /**
     * Calcula días completos entre dos fechas (yyyy-MM-dd). Si hay error, devuelve 1.
     */
    private int calcularDias(String fInicio, String fFin) {
        try {
            Calendar cIni = Calendar.getInstance();
            cIni.setTime(sdfFecha.parse(fInicio));

            Calendar cFin = Calendar.getInstance();
            cFin.setTime(sdfFecha.parse(fFin));

            // Normalizar a medianoche para cálculo
            for (Calendar c : new Calendar[]{cIni, cFin}) {
                c.set(Calendar.HOUR_OF_DAY, 0);
                c.set(Calendar.MINUTE, 0);
                c.set(Calendar.SECOND, 0);
                c.set(Calendar.MILLISECOND, 0);
            }

            long diffMs = cFin.getTimeInMillis() - cIni.getTimeInMillis();
            int dias = (int) Math.ceil(diffMs / (1000.0 * 60 * 60 * 24));
            return Math.max(dias, 1);
        } catch (Exception e) {
            return 1;
        }
    }

    /**
     * Soporte para la flecha de la toolbar.
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
