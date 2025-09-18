package com.simtelecom;

/**
 * Interface para observar cambios en el proceso de telecomunicaciones
 */
interface TelecomunicacionObserver {
    void onProcesoActualizado(String etapa, String contenido, String descripcion);
}
