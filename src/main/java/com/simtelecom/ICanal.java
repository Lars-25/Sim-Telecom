package com.simtelecom;

/**
 * Interface para el canal de transmisión
 */
interface ICanal {
    Mensaje transmitir(Mensaje mensaje);
    void configurarRuido(double porcentajeRuido);
    boolean isConectado();
}
