package com.example.autozen.util;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

/**
 * Petición Volley para multipart/form-data que mezcla parámetros de texto y binarios.
 * - Usa getParams() para campos de texto.
 * - Usa getByteData() para archivos (clave -> DataPart).
 * - Construye el cuerpo en getBody() con los límites adecuados.
 */
public abstract class VolleyMultipartRequest extends Request<NetworkResponse> {

    private final String boundary;
    private final String twoHyphens = "--";
    private final String lineEnd = "\r\n";

    private final Response.Listener<NetworkResponse> mListener;
    private final Response.ErrorListener mErrorListener;

    public VolleyMultipartRequest(int method, String url,
                                  Response.Listener<NetworkResponse> listener,
                                  Response.ErrorListener errorListener) {
        super(method, url, errorListener);
        this.mListener = listener;
        this.mErrorListener = errorListener;
        this.boundary = "apiclient-" + UUID.randomUUID();
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data; boundary=" + boundary;
    }

    // Importante: aquí construimos el cuerpo con params (texto) y byteData (archivos)
    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            // 1) Partes de texto
            Map<String, String> params = getParams();
            if (params != null && !params.isEmpty()) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    writeTextPart(bos, entry.getKey(), entry.getValue());
                }
            }

            // 2) Partes binarias (archivos)
            Map<String, DataPart> data = getByteData();
            if (data != null && !data.isEmpty()) {
                for (Map.Entry<String, DataPart> entry : data.entrySet()) {
                    writeFilePart(bos, entry.getKey(), entry.getValue());
                }
            }

            // 3) Cierre del cuerpo
            bos.write((twoHyphens + boundary + twoHyphens + lineEnd).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new AuthFailureError("Error construyendo cuerpo multipart", e);
        }
        return bos.toByteArray();
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        try {
            return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
        } catch (Exception e) {
            return Response.error(new VolleyError(e));
        }
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response);
    }

    @Override
    public void deliverError(VolleyError error) {
        mErrorListener.onErrorResponse(error);
    }

    // Métodos a implementar en la instancia que creas en la Activity
    @Override
    abstract protected Map<String, String> getParams() throws AuthFailureError;

    abstract protected Map<String, DataPart> getByteData() throws AuthFailureError;

    // Helpers para escribir partes
    private void writeTextPart(ByteArrayOutputStream bos, String name, String value) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(twoHyphens).append(boundary).append(lineEnd);
        sb.append("Content-Disposition: form-data; name=\"").append(name).append("\"").append(lineEnd);
        sb.append("Content-Type: text/plain; charset=UTF-8").append(lineEnd);
        sb.append(lineEnd);
        bos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
        bos.write(value.getBytes(StandardCharsets.UTF_8));
        bos.write(lineEnd.getBytes(StandardCharsets.UTF_8));
    }

    private void writeFilePart(ByteArrayOutputStream bos, String name, DataPart dataFile) throws IOException {
        String fileName = dataFile.getFileName() != null ? dataFile.getFileName() : "file";
        String mimeType = dataFile.getType() != null ? dataFile.getType() : "application/octet-stream";

        StringBuilder sb = new StringBuilder();
        sb.append(twoHyphens).append(boundary).append(lineEnd);
        sb.append("Content-Disposition: form-data; name=\"").append(name)
                .append("\"; filename=\"").append(fileName).append("\"").append(lineEnd);
        sb.append("Content-Type: ").append(mimeType).append(lineEnd);
        sb.append("Content-Transfer-Encoding: binary").append(lineEnd);
        sb.append(lineEnd);
        bos.write(sb.toString().getBytes(StandardCharsets.UTF_8));

        bos.write(dataFile.getContent());
        bos.write(lineEnd.getBytes(StandardCharsets.UTF_8));
    }

    // Contenedor para archivos
    public static class DataPart {
        private final String fileName;
        private final byte[] content;
        private final String type;

        public DataPart(String fileName, byte[] content, String type) {
            this.fileName = fileName;
            this.content = content;
            this.type = type;
        }

        public String getFileName() { return fileName; }
        public byte[] getContent() { return content; }
        public String getType() { return type; }
    }
}
