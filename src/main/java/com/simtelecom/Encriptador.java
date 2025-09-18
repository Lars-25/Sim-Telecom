package com.simtelecom;


/**
 * Clase que implementa cifrado César para encriptación
 */
public class Encriptador implements IEncriptador {
    private int desplazamiento = 3; // Clave por defecto
    private TelecomunicacionObserver observer;

    public Encriptador(TelecomunicacionObserver observer) {
        this.observer = observer;
    }

    @Override
    public String encriptar(String mensaje) {
        if (mensaje == null || mensaje.isEmpty()) {
            return "";
        }

        StringBuilder encriptado = new StringBuilder();

        for (int i = 0; i < mensaje.length(); i++) {
            char caracter = mensaje.charAt(i);
            char caracterEncriptado = cifrarCaracter(caracter);
            encriptado.append(caracterEncriptado);

            if (observer != null) {
                String progreso = String.format("Encriptando '%c' → '%c' (desplazamiento: %d)",
                        caracter, caracterEncriptado, desplazamiento);
                observer.onProcesoActualizado("ENCRIPTACION", encriptado.toString(), progreso);

                try {
                    Thread.sleep(80);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        String resultado = encriptado.toString();
        if (observer != null) {
            observer.onProcesoActualizado("ENCRIPTACION_COMPLETA", resultado,
                    "Encriptación César completada");
        }

        return resultado;
    }

    private char cifrarCaracter(char c) {
        if (Character.isLetter(c)) {
            int base = Character.isUpperCase(c) ? 'A' : 'a';
            return (char) ((c - base + desplazamiento) % 26 + base);
        }
        return c; // No cifrar caracteres que no sean letras
    }

    @Override
    public void configurarClave(Object clave) {
        if (clave instanceof Integer) {
            this.desplazamiento = ((Integer) clave) % 26;
        }
    }

    @Override
    public String obtenerTipo() {
        return "Cifrado César (desplazamiento: " + desplazamiento + ")";
    }

    public int getDesplazamiento() {
        return desplazamiento;
    }
}
