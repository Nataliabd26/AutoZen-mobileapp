package com.example.autozen.model;

/**
 * Modelo de datos para representar un mensaje enviado por un cliente.
 * Utilizado en la bandeja de entrada del asesor.
 */
public class Message {

    // Identificador único del mensaje (clave primaria en la base de datos)
    private int id;

    // Email del remitente (cliente)
    private String email;

    // Asunto del mensaje
    private String asunto;

    // Contenido del mensaje (opcional, si se quiere mostrar en detalle)
    private String contenido;

    // Fecha de envío (formato: yyyy-MM-dd HH:mm)
    private String fecha;

    // Estado de lectura: true si ya fue leído, false si está pendiente
    private boolean leido;

    // Estado de selección en la interfaz (para marcar leído/eliminar)
    private boolean seleccionado;

    /**
     * Constructor completo
     */
    public Message(int id, String email, String asunto, String contenido, String fecha, boolean leido) {
        this.id = id;
        this.email = email;
        this.asunto = asunto;
        this.contenido = contenido;
        this.fecha = fecha;
        this.leido = leido;
        this.seleccionado = false; // por defecto no está seleccionado
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getContenido() {
        return contenido;
    }

    public String getFecha() {
        return fecha;
    }

    public boolean isLeido() {
        return leido;
    }

    public boolean isSeleccionado() {
        return seleccionado;
    }

    // Setters
    public void setLeido(boolean leido) {
        this.leido = leido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
    }
}
