package com.example.autozen.model;

import java.util.Objects;

public class Worker {

    // Campos del trabajador
    private int id;
    private String email;
    private String password;
    private String nombre;
    private String apellidos;
    private String dni;
    private String rol;
    private int idFilial;

    // Constructor completo (ideal para datos cargados de backend)
    public Worker(int id, String email, String password, String nombre,
                  String apellidos, String dni, String rol, int idFilial) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dni = dni;
        this.rol = rol;
        this.idFilial = idFilial;
    }

    // Constructor sin idFilial (por ejemplo para creación previa a asignar filial)
    public Worker(int id, String email, String password, String nombre,
                  String apellidos, String dni, String rol) {
        this(id, email, password, nombre, apellidos, dni, rol, -1);
    }

    // Constructor reducido para pruebas o vistas simplificadas
    public Worker(String nombre, String apellidos, String email, String rol) {
        this(0, email, null, nombre, apellidos, null, rol, -1);
    }

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public int getIdFilial() { return idFilial; }
    public void setIdFilial(int idFilial) { this.idFilial = idFilial; }

    @Override
    public String toString() {
        return "Worker{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", password='" + (password != null ? "···" : null) + '\'' +
                ", nombre='" + nombre + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", dni='" + dni + '\'' +
                ", rol='" + rol + '\'' +
                ", idFilial=" + idFilial +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Worker)) return false;
        Worker worker = (Worker) o;
        return idFilial == worker.idFilial && Objects.equals(dni, worker.dni);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dni, idFilial);
    }
}
