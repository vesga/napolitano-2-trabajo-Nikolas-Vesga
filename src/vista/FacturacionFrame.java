package vista;

import dao.CuentaDAO;
import modelo.Cuenta;
import modelo.Item;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FacturacionFrame extends JFrame {

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private DefaultTableModel model;
    private JTable table;
    private JTextArea txtDetalle;

    public FacturacionFrame() {
        EstiloUI.configurarFrame(this, "Facturacion - Napolitano", 950, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(EstiloUI.FONDO_OSCURO);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(EstiloUI.FONDO_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, EstiloUI.ACENTO_VERDE),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblTitulo = EstiloUI.crearTitulo("Historial de Facturacion");
        header.add(lblTitulo, BorderLayout.WEST);

        // Tabla de cuentas cerradas
        model = new DefaultTableModel(new Object[]{"ID", "Mesa", "Fecha Cierre", "Subtotal", "Impuesto", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        EstiloUI.estilizarTabla(table);
        JScrollPane sp = EstiloUI.crearScrollPane(table);

        // Detalle de factura
        JPanel detallePanel = EstiloUI.crearPanelCard();
        detallePanel.setLayout(new BorderLayout());
        detallePanel.setPreferredSize(new Dimension(350, 0));

        JLabel lblDetalle = EstiloUI.crearSubtitulo("Detalle de Factura");
        txtDetalle = new JTextArea();
        txtDetalle.setEditable(false);
        txtDetalle.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtDetalle.setBackground(EstiloUI.FONDO_OSCURO);
        txtDetalle.setForeground(EstiloUI.TEXTO_PRINCIPAL);
        txtDetalle.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane spDetalle = new JScrollPane(txtDetalle);
        spDetalle.setBorder(BorderFactory.createLineBorder(EstiloUI.BORDE_SUTIL));

        detallePanel.add(lblDetalle, BorderLayout.NORTH);
        detallePanel.add(spDetalle, BorderLayout.CENTER);

        // Body
        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setBackground(EstiloUI.FONDO_OSCURO);
        body.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        body.add(sp, BorderLayout.CENTER);
        body.add(detallePanel, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        // Listener
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                mostrarDetalle(id);
            }
        });

        cargarFacturas();
    }

    private void cargarFacturas() {
        model.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        List<Cuenta> cuentas = cuentaDAO.listarTodas();
        for (Cuenta c : cuentas) {
            if (!c.isCerrada()) continue;
            model.addRow(new Object[]{
                c.getId(),
                "Mesa " + c.getMesaId(),
                c.getFechaCierre() != null ? c.getFechaCierre().format(fmt) : "-",
                String.format("$%,.0f", c.getSubtotal()),
                String.format("$%,.0f", c.getImpuesto()),
                String.format("$%,.0f", c.getTotal())
            });
        }
    }

    private void mostrarDetalle(int cuentaId) {
        List<Item> items = cuentaDAO.listarItems(cuentaId);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        List<Cuenta> todas = cuentaDAO.listarTodas();
        Cuenta cuenta = null;
        for (Cuenta c : todas) {
            if (c.getId() == cuentaId) { cuenta = c; break; }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         RESTAURANTE NAPOLITANO\n");
        sb.append("         Factura #").append(cuentaId).append("\n");
        sb.append("========================================\n\n");

        if (cuenta != null) {
            sb.append("Mesa: ").append(cuenta.getMesaId()).append("\n");
            if (cuenta.getFechaApertura() != null)
                sb.append("Apertura: ").append(cuenta.getFechaApertura().format(fmt)).append("\n");
            if (cuenta.getFechaCierre() != null)
                sb.append("Cierre:   ").append(cuenta.getFechaCierre().format(fmt)).append("\n");
        }

        sb.append("\n----------------------------------------\n");
        sb.append(String.format("%-20s %4s %10s\n", "Producto", "Cant", "Subtotal"));
        sb.append("----------------------------------------\n");

        for (Item it : items) {
            sb.append(String.format("%-20s %4d %10s\n",
                truncar(it.getProductoNombre(), 20),
                it.getCantidad(),
                String.format("$%,.0f", it.getSubtotal())));
        }

        sb.append("----------------------------------------\n");
        if (cuenta != null) {
            sb.append(String.format("%-25s %10s\n", "Subtotal:", String.format("$%,.0f", cuenta.getSubtotal())));
            sb.append(String.format("%-25s %10s\n", "Impuesto (19%):", String.format("$%,.0f", cuenta.getImpuesto())));
            sb.append("========================================\n");
            sb.append(String.format("%-25s %10s\n", "TOTAL:", String.format("$%,.0f", cuenta.getTotal())));
        }
        sb.append("========================================\n");
        sb.append("\n    Gracias por su visita!\n");

        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    private String truncar(String s, int max) {
        return s.length() > max ? s.substring(0, max - 2) + ".." : s;
    }
}
