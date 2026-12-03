package com.example.autozen.model;

/**
 * 📦 Clase modelo que representa una reserva realizada por un usuario.
 * Se utiliza para mapear los datos del backend y mostrarlos en la interfaz.
 *
 * Ampliada para incluir datos del usuario que realiza la reserva,
 * útil en el módulo de Gestión de Reservas para trabajadores.
 */
public class Reservation {

    // Identificador único de la reserva
    private int id;

    // Datos del usuario que hizo la reserva
    private int usuarioID;
    private String usuarioNombre;    // Nombre completo o nombre de pila
    private String usuarioApellidos; // Apellidos
    private String usuarioEmail;     // Email de contacto
    private String usuarioTelefono;  // Teléfono de contacto

    // Fechas y horas de inicio y fin
    private String fechaInicio;
    private String horaInicio;
    private String fechaFin;
    private String horaFin;

    // Datos del vehículo reservado
    private int vehiculoID;
    private String marcaModelo;

    //  Imagen del vehículo reservado (URL del backend o ruta local)
    private String imagenUrl;

    /**
     * Constructor principal sin usuario explícito (por ejemplo, para listados públicos).
     */
    public Reservation(int id, String fechaInicio, String horaInicio,
                       String fechaFin, String horaFin, int vehiculoID,
                       String marcaModelo, String imagenUrl) {
        this(id, -1, null, null, null, null,
                fechaInicio, horaInicio, fechaFin, horaFin,
                vehiculoID, marcaModelo, imagenUrl);
    }

    /**
     * Constructor completo con todos los campos, incluyendo datos del usuario.
     */
    public Reservation(int id, int usuarioID, String usuarioNombre, String usuarioApellidos,
                       String usuarioEmail, String usuarioTelefono,
                       String fechaInicio, String horaInicio,
                       String fechaFin, String horaFin,
                       int vehiculoID, String marcaModelo, String imagenUrl) {
        this.id = id;
        this.usuarioID = usuarioID;
        this.usuarioNombre = usuarioNombre != null ? usuarioNombre : "";
        this.usuarioApellidos = usuarioApellidos != null ? usuarioApellidos : "";
        this.usuarioEmail = usuarioEmail != null ? usuarioEmail : "";
        this.usuarioTelefono = usuarioTelefono != null ? usuarioTelefono : "";
        this.fechaInicio = fechaInicio != null ? fechaInicio : "";
        this.horaInicio = horaInicio != null ? horaInicio : "";
        this.fechaFin = fechaFin != null ? fechaFin : "";
        this.horaFin = horaFin != null ? horaFin : "";
        this.vehiculoID = vehiculoID;
        this.marcaModelo = marcaModelo != null ? marcaModelo : "Vehículo desconocido";
        this.imagenUrl = imagenUrl != null ? imagenUrl : "";
    }

    // Getters públicos
    public int getId() { return id; }
    public int getUsuarioID() { return usuarioID; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public String getUsuarioApellidos() { return usuarioApellidos; }
    public String getUsuarioEmail() { return usuarioEmail; }
    public String getUsuarioTelefono() { return usuarioTelefono; }
    public String getFechaInicio() { return fechaInicio; }
    public String getHoraInicio() { return horaInicio; }
    public String getFechaFin() { return fechaFin; }
    public String getHoraFin() { return horaFin; }
    public int getVehiculoID() { return vehiculoID; }
    public String getMarcaModelo() { return marcaModelo; }
    public String getImagenUrl() { return imagenUrl; }

    /**
     * Devuelve un resumen de la reserva en formato legible.
     */
    public String getResumenFechas() {
        return "Del " + fechaInicio + " " + horaInicio + " al " + fechaFin + " " + horaFin;
    }

    /**
     * Devuelve el nombre completo del usuario.
     */
    public String getUsuarioNombreCompleto() {
        return (usuarioNombre + " " + usuarioApellidos).trim();
    }
}
