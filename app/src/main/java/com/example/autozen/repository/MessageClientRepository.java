package com.example.autozen.repository;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.MessageToSend;
import com.example.autozen.model.Message;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class MessageClientRepository {

    private static final String TAG = "MessageClientRepository";

    private final Context context;
    private final RequestQueue queue;

    public MessageClientRepository(Context context) {
        this.context = context;
        this.queue = Volley.newRequestQueue(context);
    }

    /**
     * Envía un mensaje al asesor usando el modelo MessageToSend
     */
    public void sendMessage(MessageToSend message, Consumer<Boolean> callback) {
        // Guardias de validación
        if (message == null) {
            Log.e(TAG, "Mensaje nulo: no se puede enviar");
            callback.accept(false);
            return;
        }
        String email = safe(message.getEmail());
        String asunto = safe(message.getAsunto());
        String cuerpo = safe(message.getMensaje());
        int idUsuario = message.getIdUsuario();

        if (email.isEmpty()) {
            Log.e(TAG, "Email vacío al enviar mensaje");
            callback.accept(false);
            return;
        }
        if (asunto.isEmpty()) {
            Log.e(TAG, "Asunto vacío al enviar mensaje");
            callback.accept(false);
            return;
        }
        if (cuerpo.isEmpty()) {
            Log.e(TAG, "Contenido vacío al enviar mensaje");
            callback.accept(false);
            return;
        }
        if (idUsuario <= 0) {
            Log.w(TAG, "id_usuario no válido (" + idUsuario + "). Se enviará igualmente si el backend no lo requiere.");
        }

        String url = WebService.RAIZ + WebService.SEND_CLIENT_MESSAGE;
        Log.d(TAG, "POST: " + url + " | email=" + email + " | id=" + idUsuario);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d(TAG, "Respuesta: " + response);
                    callback.accept(true);
                },
                error -> {
                    Log.e(TAG, "Error al enviar mensaje", error);
                    callback.accept(false);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_usuario", String.valueOf(idUsuario));
                params.put("email", email);
                params.put("asunto", asunto);
                params.put("mensaje", cuerpo);
                return params;
            }
        };

        queue.add(request);
    }

    /**
     * Obtiene los mensajes enviados por el asesor a un cliente concreto
     * @param clienteEmail Email del cliente logueado
     * @param callback Callback con la lista de mensajes recibidos
     */
    public void getMessagesForClient(String clienteEmail, Consumer<List<Message>> callback) {
        String email = safe(clienteEmail);
        if (email.isEmpty()) {
            Log.e(TAG, "Email del cliente vacío: no se puede obtener mensajes");
            callback.accept(new ArrayList<>());
            return;
        }

        String url = WebService.RAIZ + WebService.GET_CLIENT_MESSAGE + "?email="
                + android.net.Uri.encode(email);
        Log.d(TAG, "GET: " + url);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d(TAG, "Respuesta: " + response);
                    List<Message> mensajes = new ArrayList<>();
                    try {
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            Message msg = new Message(
                                    obj.getInt("id"),
                                    obj.getString("email"),
                                    obj.getString("asunto"),
                                    obj.getString("mensaje"),
                                    obj.getString("fecha"),
                                    obj.optBoolean("leido", false) // optBoolean por seguridad
                            );
                            mensajes.add(msg);
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parseando JSON", e);
                    }
                    callback.accept(mensajes);
                },
                error -> {
                    Log.e(TAG, "Error al obtener mensajes", error);
                    callback.accept(new ArrayList<>());
                });

        queue.add(request);
    }

    // Utilidad simple para evitar nulls
    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
