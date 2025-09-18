package com.simtelecom;

/**
 * Clase que convierte representación binaria de vuelta a texto
 */
public class Decodificador implements IDecodificador {
    private TelecomunicacionObserver observer;

    public Decodificador(TelecomunicacionObserver observer) {
        this.observer = observer;
    }

    @Override
    public String decodificar(String mensajeCodificado) {
        if (mensajeCodificado == null || mensajeCodificado.isEmpty()) {
            return "";
        }

        // Verificar que la longitud sea múltiplo de 8
        if (mensajeCodificado.length() % 8 != 0) {
            throw new IllegalArgumentException("El mensaje binario debe tener longitud múltiplo de 8");
        }

        StringBuilder texto = new StringBuilder();

        // Procesar de 8 bits en 8 bits
        for (int i = 0; i < mensajeCodificado.length(); i += 8) {
            String byteBinario = mensajeCodificado.substring(i, i + 8);
            int valorASCII = Integer.parseInt(byteBinario, 2);
            char caracter = (char) valorASCII;
            texto.append(caracter);

            if (observer != null) {
                String progreso = String.format("Decodificando %s → %d → '%c'",
                        byteBinario, valorASCII, caracter);
                observer.onProcesoActualizado("DECODIFICACION", texto.toString(), progreso);

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        String resultado = texto.toString();
        if (observer != null) {
            observer.onProcesoActualizado("DECODIFICACION_COMPLETA", resultado,
                    "Decodificación completada: " + resultado);
        }

        return resultado;
    }

    @Override
    public String obtenerTipo() {
        return "Binario a ASCII";
    }
}
