package com.example.autozen.model;

/**
 * Modelo de datos que representa un mensaje enviado por un cliente al asesor.
 * Se utiliza para encapsular la información que se enviará al backend.
 */
public class MessageToSend {

    // ID del usuario cliente que envía el mensaje
    private int idUsuario;

    // Email del cliente (puede usarse como identificador adicional o para mostrar en el backend)
    private String email;

    // Asunto del mensaje (tema o motivo de contacto)
    private String asunto;

    // Contenido del mensaje (texto completo que el cliente escribe)
    private String mensaje;

    /**
     * Constructor completo para inicializar todos los campos del mensaje
     * @param idUsuario ID del cliente logueado
     * @param email Email del cliente
     * @param asunto Asunto del mensaje
     * @param mensaje Contenido del mensaje
     */
    public MessageToSend(int idUsuario, String email, String asunto, String mensaje) {
        this.idUsuario = idUsuario;
        this.email = email;
        this.asunto = asunto;
        this.mensaje = mensaje;
    }

    // Getters para acceder a los datos desde otras clases

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getEmail() {
        return email;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getMensaje() {
        return mensaje;
    }

    // Setters opcionales si se necesita modificar los datos después de crear el objeto

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}

