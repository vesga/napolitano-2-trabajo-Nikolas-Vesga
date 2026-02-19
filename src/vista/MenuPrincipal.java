package vista;

import dao.CuentaDAO;
import dao.CierreDAO; 
import modelo.Usuario;
import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MenuPrincipal extends JFrame {

    private final Usuario usuario;
    private final CuentaDAO cuentaDAO = new CuentaDAO();

    public MenuPrincipal(Usuario usuario) {
        this.usuario = usuario;
        
        // --- PARCHE DE ESTILO PARA DIÁLOGOS ---
        // Esto intenta forzar a Java a usar estilos personalizados antes de cargar Windows
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            personalizarOptionPane();
            // Volvemos al sistema después de configurar los botones para no romper el resto de la app
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            personalizarOptionPane(); // Re-aplicamos sobre el sistema
        } catch (Exception e) {
            personalizarOptionPane();
        }

        EstiloUI.configurarFrame(this, "Napolitano POS", 900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
    }

    private void personalizarOptionPane() {
        // Colores de fondo del panel
        UIManager.put("OptionPane.background", EstiloUI.FONDO_PANEL);
        UIManager.put("Panel.background", EstiloUI.FONDO_PANEL);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        
        // --- ESTILO DE BOTONES (Forzado) ---
        Color grisOscuro = new Color(45, 45, 45);
        UIManager.put("Button.background", grisOscuro);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 12));
        
        // Borde sólido para matar el degradado de Windows
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(EstiloUI.ACENTO_ROJO, 1),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        
        // Color al hacer click y quitar cerco de enfoque
        UIManager.put("Button.select", new Color(70, 70, 70));
        UIManager.put("Button.focus", new Color(0,0,0,0));
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(EstiloUI.FONDO_OSCURO);

        // ===== HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(EstiloUI.FONDO_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, EstiloUI.ACENTO_ROJO),
            BorderFactory.createEmptyBorder(15, 25, 15, 25)
        ));

        JLabel lblTitulo = new JLabel("NAPOLITANO");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(EstiloUI.ACENTO_DORADO);

        JLabel lblSubtitulo = new JLabel("  Punto de Venta");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(EstiloUI.TEXTO_SECUNDARIO);

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerLeft.setOpaque(false);
        headerLeft.add(lblTitulo);
        headerLeft.add(lblSubtitulo);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        JLabel lblUsuario = new JLabel("Sesion: " + usuario.getUsername().toUpperCase()
            + " (" + usuario.getRol() + ")");
        lblUsuario.setFont(EstiloUI.FUENTE_NORMAL);
        lblUsuario.setForeground(EstiloUI.TEXTO_SECUNDARIO);

        JButton btnSalir = EstiloUI.crearBoton("Cerrar Sesion", new Color(100, 40, 40));
        btnSalir.setPreferredSize(new Dimension(140, 35));
        btnSalir.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        headerRight.add(lblUsuario);
        headerRight.add(btnSalir);

        header.add(headerLeft, BorderLayout.WEST);
        header.add(headerRight, BorderLayout.EAST);

        // ===== DASHBOARD INFO =====
        JPanel dashPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        dashPanel.setBackground(EstiloUI.FONDO_OSCURO);
        dashPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 5, 25));

        int cuentasAbiertas = cuentaDAO.getCuentasAbiertasCount();
        double ventasHoy = cuentaDAO.getTotalVentasHoy();

        dashPanel.add(crearInfoCard("Cuentas Abiertas", String.valueOf(cuentasAbiertas), EstiloUI.ACENTO_AZUL));
        dashPanel.add(crearInfoCard("Ventas Hoy", String.format("$%,.0f", ventasHoy), EstiloUI.ACENTO_VERDE));

        // ===== BOTONES MODULOS =====
        JPanel center = new JPanel(new GridLayout(0, 2, 20, 20));
        center.setBackground(EstiloUI.FONDO_OSCURO);
        center.setBorder(BorderFactory.createEmptyBorder(20, 50, 40, 50));

        center.add(crearBotonModulo("Mesas", "Administrar mesas del restaurante", EstiloUI.ACENTO_AZUL,
            () -> new MesasFrame().setVisible(true)));

        center.add(crearBotonModulo("Productos", "Menu y precios del restaurante", EstiloUI.ACENTO_DORADO,
            () -> new ProductosFrame().setVisible(true)));

        center.add(crearBotonModulo("Cuentas", "Abrir y gestionar cuentas", EstiloUI.ACENTO_ROJO,
            () -> new CuentasFrame(usuario).setVisible(true)));

        center.add(crearBotonModulo("Facturacion", "Historial de facturas", EstiloUI.ACENTO_VERDE,
            () -> new FacturacionFrame().setVisible(true)));

        center.add(crearBotonModulo("Reportes", "Estadisticas y ventas", new Color(156, 100, 200),
            () -> new ReportesFrame().setVisible(true)));

        center.add(crearBotonModulo("Usuarios", "Gestionar usuarios del sistema",
            new Color(100, 149, 237),
            () -> {
                if ("admin".equals(usuario.getRol())) {
                    new UsuariosFrame().setVisible(true);
                } else {
                    mostrarMensajePersonalizado("Solo administradores pueden acceder", "Sin permisos");
                }
            }));

        center.add(crearBotonModulo("Cierre de Caja", "Realizar el corte del día", 
            new Color(255, 127, 39), 
            () -> {
                if ("admin".equals(usuario.getRol()) || "cajero".equals(usuario.getRol())) {
                    ejecutarCierreCaja();
                } else {
                    mostrarMensajePersonalizado("Solo cajeros o admin pueden cerrar caja", "Acceso Denegado");
                }
            }));

        root.add(header, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout());
        bodyPanel.setBackground(EstiloUI.FONDO_OSCURO);
        
        JScrollPane scroll = new JScrollPane(center);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        
        bodyPanel.add(dashPanel, BorderLayout.NORTH);
        bodyPanel.add(scroll, BorderLayout.CENTER);

        root.add(bodyPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void ejecutarCierreCaja() {
        CierreDAO daoCierre = new CierreDAO();
        double[] resumen = daoCierre.obtenerResumenVentasHoy();
        double totalVentas = resumen[0];
        int totalCuentas = (int) resumen[1];

        if (totalCuentas == 0) {
            mostrarMensajePersonalizado("No hay ventas cerradas el día de hoy.", "Sin datos");
            return;
        }

        JPanel panelInputs = new JPanel(new GridLayout(4, 1, 5, 5));
        panelInputs.setBackground(EstiloUI.FONDO_PANEL);
        panelInputs.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblAp = new JLabel("Monto de Apertura (Base):");
        lblAp.setForeground(Color.WHITE);
        lblAp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JTextField txtApertura = new JTextField("0.00");
        estilizarTextField(txtApertura);

        JLabel lblReal = new JLabel("Efectivo Físico en Caja:");
        lblReal.setForeground(Color.WHITE);
        lblReal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JTextField txtMontoReal = new JTextField();
        estilizarTextField(txtMontoReal);

        panelInputs.add(lblAp); panelInputs.add(txtApertura);
        panelInputs.add(lblReal); panelInputs.add(txtMontoReal);

        int result = JOptionPane.showConfirmDialog(this, panelInputs, 
                "Arqueo de Caja", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                double ap = Double.parseDouble(txtApertura.getText());
                double real = Double.parseDouble(txtMontoReal.getText());
                double esp = ap + totalVentas;
                double dif = real - esp;

                mostrarResumenFinal(ap, totalVentas, real, esp, dif, totalCuentas, daoCierre);
            } catch (NumberFormatException e) {
                mostrarMensajePersonalizado("Por favor, ingrese solo números.", "Error");
            }
        }
    }

    private void mostrarResumenFinal(double ap, double vtas, double real, double esp, double dif, int cant, CierreDAO dao) {
        String colorDif = (dif >= 0) ? "#4CAF50" : "#FF5252";
        String estado = (dif == 0) ? "¡CAJA CUADRADA!" : (dif < 0) ? "FALTA DINERO" : "SOBRA DINERO";

        String htmlResumen = "<html><body style='width: 300px; color:white; font-family:Segoe UI;'>"
                + "<h2 style='color:#D4AF37; text-align:center;'>RESUMEN FINAL</h2>"
                + "<p>Ventas Hoy: <b style='float:right;'>$" + String.format("%.2f", vtas) + "</b></p>"
                + "<p>Base Apertura: <b style='float:right;'>$" + String.format("%.2f", ap) + "</b></p>"
                + "<hr><p style='font-size:14px;'>Debe haber: <b>$" + String.format("%.2f", esp) + "</b></p>"
                + "<h2 style='color:" + colorDif + "; text-align:center;'>Diferencia: $" + String.format("%.2f", dif) + "</h2>"
                + "<p style='text-align:center; color:" + colorDif + ";'><b>" + estado + "</b></p>"
                + "<p style='text-align:center;'>¿Confirmar y Generar Ticket?</p>"
                + "</body></html>";

        int confirmar = JOptionPane.showConfirmDialog(this, new JLabel(htmlResumen), 
                "Confirmar Cierre", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (confirmar == JOptionPane.YES_OPTION) {
            if (dao.registrarCierre(usuario.getId(), ap, vtas, real, cant)) {
                mostrarTicketEnVentana(ap, vtas, real, esp, dif, cant);
            }
        }
    }

    private void mostrarTicketEnVentana(double ap, double vtas, double real, double esp, double dif, int cant) {
        DateTimeFormatter dtfArchivo = DateTimeFormatter.ofPattern("yyyyMMdd_HHmm");
        DateTimeFormatter dtfTicket = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String ahora = LocalDateTime.now().format(dtfTicket);
        String nombreArchivo = "Corte_" + LocalDateTime.now().format(dtfArchivo) + ".txt";

        String contenidoTxt = "      NAPOLITANO RESTAURANTE\n"
                            + "        CORTE DE CAJA DIARIO\n"
                            + "----------------------------------\n"
                            + "Fecha:   " + ahora + "\n"
                            + "Cajero:  " + usuario.getUsername().toUpperCase() + "\n"
                            + "----------------------------------\n"
                            + "Ventas:  $" + String.format("%.2f", vtas) + "\n"
                            + "Base:    $" + String.format("%.2f", ap) + "\n"
                            + "----------------------------------\n"
                            + "SISTEMA: $" + String.format("%.2f", esp) + "\n"
                            + "FISICO:  $" + String.format("%.2f", real) + "\n"
                            + "DIFER.:  $" + String.format("%.2f", dif) + "\n"
                            + "----------------------------------\n"
                            + "      CIERRE FINALIZADO OK\n";

        try (FileWriter writer = new FileWriter(nombreArchivo)) {
            writer.write(contenidoTxt);
        } catch (IOException e) {
            System.err.println("No se pudo guardar el ticket: " + e.getMessage());
        }

        String ticketHtml = "<html><body style='background-color:white; color:black; padding:20px; font-family:Monospaced;'>"
                + "<center><b>NAPOLITANO RESTAURANTE</b><br>"
                + "Corte de Caja Diario<br>"
                + "-------------------------<br></center>"
                + "Fecha:  " + ahora + "<br>"
                + "Cajero: " + usuario.getUsername().toUpperCase() + "<br>"
                + "-------------------------<br>"
                + "Ventas:   $" + String.format("%.2f", vtas) + "<br>"
                + "Apertura: $" + String.format("%.2f", ap) + "<br>"
                + "-------------------------<br>"
                + "<b>SISTEMA:  $" + String.format("%.2f", esp) + "</b><br>"
                + "<b>FISICO:   $" + String.format("%.2f", real) + "</b><br>"
                + "-------------------------<br>"
                + "<b>DIFER.:   $" + String.format("%.2f", dif) + "</b><br><br>"
                + "<center><b>*** ARCHIVO GUARDADO ***</b><br>"
                + "<small>"+nombreArchivo+"</small></center>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, new JLabel(ticketHtml), "Cierre Exitoso", JOptionPane.PLAIN_MESSAGE);
        
        this.dispose();
        new LoginFrame().setVisible(true);
    }

    private void mostrarMensajePersonalizado(String msj, String titulo) {
        JLabel label = new JLabel("<html><div style='color:white; font-family:Segoe UI;'>" + msj + "</div></html>");
        JOptionPane.showMessageDialog(this, label, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private void estilizarTextField(JTextField field) {
        field.setBackground(EstiloUI.FONDO_OSCURO);
        field.setForeground(Color.WHITE);
        field.setCaretColor(EstiloUI.ACENTO_DORADO);
        field.setFont(new Font("Segoe UI", Font.BOLD, 16));
        field.setBorder(BorderFactory.createLineBorder(EstiloUI.ACENTO_ROJO, 1));
    }

    private JButton crearBotonModulo(String titulo, String descripcion, Color color, Runnable action) {
        JButton btn = new JButton() {
            private boolean hover = false;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? EstiloUI.FONDO_CARD.brighter() : EstiloUI.FONDO_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                if (hover) {
                    g2.setColor(color);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
                }
                g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), 5, 4, 4);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                g2.setColor(EstiloUI.TEXTO_PRINCIPAL);
                g2.drawString(titulo, 20, 45);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.setColor(EstiloUI.TEXTO_SECUNDARIO);
                g2.drawString(descripcion, 20, 68);
                g2.dispose();
            }
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); }
                });
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false); btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel crearInfoCard(String label, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(EstiloUI.FONDO_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(EstiloUI.BORDE_SUTIL, 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        JLabel lblVal = new JLabel(value);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblVal.setForeground(color);
        JLabel lblLab = new JLabel(label);
        lblLab.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLab.setForeground(EstiloUI.TEXTO_SECUNDARIO);
        card.add(lblVal); card.add(lblLab);
        return card;
    }
}