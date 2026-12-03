package com.example.autozen.model;

import java.util.Objects;

public class User {

    // Campos del usuario
    private int id;
    private String dni;
    private String nombre;
    private String apellidos;
    private String email;
    private String clave;
    private int filialId;

    // Constructor completo con ID y filial (recomendado para login/guardado de sesión)
    public User(int id, String dni, String nombre, String apellidos, String email, String clave, int filialId) {
        this.id = id;
        this.dni = dni;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.clave = clave;
        this.filialId = filialId;
    }

    // Constructor sin filialId (deja filialId en -1 por defecto)
    public User(int id, String dni, String nombre, String apellidos, String email, String clave) {
        this(id, dni, nombre, apellidos, email, clave, -1);
    }

    // Constructor histórico usado en algunas pantallas (sin id ni filialId)
    // Deja id=0 y filialId=-1 como valores por defecto
    public User(String dni, String nombre, String apellidos, String email, String clave) {
        this(0, dni, nombre, apellidos, email, clave, -1);
    }

    // Getter y setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public int getFilialId() { return filialId; }
    public void setFilialId(int filialId) { this.filialId = filialId; }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", dni='" + dni + '\'' +
                ", nombre='" + nombre + '\'' +
                ", apellidos='" + apellidos + '\'' +
                ", email='" + email + '\'' +
                ", clave='" + clave + '\'' +
                ", filialId=" + filialId +
                '}';
    }

    // Método para enmascarar la contraseña y añadir · en lugar de los dígitos de la contraseña
    public String getClaveMasked() {
        if (clave == null) {
            return "";
        }
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < clave.length(); i++) {
            masked.append("·");
        }
        return masked.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return filialId == user.filialId && Objects.equals(dni, user.dni);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dni, filialId);
    }
}
