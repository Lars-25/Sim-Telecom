package com.simtelecom;

/**
 * Interface para decodificación de mensajes
 */
interface IDecodificador {
    String decodificar(String mensajeCodificado);
    String obtenerTipo();
}

