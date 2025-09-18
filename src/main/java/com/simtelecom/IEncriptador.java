package com.simtelecom;

/**
 * Interface para encriptación de mensajes
 */
interface IEncriptador {
    String encriptar(String mensaje);
    String obtenerTipo();
    void configurarClave(Object clave);
}

