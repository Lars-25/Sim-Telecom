package com.simtelecom;

/**
 * Clase que desencripta mensajes cifrados con César
 */
public class Desencriptador implements IDesencriptador {
    private int desplazamiento = 3; // Debe coincidir con el encriptador
    private TelecomunicacionObserver observer;

    public Desencriptador(TelecomunicacionObserver observer) {
        this.observer = observer;
    }

    @Override
    public String desencriptar(String mensajeEncriptado) {
        if (mensajeEncriptado == null || mensajeEncriptado.isEmpty()) {
            return "";
        }

        StringBuilder desencriptado = new StringBuilder();

        for (int i = 0; i < mensajeEncriptado.length(); i++) {
            char caracter = mensajeEncriptado.charAt(i);
            char caracterDesencriptado = descifrarCaracter(caracter);
            desencriptado.append(caracterDesencriptado);

            if (observer != null) {
                String progreso = String.format("Desencriptando '%c' → '%c'",
                        caracter, caracterDesencriptado);
                observer.onProcesoActualizado("DESENCRIPTACION", desencriptado.toString(), progreso);

                try {
                    Thread.sleep(80);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        String resultado = desencriptado.toString();
        if (observer != null) {
            observer.onProcesoActualizado("DESENCRIPTACION_COMPLETA", resultado,
                    "Desencriptación completada");
        }

        return resultado;
    }

    private char descifrarCaracter(char c) {
        if (Character.isLetter(c)) {
            int base = Character.isUpperCase(c) ? 'A' : 'a';
            return (char) ((c - base - desplazamiento + 26) % 26 + base);
        }
        return c; // No descifrar caracteres que no sean letras
    }

    @Override
    public void configurarClave(Object clave) {
        if (clave instanceof Integer) {
            this.desplazamiento = ((Integer) clave) % 26;
        }
    }

    @Override
    public String obtenerTipo() {
        return "Descifrado César";
    }
}
