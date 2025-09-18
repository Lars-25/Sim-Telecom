package com.simtelecom;

/**
 * Clase que representa el emisor en el sistema de telecomunicaciones
 */
public class Emisor {
    private String nombre;
    private ICodificador codificador;
    private IEncriptador encriptador;
    private TelecomunicacionObserver observer;

    public Emisor(String nombre, TelecomunicacionObserver observer) {
        this.nombre = nombre;
        this.observer = observer;
        this.codificador = new Codificador(observer);
        this.encriptador = new Encriptador(observer);
    }

    /**
     * Procesa y prepara un mensaje para transmisión
     * @param textoMensaje El mensaje original a enviar
     * @return Mensaje procesado listo para transmitir
     */
    public Mensaje procesarMensaje(String textoMensaje) {
        if (observer != null) {
            observer.onProcesoActualizado("INICIO", textoMensaje,
                    "Emisor " + nombre + " inicia procesamiento del mensaje");
        }

        // Crear mensaje original
        Mensaje mensaje = new Mensaje(textoMensaje);

        try {
            // Paso 1: Codificar a binario
            if (observer != null) {
                observer.onProcesoActualizado("CODIFICACION_INICIO", "",
                        "Iniciando codificación ASCII → Binario");
            }
            String binario = codificador.codificar(textoMensaje);
            mensaje.setContenidoBinario(binario);

            // Paso 2: Encriptar
            if (observer != null) {
                observer.onProcesoActualizado("ENCRIPTACION_INICIO", "",
                        "Iniciando encriptación César");
            }
            String encriptado = encriptador.encriptar(textoMensaje);
            mensaje.setContenidoEncriptado(encriptado);

            if (observer != null) {
                observer.onProcesoActualizado("PROCESAMIENTO_COMPLETO", "",
                        "Mensaje listo para transmisión");
            }

        } catch (Exception e) {
            if (observer != null) {
                observer.onProcesoActualizado("ERROR", "",
                        "Error en procesamiento: " + e.getMessage());
            }
            throw e;
        }

        return mensaje;
    }

    public String getNombre() {
        return nombre;
    }

    public void configurarEncriptacion(int clave) {
        encriptador.configurarClave(clave);
    }

    public String obtenerInfoProcesamiento() {
        return String.format("Emisor: %s\nCodificador: %s\nEncriptador: %s",
                nombre, codificador.obtenerTipo(), encriptador.obtenerTipo());
    }
}

