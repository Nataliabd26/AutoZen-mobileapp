package com.example.autozen.repository;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.autozen.controllers.WebService;
import com.example.autozen.model.Message;
import com.example.autozen.model.Reply;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Repositorio que gestiona la comunicación con el backend para los mensajes del asesor.
 * Incluye operaciones de lectura, marcado como leído y eliminación.
 */
public class MessageRepository {

    private final Context context;
    private final RequestQueue queue;

    public MessageRepository(Context context) {
        this.context = context;
        this.queue = Volley.newRequestQueue(context);
    }

    /**
     * Obtiene todos los mensajes desde el backend (getMessages.php)
     * @param callback Lista de mensajes parseados
     */
    public void getMessages(java.util.function.Consumer<List<Message>> callback) {
        String url = com.example.autozen.controllers.WebService.RAIZ
                + com.example.autozen.controllers.WebService.GET_MESSAGES;
        android.util.Log.d("MessageRepository", "GET: " + url);

        com.android.volley.toolbox.JsonObjectRequest request =
                new com.android.volley.toolbox.JsonObjectRequest(
                        com.android.volley.Request.Method.GET,
                        url,
                        null,
                        response -> {
                            java.util.List<Message> messages = new java.util.ArrayList<>();
                            try {
                                org.json.JSONArray arr = response.optJSONArray("mensajes");
                                if (arr != null) {
                                    for (int i = 0; i < arr.length(); i++) {
                                        org.json.JSONObject json = arr.getJSONObject(i);

                                        // Campos EXACTOS según tu PHP
                                        int id = json.optInt("ID");
                                        String email = json.optString("Email", "");
                                        String asunto = json.optString("Asunto", "");
                                        String contenido = json.optString("Mensaje", "");
                                        String fecha = json.optString("Fecha", "");
                                        // Leido puede venir como 0/1 o boolean; lo normal en tu respuesta es 0/1
                                        boolean leido = json.optInt("Leido", 0) == 1;

                                        messages.add(new Message(id, email, asunto, contenido, fecha, leido));
                                    }
                                }
                                callback.accept(messages);
                            } catch (org.json.JSONException e) {
                                android.util.Log.e("MessageRepository", "Error parsing JSON", e);
                                callback.accept(new java.util.ArrayList<>());
                            }
                        },
                        error -> {
                            android.util.Log.e("MessageRepository", "Volley error", error);
                            callback.accept(new java.util.ArrayList<>());
                        }
                );

        queue.add(request);
    }

    /**
     * Marca un mensaje como leído en el backend (markAsRead.php?id=...)
     * @param messageId ID del mensaje
     * @param callback true si fue exitoso
     */
    public void markAsRead(int messageId, Consumer<Boolean> callback) {
        String url = WebService.RAIZ + WebService.MARK_AS_READ;
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> callback.accept(true),
                error -> callback.accept(false)) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(messageId)); // 👈 coincide con PHP
                return params;
            }
        };
        queue.add(request);
    }

    /**
     * Elimina un mensaje en el backend (deleteMessage.php?id=...)
     * @param messageId ID del mensaje
     * @param callback true si fue exitoso
     */
    public void deleteMessage(int messageId, Consumer<Boolean> callback) {
        String url = WebService.RAIZ + WebService.DELETE_MESSAGE;
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> callback.accept(true),
                error -> callback.accept(false)) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(messageId)); // 👈 coincide con PHP
                return params;
            }
        };
        queue.add(request);
    }

    /**
    * El asesor puede responder a los mensajes, y que la respuesta se envíe al cliente que originalmente los envió
     *
    */

    public void sendReply(Reply reply, Consumer<Boolean> callback) {
        String url = WebService.RAIZ + WebService.SEND_REPLY;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> callback.accept(true),
                error -> {
                    Log.e("MessageRepository", "Error al enviar respuesta", error);
                    callback.accept(false);
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id_mensaje", String.valueOf(reply.getIdMensajeOriginal()));
                params.put("email_destino", reply.getEmailDestino());
                params.put("contenido", reply.getContenido());
                return params;
            }
        };

        queue.add(request);
    }

}
