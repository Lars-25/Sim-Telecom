package com.simtelecom;

/**
 * Clase que convierte texto a representación binaria usando codificación ASCII
 * @author Tu nombre
 * @version 1.0
 */
public class Codificador implements ICodificador {
    private TelecomunicacionObserver observer;

    public Codificador(TelecomunicacionObserver observer) {
        this.observer = observer;
    }

    /**
     * Convierte un mensaje de texto a su representación binaria
     * @param mensaje El texto a codificar
     * @return String con la representación binaria
     */
    @Override
    public String codificar(String mensaje) {
        if (mensaje == null || mensaje.isEmpty()) {
            return "";
        }

        StringBuilder binario = new StringBuilder();

        // Procesar carácter por carácter para mostrar progreso
        for (int i = 0; i < mensaje.length(); i++) {
            char caracter = mensaje.charAt(i);
            int valorASCII = (int) caracter;

            // Convertir a binario de 8 bits
            String binarioChar = String.format("%8s", Integer.toBinaryString(valorASCII))
                    .replace(' ', '0');
            binario.append(binarioChar);

            // Notificar progreso si hay observer
            if (observer != null) {
                String progreso = String.format("Codificando '%c' → %d → %s",
                        caracter, valorASCII, binarioChar);
                observer.onProcesoActualizado("CODIFICACION", binario.toString(), progreso);

                // Pequeña pausa para visualización
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        String resultado = binario.toString();
        if (observer != null) {
            observer.onProcesoActualizado("CODIFICACION_COMPLETA", resultado,
                    "Codificación binaria completada: " + resultado.length() + " bits");
        }

        return resultado;
    }

    @Override
    public String obtenerTipo() {
        return "ASCII a Binario";
    }

    /**
     * Método auxiliar para obtener información de codificación
     * @param mensaje Mensaje original
     * @return String con información detallada
     */
    public String obtenerInfoCodificacion(String mensaje) {
        if (mensaje == null) return "Sin información";

        StringBuilder info = new StringBuilder();
        info.append("Mensaje original: ").append(mensaje).append("\n");
        info.append("Longitud: ").append(mensaje.length()).append(" caracteres\n");
        info.append("Bits totales: ").append(mensaje.length() * 8).append("\n");

        return info.toString();
    }
}
