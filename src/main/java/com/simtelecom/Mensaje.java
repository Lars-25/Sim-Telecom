package com.simtelecom;

/**
 * Clase que representa un mensaje en diferentes estados del proceso de telecomunicaciones
 * @author Tu nombre
 * @version 1.0
 */
public class Mensaje {
    private String contenidoOriginal;
    private String contenidoBinario;
    private String contenidoEncriptado;
    private long timestamp;

    /**
     * Constructor para crear un nuevo mensaje
     * @param contenido El texto original del mensaje
     */
    public Mensaje(String contenido) {
        this.contenidoOriginal = contenido;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters y Setters
    public String getContenidoOriginal() {
        return contenidoOriginal;
    }

    public void setContenidoOriginal(String contenidoOriginal) {
        this.contenidoOriginal = contenidoOriginal;
    }

    public String getContenidoBinario() {
        return contenidoBinario;
    }

    public void setContenidoBinario(String contenidoBinario) {
        this.contenidoBinario = contenidoBinario;
    }

    public String getContenidoEncriptado() {
        return contenidoEncriptado;
    }

    public void setContenidoEncriptado(String contenidoEncriptado) {
        this.contenidoEncriptado = contenidoEncriptado;
    }

    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Crea una copia del mensaje
     * @return Nueva instancia de Mensaje con los mismos datos
     */
    public Mensaje clonar() {
        Mensaje clone = new Mensaje(this.contenidoOriginal);
        clone.setContenidoBinario(this.contenidoBinario);
        clone.setContenidoEncriptado(this.contenidoEncriptado);
        return clone;
    }

    @Override
    public String toString() {
        return "Mensaje{" +
                "original='" + contenidoOriginal + '\'' +
                ", binario='" + (contenidoBinario != null ? contenidoBinario.substring(0, Math.min(20, contenidoBinario.length())) + "..." : "null") + '\'' +
                ", encriptado='" + contenidoEncriptado + '\'' +
                '}';
    }
}
