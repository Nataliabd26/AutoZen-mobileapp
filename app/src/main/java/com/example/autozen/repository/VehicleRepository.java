package com.example.autozen.repository;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.model.Vehicle;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.*;

/**
 * Clase encargada de gestionar la obtención de vehículos desde el servidor.
 */
public class VehicleRepository {

    // URLs de archivos PHP en el backend
    private static final String URL_VEHICLES = "http://10.0.2.2/android/vehiculos/getVehicle.php";
    private static final String URL_RESERVADOS = "http://10.0.2.2/android/reservas/getReservations.php";
    private static final String URL_AVAILABLE_VEHICLES = "http://10.0.2.2/android/vehiculos/getAvailableVehicles.php";

    /**
     * Obtiene la lista completa de vehículos desde el backend
     * El backend devuelve un objeto JSON con esta estructura:
     * {
     *   "success": true,
     *   "count": 23,
     *   "vehiculos": [ { ... }, { ... } ]
     * }
     */
    public static void fetchVehicles(Context context, final VehiclesCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                URL_VEHICLES,
                null,
                response -> {
                    List<Vehicle> vehicles = new ArrayList<>();
                    try {
                        // Comprobamos que la respuesta es válida
                        if (response.has("success") && response.getBoolean("success")) {
                            JSONArray vehiculosArray = response.getJSONArray("vehiculos");

                            for (int i = 0; i < vehiculosArray.length(); i++) {
                                JSONObject obj = vehiculosArray.getJSONObject(i);
                                Vehicle v = convertirJsonAVehicle(obj);
                                vehicles.add(v);
                            }

                            callback.onSuccess(vehicles);
                        } else {
                            String msg = response.has("message") ? response.getString("message") : "Respuesta inválida";
                            callback.onError("Error en backend: " + msg);
                        }
                    } catch (JSONException e) {
                        callback.onError("Error al procesar JSON: " + e.getMessage());
                    }
                },
                error -> callback.onError("Error en la petición: " + error.getMessage())
        );

        queue.add(jsonObjectRequest);
    }

    /**
     * Obtiene los IDs de vehículos que están reservados (útil para filtrar en Android)
     * El backend devuelve un array JSON con objetos que contienen "VehiculoID".
     */
    public static void fetchReservedVehicleIds(Context context, final VehicleReservedCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);

        com.android.volley.toolbox.JsonArrayRequest jsonArrayRequest =
                new com.android.volley.toolbox.JsonArrayRequest(
                        Request.Method.GET,
                        URL_RESERVADOS,
                        null,
                        response -> {
                            List<Integer> reservadosIds = new ArrayList<>();
                            try {
                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject obj = response.getJSONObject(i);
                                    int vehiculoId = obj.getInt("VehiculoID");
                                    reservadosIds.add(vehiculoId);
                                }
                                callback.onSuccess(reservadosIds);
                            } catch (JSONException e) {
                                callback.onError("Error en reservas: " + e.getMessage());
                            }
                        },
                        error -> callback.onError("Error en reservas: " + error.getMessage())
                );

        queue.add(jsonArrayRequest);
    }

    /**
     * Obtiene vehículos disponibles entre dos fechas
     *
     * @param fechaInicio fecha de inicio (formato yyyy-MM-dd)
     * @param fechaFin    fecha de fin (formato yyyy-MM-dd)
     * @param callback    resultado con vehículos disponibles o error
     */
    public static void fetchAvailableVehicles(Context context,
                                              String fechaInicio,
                                              String fechaFin,
                                              final VehiclesCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, URL_AVAILABLE_VEHICLES,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        List<Vehicle> disponibles = new ArrayList<>();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Vehicle v = convertirJsonAVehicle(obj);
                            disponibles.add(v);
                        }

                        callback.onSuccess(disponibles);
                    } catch (JSONException e) {
                        callback.onError("Error al procesar JSON: " + e.getMessage());
                    }
                },
                error -> callback.onError("Error en disponibilidad: " + error.getMessage())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("FechaInicio", fechaInicio);
                params.put("FechaFin", fechaFin);
                return params;
            }
        };

        queue.add(stringRequest);
    }

    /**
     * Utilidad interna para convertir JSONObject en objeto Vehicle
     */
    private static Vehicle convertirJsonAVehicle(JSONObject obj) throws JSONException {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(obj.getInt("ID"));
        vehicle.setMarca(obj.getString("Marca"));
        vehicle.setModelo(obj.getString("Modelo"));
        vehicle.setAno(obj.getInt("Ano"));
        vehicle.setKilometros(obj.getInt("Kilometros"));
        vehicle.setPrecio(obj.getDouble("Precio"));
        vehicle.setCiudad(obj.getString("Ciudad"));
        vehicle.setPlazas(obj.getInt("Plazas"));
        vehicle.setTransmision(obj.getString("Transmision"));

        // Construcción segura de la ruta de imagen
        String ruta = obj.optString("imagenRuta", "car.png");
        vehicle.setImagenRuta(ruta.startsWith("http") ? ruta :
                "http://10.0.2.2/AutoZen/vehicles_images/" + ruta);

        return vehicle;
    }

    /**
     * Interfaz para manejar vehículos recibidos
     */
    public interface VehiclesCallback {
        void onSuccess(List<Vehicle> vehicles);
        void onError(String error);
    }

    /**
     * Interfaz para manejar IDs reservados
     */
    public interface VehicleReservedCallback {
        void onSuccess(List<Integer> reservadosIds);
        void onError(String error);
    }
}
