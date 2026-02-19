package vista;

import dao.CuentaDAO;
import modelo.Cuenta;
import modelo.Item;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportesFrame extends JFrame {

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private DefaultTableModel modelVentas;
    private DefaultTableModel modelProductos;
    private JLabel lblTotalVentas, lblCantCuentas, lblPromedioVenta;

    public ReportesFrame() {
        EstiloUI.configurarFrame(this, "Reportes - Napolitano", 900, 600);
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
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(156, 100, 200)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblTitulo = EstiloUI.crearTitulo("Reportes y Estadisticas");
        header.add(lblTitulo, BorderLayout.WEST);

        // Filtro de fechas
        JPanel filtroPanel = EstiloUI.crearPanelCard();
        filtroPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 5));

        JLabel lblDesde = EstiloUI.crearLabel("Desde (dd/mm/yyyy):");
        JTextField tfDesde = EstiloUI.crearCampoTexto();
        tfDesde.setPreferredSize(new Dimension(120, 36));
        tfDesde.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        JLabel lblHasta = EstiloUI.crearLabel("Hasta:");
        JTextField tfHasta = EstiloUI.crearCampoTexto();
        tfHasta.setPreferredSize(new Dimension(120, 36));
        tfHasta.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        JButton btnFiltrar = EstiloUI.crearBotonPrimario("Generar Reporte");
        btnFiltrar.setPreferredSize(new Dimension(160, 38));
        btnFiltrar.addActionListener(e -> {
            try {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate desde = LocalDate.parse(tfDesde.getText().trim(), fmt);
                LocalDate hasta = LocalDate.parse(tfHasta.getText().trim(), fmt);
                generarReporte(desde.atStartOfDay(), hasta.atTime(LocalTime.MAX));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Formato de fecha invalido. Use dd/MM/yyyy");
            }
        });

        filtroPanel.add(lblDesde);
        filtroPanel.add(tfDesde);
        filtroPanel.add(lblHasta);
        filtroPanel.add(tfHasta);
        filtroPanel.add(btnFiltrar);

        // Cards de resumen
        JPanel resumenPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        resumenPanel.setBackground(EstiloUI.FONDO_OSCURO);

        lblTotalVentas = new JLabel("$0");
        lblCantCuentas = new JLabel("0");
        lblPromedioVenta = new JLabel("$0");

        resumenPanel.add(crearResumenCard("Total Ventas", lblTotalVentas, EstiloUI.ACENTO_VERDE));
        resumenPanel.add(crearResumenCard("Cuentas Cerradas", lblCantCuentas, EstiloUI.ACENTO_AZUL));
        resumenPanel.add(crearResumenCard("Promedio por Cuenta", lblPromedioVenta, EstiloUI.ACENTO_DORADO));

        // Tablas
        JPanel tablasPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        tablasPanel.setBackground(EstiloUI.FONDO_OSCURO);

        // Tabla ventas por dia
        JPanel panelVentas = new JPanel(new BorderLayout(0, 8));
        panelVentas.setBackground(EstiloUI.FONDO_OSCURO);
        panelVentas.add(EstiloUI.crearSubtitulo("Ventas por Dia"), BorderLayout.NORTH);

        modelVentas = new DefaultTableModel(new Object[]{"Fecha", "Cuentas", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableVentas = new JTable(modelVentas);
        EstiloUI.estilizarTabla(tableVentas);
        panelVentas.add(EstiloUI.crearScrollPane(tableVentas), BorderLayout.CENTER);

        // Tabla productos mas vendidos
        JPanel panelProductos = new JPanel(new BorderLayout(0, 8));
        panelProductos.setBackground(EstiloUI.FONDO_OSCURO);
        panelProductos.add(EstiloUI.crearSubtitulo("Productos Mas Vendidos"), BorderLayout.NORTH);

        modelProductos = new DefaultTableModel(new Object[]{"Producto", "Cantidad", "Ingreso"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableProductos = new JTable(modelProductos);
        EstiloUI.estilizarTabla(tableProductos);
        panelProductos.add(EstiloUI.crearScrollPane(tableProductos), BorderLayout.CENTER);

        tablasPanel.add(panelVentas);
        tablasPanel.add(panelProductos);

        // Body
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(EstiloUI.FONDO_OSCURO);
        body.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topBody = new JPanel(new BorderLayout(0, 10));
        topBody.setBackground(EstiloUI.FONDO_OSCURO);
        topBody.add(filtroPanel, BorderLayout.NORTH);
        topBody.add(resumenPanel, BorderLayout.SOUTH);

        body.add(topBody, BorderLayout.NORTH);
        body.add(tablasPanel, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        // Reporte del dia por defecto
        generarReporte(LocalDate.now().atStartOfDay(), LocalDate.now().atTime(LocalTime.MAX));
    }

    private void generarReporte(LocalDateTime desde, LocalDateTime hasta) {
        List<Cuenta> cuentas = cuentaDAO.listarCerradasEntreFechas(desde, hasta);

        double totalVentas = 0;
        Map<String, int[]> ventasPorDia = new HashMap<>();
        Map<String, double[]> productoStats = new HashMap<>();

        DateTimeFormatter fmtDia = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Cuenta c : cuentas) {
            totalVentas += c.getTotal();

            String dia = c.getFechaCierre() != null ? c.getFechaCierre().format(fmtDia) : "Sin fecha";
            ventasPorDia.computeIfAbsent(dia, k -> new int[]{0});
            ventasPorDia.get(dia)[0]++;

            List<Item> items = cuentaDAO.listarItems(c.getId());
            for (Item it : items) {
                productoStats.computeIfAbsent(it.getProductoNombre(), k -> new double[]{0, 0});
                productoStats.get(it.getProductoNombre())[0] += it.getCantidad();
                productoStats.get(it.getProductoNombre())[1] += it.getSubtotal();
            }
        }

        // Resumen
        lblTotalVentas.setText(String.format("$%,.0f", totalVentas));
        lblCantCuentas.setText(String.valueOf(cuentas.size()));
        lblPromedioVenta.setText(cuentas.isEmpty() ? "$0" :
            String.format("$%,.0f", totalVentas / cuentas.size()));

        // Tabla ventas por dia
        modelVentas.setRowCount(0);
        Map<String, Double> totalPorDia = new HashMap<>();
        for (Cuenta c : cuentas) {
            String dia = c.getFechaCierre() != null ? c.getFechaCierre().format(fmtDia) : "Sin fecha";
            totalPorDia.merge(dia, c.getTotal(), Double::sum);
        }
        for (Map.Entry<String, int[]> entry : ventasPorDia.entrySet()) {
            modelVentas.addRow(new Object[]{
                entry.getKey(),
                entry.getValue()[0],
                String.format("$%,.0f", totalPorDia.getOrDefault(entry.getKey(), 0.0))
            });
        }

        // Tabla productos
        modelProductos.setRowCount(0);
        productoStats.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0]))
            .forEach(entry -> {
                modelProductos.addRow(new Object[]{
                    entry.getKey(),
                    (int) entry.getValue()[0],
                    String.format("$%,.0f", entry.getValue()[1])
                });
            });
    }

    private JPanel crearResumenCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(EstiloUI.FONDO_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(EstiloUI.BORDE_SUTIL, 1),
            BorderFactory.createEmptyBorder(12, 25, 12, 25)
        ));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLabel.setForeground(EstiloUI.TEXTO_SECUNDARIO);

        card.add(valueLabel);
        card.add(lblLabel);
        return card;
    }
}
