package com.simtelecom;

/**
 * Clase que simula un canal de transmisión con posible ruido
 */
public class Canal implements ICanal {
    private double porcentajeRuido = 0.0;
    private boolean conectado = true;
    private TelecomunicacionObserver observer;

    public Canal(TelecomunicacionObserver observer) {
        this.observer = observer;
    }

    @Override
    public Mensaje transmitir(Mensaje mensaje) {
        if (!conectado) {
            throw new RuntimeException("Canal no conectado");
        }

        if (observer != null) {
            observer.onProcesoActualizado("TRANSMISION", "Iniciando...",
                    "Transmitiendo mensaje a través del canal");
        }

        // Simular tiempo de transmisión
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Mensaje mensajeTransmitido = mensaje.clonar();

        // Aplicar ruido si está configurado
        if (porcentajeRuido > 0 && mensaje.getContenidoBinario() != null) {
            String binarioConRuido = aplicarRuido(mensaje.getContenidoBinario());
            mensajeTransmitido.setContenidoBinario(binarioConRuido);

            if (observer != null) {
                observer.onProcesoActualizado("RUIDO", binarioConRuido,
                        String.format("Aplicado %.1f%% de ruido en la transmisión", porcentajeRuido * 100));
            }
        }

        if (observer != null) {
            observer.onProcesoActualizado("TRANSMISION_COMPLETA", "Completada",
                    "Mensaje transmitido exitosamente");
        }

        return mensajeTransmitido;
    }

    private String aplicarRuido(String binario) {
        StringBuilder binarioConRuido = new StringBuilder(binario);
        java.util.Random random = new java.util.Random();

        int bitsAfectados = (int) (binario.length() * porcentajeRuido);

        for (int i = 0; i < bitsAfectados; i++) {
            int posicion = random.nextInt(binario.length());
            char bitActual = binarioConRuido.charAt(posicion);
            char nuevoBit = (bitActual == '0') ? '1' : '0';
            binarioConRuido.setCharAt(posicion, nuevoBit);
        }

        return binarioConRuido.toString();
    }

    @Override
    public void configurarRuido(double porcentajeRuido) {
        this.porcentajeRuido = Math.max(0.0, Math.min(1.0, porcentajeRuido));
    }

    @Override
    public boolean isConectado() {
        return conectado;
    }

    public void setConectado(boolean conectado) {
        this.conectado = conectado;
    }

    public double getPorcentajeRuido() {
        return porcentajeRuido;
    }
}
