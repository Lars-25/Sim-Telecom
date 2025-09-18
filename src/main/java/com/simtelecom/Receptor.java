package com.simtelecom;

/**
 * Clase que representa el receptor en el sistema de telecomunicaciones
 */
public class Receptor {
    private String nombre;
    private IDecodificador decodificador;
    private IDesencriptador desencriptador;
    private TelecomunicacionObserver observer;

    public Receptor(String nombre, TelecomunicacionObserver observer) {
        this.nombre = nombre;
        this.observer = observer;
        this.decodificador = new Decodificador(observer);
        this.desencriptador = new Desencriptador(observer);
    }

    /**
     * Procesa un mensaje recibido y lo decodifica
     * @param mensajeRecibido El mensaje a procesar
     * @return String con el mensaje decodificado
     */
    public String procesarMensajeRecibido(Mensaje mensajeRecibido) {
        if (observer != null) {
            observer.onProcesoActualizado("RECEPCION", "",
                    "Receptor " + nombre + " inicia procesamiento");
        }

        String mensajeFinal = "";

        try {
            // Paso 1: Desencriptar
            if (mensajeRecibido.getContenidoEncriptado() != null) {
                if (observer != null) {
                    observer.onProcesoActualizado("DESENCRIPTACION_INICIO", "",
                            "Iniciando desencriptación");
                }
                String desencriptado = desencriptador.desencriptar(mensajeRecibido.getContenidoEncriptado());
                mensajeFinal = desencriptado;
            }

            // Paso 2: Decodificar binario (si existe)
            if (mensajeRecibido.getContenidoBinario() != null) {
                if (observer != null) {
                    observer.onProcesoActualizado("DECODIFICACION_INICIO", "",
                            "Iniciando decodificación Binario → ASCII");
                }
                String decodificado = decodificador.decodificar(mensajeRecibido.getContenidoBinario());

                // Comparar ambos resultados para verificación
                if (!mensajeFinal.isEmpty() && !mensajeFinal.equals(decodificado)) {
                    if (observer != null) {
                        observer.onProcesoActualizado("ADVERTENCIA", "",
                                "Discrepancia detectada entre canales de decodificación");
                    }
                }

                if (mensajeFinal.isEmpty()) {
                    mensajeFinal = decodificado;
                }
            }

            if (observer != null) {
                observer.onProcesoActualizado("RECEPCION_COMPLETA", mensajeFinal,
                        "Mensaje decodificado completamente");
            }

        } catch (Exception e) {
            if (observer != null) {
                observer.onProcesoActualizado("ERROR_RECEPCION", "",
                        "Error en recepción: " + e.getMessage());
            }
            throw e;
        }

        return mensajeFinal;
    }

    public String getNombre() {
        return nombre;
    }

    public void configurarDesencriptacion(int clave) {
        desencriptador.configurarClave(clave);
    }

    public String obtenerInfoProcesamiento() {
        return String.format("Receptor: %s\nDecodificador: %s\nDesencriptador: %s",
                nombre, decodificador.obtenerTipo(), desencriptador.obtenerTipo());
    }
}
