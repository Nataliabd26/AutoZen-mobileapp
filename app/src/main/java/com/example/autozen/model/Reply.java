package com.example.autozen.model;

public class Reply {
    private int idMensajeOriginal;
    private String emailDestino;
    private String contenido;

    public Reply(int idMensajeOriginal, String emailDestino, String contenido) {
        this.idMensajeOriginal = idMensajeOriginal;
        this.emailDestino = emailDestino;
        this.contenido = contenido;
    }

    public int getIdMensajeOriginal() { return idMensajeOriginal; }
    public String getEmailDestino() { return emailDestino; }
    public String getContenido() { return contenido; }
}

