package com.simtelecom;

/**
 * Interface para codificación de mensajes
 */
interface ICodificador {
    String codificar(String mensaje);
    String obtenerTipo();
}
