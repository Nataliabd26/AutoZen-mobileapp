package com.example.autozen.model;

import java.util.Objects;

/**
 * Modelo de datos para una Filial.
 */
public class Filial {

    // Campos según la tabla Filiales
    private int id;
    private String nombre;
    private String direccion;
    private String ciudad;
    private String encargado;
    private String telefono;
    private String email;
    private String fechaCreacion; // Lo guardamos como String para parsearlo fácilmente desde JSON

    // Constructor completo
    public Filial(int id, String nombre, String direccion, String ciudad,
                  String encargado, String telefono, String email, String fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.encargado = encargado;
        this.telefono = telefono;
        this.email = email;
        this.fechaCreacion = fechaCreacion;
    }

    // Constructor reducido (para listados simples)
    public Filial(int id, String nombre, String ciudad, String telefono) {
        this(id, nombre, null, ciudad, null, telefono, null, null);
    }

    // Constructor vacío (para instanciación flexible)
    public Filial() {
    }

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public String getEncargado() { return encargado; }
    public void setEncargado(String encargado) { this.encargado = encargado; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    @Override
    public String toString() {
        return "Filial{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", direccion='" + direccion + '\'' +
                ", ciudad='" + ciudad + '\'' +
                ", encargado='" + encargado + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +
                ", fechaCreacion='" + fechaCreacion + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Filial)) return false;
        Filial filial = (Filial) o;
        return id == filial.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
