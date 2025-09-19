package com.simtelecom;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Simulador visual del proceso de telecomunicaciones
 * Muestra en tiempo real la codificación, encriptación, transmisión y decodificación
 */
public class SimuladorTelecomunicaciones extends JFrame implements TelecomunicacionObserver {

    // Componentes GUI
    private JTextField campoMensaje;
    private JTextArea areaLog;
    private JTextArea areaProcesamiento;
    private JLabel etiquetaEstado;
    private JProgressBar barraProgreso;
    private JButton botonEnviar;
    private JButton botonLimpiar;
    private JSpinner spinnerClave;
    private JSlider sliderRuido;
    private JLabel etiquetaRuido;

    // Componentes del sistema de telecomunicaciones
    private Emisor emisor;
    private Receptor receptor;
    private Canal canal;

    // Variables de control
    private SwingWorker<String, String> trabajadorActual;

    public SimuladorTelecomunicaciones() {
        super("Simulador de Telecomunicaciones - ISC");
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        inicializarSistema();
    }

    private void inicializarComponentes() {
        // Campo de entrada del mensaje
        campoMensaje = new JTextField(30);
        campoMensaje.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        // Área de log de procesos
        areaLog = new JTextArea(15, 40);
        areaLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaLog.setEditable(false);
        areaLog.setBackground(Color.BLACK);
        areaLog.setForeground(Color.GREEN);

        // Área de procesamiento en tiempo real
        areaProcesamiento = new JTextArea(8, 40);
        areaProcesamiento.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        areaProcesamiento.setEditable(false);
        areaProcesamiento.setBackground(new Color(240, 240, 255));

        // Componentes de estado y progreso
        etiquetaEstado = new JLabel("Sistema listo para transmisión");
        barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setStringPainted(true);

        // Botones
        botonEnviar = new JButton("📡 Enviar Mensaje");
        botonEnviar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        botonEnviar.setBackground(new Color(70, 130, 180));
        botonEnviar.setForeground(Color.DARK_GRAY);

        botonLimpiar = new JButton("🗑️ Limpiar");
        botonLimpiar.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        // Configuración de encriptación
        spinnerClave = new JSpinner(new SpinnerNumberModel(3, 1, 25, 1));
        spinnerClave.setToolTipText("Clave de cifrado César (1-25)");

        // Control de ruido
        sliderRuido = new JSlider(0, 100, 0);
        sliderRuido.setMajorTickSpacing(25);
        sliderRuido.setPaintTicks(true);
        sliderRuido.setPaintLabels(true);
        etiquetaRuido = new JLabel("Sin ruido (0%)");
    }

    private void configurarLayout() {
        setLayout(new BorderLayout());

        // Panel superior: Entrada y controles
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createTitledBorder("📤 Emisor"));

        JPanel panelEntrada = new JPanel(new FlowLayout());
        panelEntrada.add(new JLabel("Mensaje:"));
        panelEntrada.add(campoMensaje);
        panelEntrada.add(botonEnviar);
        panelEntrada.add(botonLimpiar);

        JPanel panelConfig = new JPanel(new GridLayout(2, 2, 10, 5));
        panelConfig.add(new JLabel("Clave César:"));
        panelConfig.add(spinnerClave);
        panelConfig.add(new JLabel("Ruido en canal:"));

        JPanel panelRuido = new JPanel(new BorderLayout());
        panelRuido.add(sliderRuido, BorderLayout.CENTER);
        panelRuido.add(etiquetaRuido, BorderLayout.SOUTH);
        panelConfig.add(panelRuido);

        panelSuperior.add(panelEntrada, BorderLayout.NORTH);
        panelSuperior.add(panelConfig, BorderLayout.CENTER);

        // Panel central: Visualización del proceso
        JPanel panelCentral = new JPanel(new BorderLayout());

        // Subpanel de procesamiento
        JPanel panelProcesamiento = new JPanel(new BorderLayout());
        panelProcesamiento.setBorder(BorderFactory.createTitledBorder("🔄 Procesamiento en Tiempo Real"));
        panelProcesamiento.add(new JScrollPane(areaProcesamiento));

        // Subpanel de log
        JPanel panelLog = new JPanel(new BorderLayout());
        panelLog.setBorder(BorderFactory.createTitledBorder("📋 Log del Sistema"));
        panelLog.add(new JScrollPane(areaLog));

        JSplitPane divisorCentral = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelProcesamiento, panelLog);
        divisorCentral.setDividerLocation(250);
        panelCentral.add(divisorCentral);

        // Panel inferior: Estado y progreso
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBorder(BorderFactory.createTitledBorder("📡 Estado del Sistema"));
        panelInferior.add(etiquetaEstado, BorderLayout.CENTER);
        panelInferior.add(barraProgreso, BorderLayout.SOUTH);

        // Ensamblar todo
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        // Botón enviar
        botonEnviar.addActionListener(e -> enviarMensaje());

        // Botón limpiar
        botonLimpiar.addActionListener(e -> limpiarInterfaz());

        // Enter en campo de mensaje
        campoMensaje.addActionListener(e -> enviarMensaje());

        // Cambio en clave de encriptación
        spinnerClave.addChangeListener(e -> {
            int clave = (Integer) spinnerClave.getValue();
            emisor.configurarEncriptacion(clave);
            receptor.configurarDesencriptacion(clave);
            agregarLog("🔑 Clave de encriptación actualizada: " + clave);
        });

        // Cambio en slider de ruido
        sliderRuido.addChangeListener(e -> {
            double ruido = sliderRuido.getValue() / 100.0;
            canal.configurarRuido(ruido);
            etiquetaRuido.setText(String.format("Ruido: %.1f%%", ruido * 100));
        });
    }

    private void inicializarSistema() {
        emisor = new Emisor("Estación Base", this);
        receptor = new Receptor("Terminal Móvil", this);
        canal = new Canal(this);

        agregarLog("🚀 Sistema de telecomunicaciones iniciado");
        agregarLog("📡 " + emisor.obtenerInfoProcesamiento());
        agregarLog("📱 " + receptor.obtenerInfoProcesamiento());
    }

    private void enviarMensaje() {
        String mensaje = campoMensaje.getText().trim();
        if (mensaje.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese un mensaje", "Mensaje vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (trabajadorActual != null && !trabajadorActual.isDone()) {
            JOptionPane.showMessageDialog(this, "Ya hay una transmisión en curso", "Transmisión ocupada", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Deshabilitar controles durante transmisión
        habilitarControles(false);
        limpiarAreas();

        // Crear trabajador para proceso en segundo plano
        trabajadorActual = new SwingWorker<String, String>() {
            @Override
            protected String doInBackground() throws Exception {
                // Procesar mensaje en el emisor
                Mensaje mensajeProcesado = emisor.procesarMensaje(mensaje);

                // Transmitir a través del canal
                Mensaje mensajeTransmitido = canal.transmitir(mensajeProcesado);

                // Procesar en el receptor
                String mensajeFinal = receptor.procesarMensajeRecibido(mensajeTransmitido);

                return mensajeFinal;
            }

            @Override
            protected void done() {
                try {
                    String resultado = get();
                    agregarLog("✅ Transmisión completada exitosamente");
                    agregarLog("📩 Mensaje recibido: \"" + resultado + "\"");

                    // Mostrar resultado
                    JOptionPane.showMessageDialog(SimuladorTelecomunicaciones.this,
                            "Mensaje original: \"" + mensaje + "\"\n" +
                                    "Mensaje recibido: \"" + resultado + "\"\n" +
                                    "Estado: " + (mensaje.equals(resultado) ? "✅ Exitoso" : "⚠️ Con errores"),
                            "Resultado de la Transmisión",
                            mensaje.equals(resultado) ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);

                } catch (Exception e) {
                    agregarLog("❌ Error en transmisión: " + e.getMessage());
                    JOptionPane.showMessageDialog(SimuladorTelecomunicaciones.this,
                            "Error durante la transmisión: " + e.getMessage(),
                            "Error de Transmisión",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    habilitarControles(true);
                    actualizarEstado("Sistema listo para transmisión", 0);
                }
            }
        };

        trabajadorActual.execute();
    }

    private void habilitarControles(boolean habilitar) {
        botonEnviar.setEnabled(habilitar);
        campoMensaje.setEnabled(habilitar);
        spinnerClave.setEnabled(habilitar);
        sliderRuido.setEnabled(habilitar);
    }

    private void limpiarInterfaz() {
        limpiarAreas();
        campoMensaje.setText("");
        campoMensaje.requestFocus();
    }

    private void limpiarAreas() {
        areaProcesamiento.setText("");
        actualizarEstado("Preparando transmisión...", 0);
    }

    private void agregarLog(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            areaLog.append(String.format("[%tT] %s%n", System.currentTimeMillis(), mensaje));
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
        });
    }

    private void actualizarEstado(String estado, int progreso) {
        SwingUtilities.invokeLater(() -> {
            etiquetaEstado.setText(estado);
            barraProgreso.setValue(progreso);
        });
    }

    @Override
    public void onProcesoActualizado(String etapa, String contenido, String descripcion) {
        SwingUtilities.invokeLater(() -> {
            // Actualizar área de procesamiento
            areaProcesamiento.append(String.format("🔸 %s: %s%n", etapa, descripcion));
            if (!contenido.isEmpty() && contenido.length() <= 100) {
                areaProcesamiento.append(String.format("   └─ %s%n", contenido));
            }
            areaProcesamiento.append("\n");
            areaProcesamiento.setCaretPosition(areaProcesamiento.getDocument().getLength());

            // Actualizar estado y progreso
            actualizarEstado(descripcion, calcularProgreso(etapa));

            // Log detallado
            agregarLog(String.format("%s - %s", etapa, descripcion));
        });
    }

    private int calcularProgreso(String etapa) {
        return switch (etapa) {
            case "INICIO" -> 5;
            case "CODIFICACION_INICIO" -> 10;
            case "CODIFICACION" -> 20;
            case "CODIFICACION_COMPLETA" -> 30;
            case "ENCRIPTACION_INICIO" -> 35;
            case "ENCRIPTACION" -> 45;
            case "ENCRIPTACION_COMPLETA" -> 50;
            case "TRANSMISION" -> 60;
            case "TRANSMISION_COMPLETA" -> 65;
            case "DESENCRIPTACION_INICIO" -> 70;
            case "DESENCRIPTACION" -> 80;
            case "DESENCRIPTACION_COMPLETA" -> 85;
            case "DECODIFICACION_INICIO" -> 87;
            case "DECODIFICACION" -> 95;
            case "DECODIFICACION_COMPLETA", "RECEPCION_COMPLETA" -> 100;
            default -> barraProgreso.getValue();
        };
    }

    public static void main(String[] args) {
        // Configurar Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            SimuladorTelecomunicaciones simulador = new SimuladorTelecomunicaciones();
            simulador.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            simulador.setSize(900, 700);
            simulador.setLocationRelativeTo(null);
            simulador.setVisible(true);

            // Mensaje de bienvenida
            JOptionPane.showMessageDialog(simulador,
                    "¡Bienvenido al Simulador de Telecomunicaciones!\n\n" +
                            "Este programa simula el proceso completo de transmisión:\n" +
                            "1. Codificación ASCII → Binario\n" +
                            "2. Encriptación César\n" +
                            "3. Transmisión por canal (con posible ruido)\n" +
                            "4. Desencriptación\n" +
                            "5. Decodificación Binario → ASCII\n\n" +
                            "¡Ingresa un mensaje y presiona Enviar!",
                    "Simulador ISC - Telecomunicaciones",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }
}
