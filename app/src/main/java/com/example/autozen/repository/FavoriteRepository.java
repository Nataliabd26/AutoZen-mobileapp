package com.example.autozen.repository;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.controllers.WebService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio que gestiona operaciones con la tabla de favoritos en el servidor.
 * Utiliza Volley y peticiones JSON POST/GET con encabezados apropiados.
 */
public class FavoriteRepository {

    private static final String TAG = "FavoriteRepository";

    // Interfaz para devolver los IDs favoritos del usuario
    public interface FavoriteIdsCallback {
        void onSuccess(List<Integer> favoritosIds);
        void onError(String error);
    }

    /**
     * Añade un vehículo a favoritos del usuario. Envía JSON con encabezado Content-Type correcto.
     */
    public static void addFavorite(Context context, int usuarioID, int vehiculoID) {
        RequestQueue queue = Volley.newRequestQueue(context);

        JSONObject json = new JSONObject();
        try {
            json.put("UsuarioID", usuarioID);
            json.put("VehiculoID", vehiculoID);
        } catch (JSONException e) {
            Log.e(TAG, "Error al construir JSON", e);
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                WebService.RAIZ + WebService.ADD_FAVORITE,
                json,
                response -> Log.d(TAG, "Favorito añadido: " + response.toString()),
                error -> Log.e(TAG, "Error al añadir favorito", error)
        ) {
            // Aseguramos que se envíe correctamente como JSON
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        queue.add(request);
    }

    /**
     * Elimina un vehículo de favoritos del usuario mediante POST con JSON y encabezado correcto.
     */
    public static void removeFavorite(Context context, int usuarioID, int vehiculoID) {
        RequestQueue queue = Volley.newRequestQueue(context);

        JSONObject json = new JSONObject();
        try {
            json.put("UsuarioID", usuarioID);
            json.put("VehiculoID", vehiculoID);
        } catch (JSONException e) {
            Log.e(TAG, "Error al construir JSON", e);
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                WebService.RAIZ + WebService.REMOVE_FAVORITE,
                json,
                response -> Log.d(TAG, "Favorito eliminado: " + response.toString()),
                error -> Log.e(TAG, "Error al eliminar favorito", error)
        ) {
            // Aseguramos que se envíe correctamente como JSON
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        queue.add(request);
    }

    /**
     * Obtiene los IDs de los vehículos favoritos de un usuario mediante GET.
     */
    public static void fetchUserFavoriteIds(Context context, int usuarioID, FavoriteIdsCallback callback) {
        RequestQueue queue = Volley.newRequestQueue(context);
        String url = WebService.RAIZ + WebService.GET_FAVORITES + "?UsuarioID=" + usuarioID;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        if (response.has("success") && response.getBoolean("success")) {
                            List<Integer> favoritosIds = new ArrayList<>();

                            if (response.has("favoritos")) {
                                JSONArray favoritosArray = response.getJSONArray("favoritos");

                                for (int i = 0; i < favoritosArray.length(); i++) {
                                    JSONObject obj = favoritosArray.getJSONObject(i);
                                    favoritosIds.add(obj.getInt("ID"));
                                }
                            }

                            callback.onSuccess(favoritosIds);
                        } else {
                            String msg = response.has("message") ? response.getString("message") : "Respuesta inválida";
                            callback.onError("Error en backend: " + msg);
                        }
                    } catch (JSONException e) {
                        callback.onError("Error al parsear favoritos: " + e.getMessage());
                    }
                },
                error -> callback.onError("Error de red al obtener favoritos: " + error.toString())
        );

        queue.add(request);
    }
}
