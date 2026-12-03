package com.example.autozen.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.app.Dialog;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.autozen.model.Reservation;
import com.example.autozen.model.Vehicle;
import com.example.autozen.repository.ReservationRepository;
import com.example.autozen.repository.VehicleRepository;
import com.example.myloginscreen.R;

import java.util.*;

/**
 * Fragmento que permite modificar una reserva existente.
 * Muestra un diálogo con campos editables, validación de disponibilidad y selección de vehículo.
 */
public class UpdateReservationFragment extends DialogFragment {

    // Datos de la reserva actual y callback para notificar cambios
    private Reservation reserva;
    private ReservationRepository.UpdateCallback callback;

    // Elementos visuales del diálogo
    private EditText etFechaInicio, etHoraInicio, etFechaFin, etHoraFin;
    private Spinner spinnerVehiculo;
    private Button btnConfirmar, btnCancelarReserva;

    // Lista de vehículos disponibles para el rango seleccionado
    private List<Vehicle> vehiculosDisponibles = new ArrayList<>();

    public void setCallback(ReservationRepository.UpdateCallback callback) {
        this.callback = callback;
    }

    public void setReserva(Reservation reserva) {
        this.reserva = reserva;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Context context = requireContext();
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_update_reservation, null);

        // Referencias visuales
        etFechaInicio = view.findViewById(R.id.etFechaInicio);
        etHoraInicio = view.findViewById(R.id.etHoraInicio);
        etFechaFin = view.findViewById(R.id.etFechaFin);
        etHoraFin = view.findViewById(R.id.etHoraFin);
        spinnerVehiculo = view.findViewById(R.id.spinnerVehiculo);
        btnConfirmar = view.findViewById(R.id.btnConfirmar);
        btnCancelarReserva = view.findViewById(R.id.btnCancelarReserva);

        // Paso 3: Mostrar mensaje y cerrar suavemente si la reserva ya ha finalizado
        if (reservaFinalizada()) {
            Toast.makeText(context, "Esta reserva ya ha finalizado y no puede modificarse ni cancelarse", Toast.LENGTH_LONG).show();
            new Handler(Looper.getMainLooper()).postDelayed(this::dismiss, 2000);
        }

        configurarCamposConReserva();

        etFechaInicio.setOnClickListener(v -> abrirSelectorFecha(context, etFechaInicio));
        etHoraInicio.setOnClickListener(v -> abrirSelectorHora(context, etHoraInicio));
        etFechaFin.setOnClickListener(v -> abrirSelectorFecha(context, etFechaFin));
        etHoraFin.setOnClickListener(v -> abrirSelectorHora(context, etHoraFin));

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                cargarVehiculosDisponibles(context);
            }
        };
        etFechaInicio.addTextChangedListener(watcher);
        etFechaFin.addTextChangedListener(watcher);

        cargarVehiculosDisponibles(context);

        btnConfirmar.setOnClickListener(v -> {
            // Validar que reserva y usuarioID no sean nulos
            if (reserva == null) {
                Toast.makeText(context, "Error: Reserva no disponible", Toast.LENGTH_SHORT).show();
                return;
            }

            String fechaInicio = etFechaInicio.getText().toString();
            String horaInicio = etHoraInicio.getText().toString() + ":00";
            String fechaFin = etFechaFin.getText().toString();
            String horaFin = etHoraFin.getText().toString() + ":00";

            if (vehiculosDisponibles.isEmpty()) {
                Toast.makeText(context, "No hay vehículos disponibles para esas fechas", Toast.LENGTH_SHORT).show();
                return;
            }

            int nuevoVehiculoID = vehiculosDisponibles.get(spinnerVehiculo.getSelectedItemPosition()).getId();

            ReservationRepository.updateReservation(context,
                    reserva.getId(), reserva.getUsuarioID(), nuevoVehiculoID,
                    fechaInicio, horaInicio, fechaFin, horaFin,
                    new ReservationRepository.UpdateCallback() {
                        @Override
                        public void onSuccess(Reservation actualizada) {
                            if (callback != null) callback.onSuccess(actualizada);
                            Toast.makeText(context, "Reserva actualizada correctamente", Toast.LENGTH_SHORT).show();
                            dismiss();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(context, "Error al actualizar: " + error, Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        btnCancelarReserva.setOnClickListener(v -> {
            if (reservaFinalizada()) {
                Toast.makeText(context, "No se puede cancelar una reserva ya finalizada", Toast.LENGTH_SHORT).show();
            } else {
                dismiss();
            }
        });

        builder.setView(view);
        return builder.create();
    }

    private void configurarCamposConReserva() {
        etFechaInicio.setText(reserva.getFechaInicio());
        etHoraInicio.setText(reserva.getHoraInicio().substring(0, 5));
        etFechaFin.setText(reserva.getFechaFin());
        etHoraFin.setText(reserva.getHoraFin().substring(0, 5));
    }

    private void abrirSelectorFecha(Context context, EditText campo) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(context, (view, year, month, day) ->
                campo.setText(String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void abrirSelectorHora(Context context, EditText campo) {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(context, (view, hour, minute) ->
                campo.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute)),
                c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void cargarVehiculosDisponibles(Context context) {
        String fechaInicio = etFechaInicio.getText().toString();
        String fechaFin = etFechaFin.getText().toString();

        if (fechaInicio.isEmpty() || fechaFin.isEmpty()) return;

        VehicleRepository.fetchAvailableVehicles(context, fechaInicio, fechaFin, new VehicleRepository.VehiclesCallback() {
            @Override
            public void onSuccess(List<Vehicle> disponibles) {
                boolean contieneVehiculoReservado = false;
                for (Vehicle v : disponibles) {
                    if (v.getId() == reserva.getVehiculoID()) {
                        contieneVehiculoReservado = true;
                        break;
                    }
                }

                if (!contieneVehiculoReservado) {
                    VehicleRepository.fetchVehicles(context, new VehicleRepository.VehiclesCallback() {
                        @Override
                        public void onSuccess(List<Vehicle> todos) {
                            for (Vehicle v : todos) {
                                if (v.getId() == reserva.getVehiculoID()) {
                                    disponibles.add(0, v);
                                    break;
                                }
                            }
                            actualizarSpinner(disponibles);
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(context, "Error al recuperar vehículo reservado", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    actualizarSpinner(disponibles);
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(context, "Error al cargar vehículos disponibles: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     *  Configura el spinner con los vehículos disponibles y selecciona el reservado.
     *  Paso 1 ya aplicado: uso de requireContext()
     */
    private void actualizarSpinner(List<Vehicle> disponibles) {
        vehiculosDisponibles = disponibles;

        List<String> nombres = new ArrayList<>();
        for (Vehicle v : disponibles) {
            nombres.add(v.getMarca() + " " + v.getModelo());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, nombres);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerVehiculo.setAdapter(adapter);

        for (int i = 0; i < disponibles.size(); i++) {
            if (disponibles.get(i).getId() == reserva.getVehiculoID()) {
                spinnerVehiculo.setSelection(i);
                break;
            }
        }
    }

    /**
     *  Verifica si la reserva ya ha finalizado comparando fecha y hora actuales.
     */
    private boolean reservaFinalizada() {
        Calendar ahora = Calendar.getInstance();
        Calendar fechaFinReserva = Calendar.getInstance();

        try {
            // Extrae partes de la fecha y hora de fin
            String[] partesFecha = reserva.getFechaFin().split("-");
            String[] partesHora = reserva.getHoraFin().split(":");

            // Configura el calendario con la fecha y hora de fin
            fechaFinReserva.set(Calendar.YEAR, Integer.parseInt(partesFecha[0]));
            fechaFinReserva.set(Calendar.MONTH, Integer.parseInt(partesFecha[1]) - 1); // Meses en Java van de 0 a 11
            fechaFinReserva.set(Calendar.DAY_OF_MONTH, Integer.parseInt(partesFecha[2]));
            fechaFinReserva.set(Calendar.HOUR_OF_DAY, Integer.parseInt(partesHora[0]));
            fechaFinReserva.set(Calendar.MINUTE, Integer.parseInt(partesHora[1]));

            // Compara con la hora actual
            return ahora.after(fechaFinReserva);
        } catch (Exception e) {
            // Si hay error en el formato, asumimos que no ha finalizado
            return false;
        }
    }
}
