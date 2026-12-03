package com.example.autozen.model;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Objects;

/**
 * Clase que representa un vehículo dentro de la app AutoZen.
 * Implementa Serializable para poder pasarse entre actividades mediante Intents.
 */
public class Vehicle implements Serializable {

    // Variables de instancia que representan las propiedades del coche
    private int id;
    private String marca;
    private String modelo;
    private int ano;
    private int kilometros;
    private double precio;
    private String ciudad;
    private int plazas;
    private String transmision;
    private boolean reservado;
    private String imagenRuta;   // URL pública donde está la imagen del vehículo
    private boolean favorito = false;

    // Constructor vacío necesario para instanciar sin argumentos
    public Vehicle() {}

    // Constructor que inicializa todos los atributos del coche, incluyendo la URL de la imagen
    public Vehicle(int id, String marca, String modelo, int ano, int kilometros,
                   double precio, String ciudad, int plazas, String transmision, String imagenRuta) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        setAno(ano);  // Usa el setter para validación
        setKilometros(kilometros);
        setPrecio(precio);
        this.ciudad = ciudad;
        setPlazas(plazas);
        this.transmision = transmision;
        this.imagenRuta = imagenRuta != null ? imagenRuta : "";
    }

    // Getters y setters para acceder y modificar los atributos
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAno() { return ano; }

    // Setter con validación para asegurarse de que el año sea razonable
    public void setAno(int ano) {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        if (ano > 1900 && ano <= currentYear) {
            this.ano = ano;
        } else {
            throw new IllegalArgumentException("Año no válido: " + ano);
        }
    }

    public int getKilometros() { return kilometros; }

    public void setKilometros(int kilometros) {
        if (kilometros >= 0) {
            this.kilometros = kilometros;
        } else {
            throw new IllegalArgumentException("Kilómetros no válidos: " + kilometros);
        }
    }

    public double getPrecio() { return precio; }

    public void setPrecio(double precio) {
        if (precio >= 0) {
            this.precio = precio;
        } else {
            throw new IllegalArgumentException("Precio no válido: " + precio);
        }
    }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public int getPlazas() { return plazas; }

    public void setPlazas(int plazas) {
        if (plazas > 0) {
            this.plazas = plazas;
        } else {
            throw new IllegalArgumentException("Número de plazas no válido: " + plazas);
        }
    }

    public String getTransmision() { return transmision; }
    public void setTransmision(String transmision) { this.transmision = transmision; }

    public String getImagenRuta() {
        return imagenRuta != null ? imagenRuta : "";
    }

    public void setImagenRuta(String imagenRuta) {
        this.imagenRuta = imagenRuta != null ? imagenRuta : "";
    }

    public boolean isFavorito() { return favorito; }
    public void setFavorito(boolean favorito) { this.favorito = favorito; }

    public boolean isReservado() { return reservado; }
    public void setReservado(boolean reservado) { this.reservado = reservado; }

    @Override
    public String toString() {
        return "Vehicle{" +
                "id=" + id +
                ", marca='" + marca + '\'' +
                ", modelo='" + modelo + '\'' +
                ", ano=" + ano +
                ", kilometros=" + kilometros +
                ", precio=" + precio +
                ", ciudad='" + ciudad + '\'' +
                ", plazas=" + plazas +
                ", transmision='" + transmision + '\'' +
                ", imagenRuta='" + imagenRuta + '\'' +
                ", favorito=" + favorito +
                ", reservado=" + reservado +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle)) return false;
        Vehicle vehicle = (Vehicle) o;
        return id == vehicle.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
