package com.example.autozen.repository;

import static com.example.autozen.controllers.WebService.UPDATE_RESERVATIONS;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.model.Reservation;
import com.example.autozen.controllers.WebService;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio encargado de obtener, cancelar y modificar reservas del usuario desde el servidor.
 * Utiliza la librería Volley para realizar peticiones HTTP y convertir la respuesta en objetos Reservation.
 */
public class ReservationRepository {

    /* -----------------------------------------------
       1. CONSULTAR RESERVAS DE UN USUARIO
       ----------------------------------------------- */
    public interface ReservationsCallback {
        void onSuccess(List<Reservation> reservas);
        void onError(String error);
    }

    public static void fetchReservationsByUser(Context context, int usuarioID, ReservationsCallback callback) {
        String url = WebService.RAIZ + WebService.GET_USER_RESERVATIONS;

        Log.d("Reservas", "URL: " + url);
        Log.d("Reservas", "UsuarioID enviado: " + usuarioID);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        Log.d("Reservas", "Respuesta cruda: " + response);

                        // Manejo de errores en formato JSON
                        if (response.trim().startsWith("{")) {
                            JSONObject errorObj = new JSONObject(response);
                            if (errorObj.has("error")) {
                                callback.onError(errorObj.getString("error"));
                                return;
                            }
                        }

                        // Parseo de reservas en formato JSONArray
                        List<Reservation> lista = new ArrayList<>();
                        JSONArray jsonArray = new JSONArray(response);

                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);

                            Reservation r = new Reservation(
                                    obj.getInt("ID"),
                                    obj.getInt("UsuarioID"),
                                    null, // nombre
                                    null, // apellidos
                                    null, // email
                                    null, // teléfono
                                    obj.getString("FechaInicio"),
                                    obj.getString("HoraInicio"),
                                    obj.getString("FechaFin"),
                                    obj.getString("HoraFin"),
                                    obj.getInt("VehiculoID"),
                                    obj.getString("MarcaModelo"),
                                    obj.optString("ImagenUrl", "")
                            );

                            lista.add(r);
                        }

                        callback.onSuccess(lista);

                    } catch (Exception e) {
                        Log.e("Reservas", "Error de parsing: " + e.getMessage());
                        callback.onError("Error de parsing: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("Reservas", "Error Volley: " + error.toString());
                    // Paso 5: No redirigir, solo informar del error
                    callback.onError("Error de conexión: " + error.toString());
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("UsuarioID", String.valueOf(usuarioID));
                return params;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }

    /* -----------------------------------------------
        2. CANCELAR UNA RESERVA EXISTENTE
       ----------------------------------------------- */
    public interface DeleteCallback {
        void onSuccess();
        void onError(String error);
    }

    public static void deleteReservation(Context context, int reservaID, DeleteCallback callback) {
        String url = WebService.RAIZ + WebService.DELETE_RESERVATION + "?id=" + reservaID;

        Log.d("Reservas", "Solicitud de eliminación: " + url);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.has("success")) {
                            callback.onSuccess();
                        } else if (obj.has("error")) {
                            callback.onError(obj.getString("error"));
                        } else {
                            callback.onError("Respuesta inesperada del servidor");
                        }
                    } catch (Exception e) {
                        callback.onError("Error al procesar respuesta: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("Reservas", "Error Volley al eliminar: " + error.toString());
                    callback.onError("Error de conexión: " + error.toString());
                });

        Volley.newRequestQueue(context).add(request);
    }

    /* -----------------------------------------------
        3. MODIFICAR UNA RESERVA EXISTENTE
       ----------------------------------------------- */
    public interface UpdateCallback {
        void onSuccess(Reservation actualizada);
        void onError(String error);
    }

    public static void updateReservation(Context context,
                                         int reservaID,
                                         int usuarioID,
                                         int vehiculoID,
                                         String fechaInicio,
                                         String horaInicio,
                                         String fechaFin,
                                         String horaFin,
                                         UpdateCallback callback) {

        String url = WebService.RAIZ + WebService.UPDATE_RESERVATIONS;

        Log.d("Reservas", "Solicitud de modificación a: " + url);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("Reservas", "Respuesta modificación: " + response);

                    try {
                        JSONObject obj = new JSONObject(response);

                        if (obj.has("success") && obj.getBoolean("success")) {
                            JSONObject r = obj.getJSONObject("reserva");

                            Reservation actualizada = new Reservation(
                                    Integer.parseInt(r.getString("ReservaID")),
                                    usuarioID,
                                    null, // nombre
                                    null, // apellidos
                                    null, // email
                                    null, // teléfono
                                    r.getString("FechaInicio"),
                                    r.getString("HoraInicio"),
                                    r.getString("FechaFin"),
                                    r.getString("HoraFin"),
                                    Integer.parseInt(r.getString("VehiculoID")),
                                    "Vehículo actualizado",
                                    ""
                            );

                            callback.onSuccess(actualizada);
                        } else if (obj.has("error")) {
                            callback.onError(obj.getString("error"));
                        } else {
                            callback.onError("Respuesta inesperada del servidor");
                        }
                    } catch (Exception e) {
                        callback.onError("Error de parsing: " + e.getMessage());
                    }
                },
                error -> {
                    Log.e("Reservas", "Error Volley al modificar: " + error.toString());
                    callback.onError("Error de conexión: " + error.toString());
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("ReservaID", String.valueOf(reservaID));
                params.put("UsuarioID", String.valueOf(usuarioID));
                params.put("VehiculoID", String.valueOf(vehiculoID));
                params.put("FechaInicio", fechaInicio);
                params.put("HoraInicio", horaInicio);
                params.put("FechaFin", fechaFin);
                params.put("HoraFin", horaFin);
                return params;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }
}
