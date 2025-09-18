package com.simtelecom;

/**
 * Interface para desencriptación de mensajes
 */
interface IDesencriptador {
    String desencriptar(String mensajeEncriptado);
    String obtenerTipo();
    void configurarClave(Object clave);
}