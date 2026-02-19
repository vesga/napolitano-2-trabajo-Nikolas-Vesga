package vista;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class EstiloUI {

    // Paleta de colores - Restaurante Italiano elegante
    public static final Color FONDO_OSCURO      = new Color(30, 30, 30);
    public static final Color FONDO_PANEL       = new Color(40, 40, 40);
    public static final Color FONDO_CARD        = new Color(50, 50, 50);
    public static final Color BORDE_SUTIL       = new Color(70, 70, 70);
    public static final Color TEXTO_PRINCIPAL   = new Color(240, 240, 240);
    public static final Color TEXTO_SECUNDARIO  = new Color(170, 170, 170);
    public static final Color ACENTO_ROJO       = new Color(200, 50, 50);
    public static final Color ACENTO_ROJO_HOVER = new Color(230, 70, 70);
    public static final Color ACENTO_VERDE      = new Color(46, 160, 67);
    public static final Color ACENTO_DORADO     = new Color(212, 175, 55);
    public static final Color ACENTO_AZUL       = new Color(58, 134, 255);
    public static final Color CAMPO_FONDO       = new Color(60, 60, 60);
    public static final Color TABLA_FILA_PAR    = new Color(45, 45, 45);
    public static final Color TABLA_FILA_IMPAR  = new Color(38, 38, 38);
    public static final Color TABLA_SELECCION   = new Color(200, 50, 50, 80);

    // Fuentes
    public static final Font FUENTE_TITULO    = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FUENTE_NORMAL    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FUENTE_BOTON     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_CAMPO     = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FUENTE_TABLA     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_HEADER    = new Font("Segoe UI", Font.BOLD, 13);

    public static JButton crearBoton(String texto, Color colorFondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(colorFondo.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(colorFondo.brighter());
                } else {
                    g2.setColor(colorFondo);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FUENTE_BOTON);
        btn.setForeground(TEXTO_PRINCIPAL);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 40));
        return btn;
    }

    public static JButton crearBotonPrimario(String texto) {
        return crearBoton(texto, ACENTO_ROJO);
    }

    public static JButton crearBotonSecundario(String texto) {
        return crearBoton(texto, FONDO_CARD);
    }

    public static JButton crearBotonVerde(String texto) {
        return crearBoton(texto, ACENTO_VERDE);
    }

    public static JButton crearBotonDorado(String texto) {
        return crearBoton(texto, new Color(160, 130, 30));
    }

    public static JTextField crearCampoTexto() {
        JTextField tf = new JTextField();
        tf.setFont(FUENTE_CAMPO);
        tf.setBackground(CAMPO_FONDO);
        tf.setForeground(TEXTO_PRINCIPAL);
        tf.setCaretColor(TEXTO_PRINCIPAL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_SUTIL, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(200, 36));
        return tf;
    }

    public static JPasswordField crearCampoPassword() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(FUENTE_CAMPO);
        pf.setBackground(CAMPO_FONDO);
        pf.setForeground(TEXTO_PRINCIPAL);
        pf.setCaretColor(TEXTO_PRINCIPAL);
        pf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_SUTIL, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        pf.setPreferredSize(new Dimension(200, 36));
        return pf;
    }

    public static JComboBox<String> crearComboBox() {
        JComboBox<String> cb = new JComboBox<>();
        cb.setFont(FUENTE_CAMPO);
        cb.setBackground(CAMPO_FONDO);
        cb.setForeground(TEXTO_PRINCIPAL);
        cb.setBorder(BorderFactory.createLineBorder(BORDE_SUTIL, 1));
        return cb;
    }

    public static JLabel crearLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FUENTE_NORMAL);
        label.setForeground(TEXTO_SECUNDARIO);
        return label;
    }

    public static JLabel crearTitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FUENTE_TITULO);
        label.setForeground(TEXTO_PRINCIPAL);
        return label;
    }

    public static JLabel crearSubtitulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(FUENTE_SUBTITULO);
        label.setForeground(ACENTO_DORADO);
        return label;
    }

    public static void estilizarTabla(JTable table) {
        table.setFont(FUENTE_TABLA);
        table.setBackground(TABLA_FILA_IMPAR);
        table.setForeground(TEXTO_PRINCIPAL);
        table.setSelectionBackground(TABLA_SELECCION);
        table.setSelectionForeground(TEXTO_PRINCIPAL);
        table.setGridColor(BORDE_SUTIL);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        // Renderer para filas alternadas
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? TABLA_FILA_PAR : TABLA_FILA_IMPAR);
                } else {
                    c.setBackground(TABLA_SELECCION);
                }
                c.setForeground(TEXTO_PRINCIPAL);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        // Header
        JTableHeader header = table.getTableHeader();
        header.setFont(FUENTE_HEADER);
        header.setBackground(FONDO_OSCURO);
        header.setForeground(ACENTO_DORADO);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACENTO_ROJO));
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                c.setBackground(FONDO_OSCURO);
                c.setForeground(ACENTO_DORADO);
                setFont(FUENTE_HEADER);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, ACENTO_ROJO),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)
                ));
                return c;
            }
        });
    }

    public static JScrollPane crearScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(FONDO_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(BORDE_SUTIL, 1));
        return sp;
    }

    public static JPanel crearPanelCard() {
        JPanel panel = new JPanel();
        panel.setBackground(FONDO_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDE_SUTIL, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        return panel;
    }

    public static void configurarFrame(JFrame frame, String titulo, int ancho, int alto) {
        frame.setTitle(titulo);
        frame.setSize(ancho, alto);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(FONDO_OSCURO);
    }

    public static Border crearBordeSeccion(String titulo) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDE_SUTIL, 1),
                titulo,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                FUENTE_SUBTITULO,
                ACENTO_DORADO
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );
    }
}
