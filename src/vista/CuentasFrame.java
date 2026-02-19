package vista;

import dao.CuentaDAO;
import dao.MesaDAO;
import dao.ProductoDAO;
import modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CuentasFrame extends JFrame {

    private static final double TASA_IMPUESTO = 0.19;

    private final CuentaDAO cuentaDAO = new CuentaDAO();
    private final MesaDAO mesaDAO = new MesaDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final Usuario usuario;

    private DefaultTableModel modelCuentas;
    private DefaultTableModel modelItems;
    private JTable tableCuentas;
    private JTable tableItems;
    private JComboBox<String> cbMesas;
    private JComboBox<String> cbProductos;
    private JTextField tfCantidad;
    private JLabel lblSubtotal, lblImpuesto, lblTotal;

    private List<Mesa> mesasDisponibles;
    private List<Producto> productosDisponibles;
    private Cuenta cuentaActual;

    public CuentasFrame(Usuario usuario) {
        this.usuario = usuario;
        EstiloUI.configurarFrame(this, "Cuentas - Napolitano", 1050, 620);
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
            BorderFactory.createMatteBorder(0, 0, 2, 0, EstiloUI.ACENTO_ROJO),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblTitulo = EstiloUI.crearTitulo("Gestion de Cuentas");
        header.add(lblTitulo, BorderLayout.WEST);

        // ===== LEFT: Lista de cuentas abiertas =====
        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        leftPanel.setBackground(EstiloUI.FONDO_OSCURO);
        leftPanel.setPreferredSize(new Dimension(320, 0));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JLabel lblCuentas = EstiloUI.crearSubtitulo("Cuentas Abiertas");
        modelCuentas = new DefaultTableModel(new Object[]{"ID", "Mesa", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableCuentas = new JTable(modelCuentas);
        EstiloUI.estilizarTabla(tableCuentas);
        JScrollPane spCuentas = EstiloUI.crearScrollPane(tableCuentas);

        // Abrir nueva cuenta
        JPanel panelNueva = EstiloUI.crearPanelCard();
        panelNueva.setLayout(new BoxLayout(panelNueva, BoxLayout.Y_AXIS));

        JLabel lblMesa = EstiloUI.crearLabel("Mesa:");
        lblMesa.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbMesas = EstiloUI.crearComboBox();
        cbMesas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbMesas.setAlignmentX(Component.LEFT_ALIGNMENT);
        cargarMesas();

        JButton btnAbrir = EstiloUI.crearBotonVerde("Abrir Nueva Cuenta");
        btnAbrir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAbrir.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAbrir.addActionListener(e -> abrirCuenta());

        panelNueva.add(lblMesa);
        panelNueva.add(Box.createVerticalStrut(6));
        panelNueva.add(cbMesas);
        panelNueva.add(Box.createVerticalStrut(10));
        panelNueva.add(btnAbrir);

        leftPanel.add(lblCuentas, BorderLayout.NORTH);
        leftPanel.add(spCuentas, BorderLayout.CENTER);
        leftPanel.add(panelNueva, BorderLayout.SOUTH);

        // ===== RIGHT: Detalle de cuenta =====
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBackground(EstiloUI.FONDO_OSCURO);

        // Agregar items
        JPanel panelAgregar = EstiloUI.crearPanelCard();
        panelAgregar.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JLabel lblProd = EstiloUI.crearLabel("Producto:");
        cbProductos = EstiloUI.crearComboBox();
        cbProductos.setPreferredSize(new Dimension(250, 36));
        cargarProductos();

        JLabel lblCant = EstiloUI.crearLabel("Cant:");
        tfCantidad = EstiloUI.crearCampoTexto();
        tfCantidad.setText("1");
        tfCantidad.setPreferredSize(new Dimension(60, 36));

        JButton btnAgregarItem = EstiloUI.crearBotonVerde("Agregar");
        btnAgregarItem.setPreferredSize(new Dimension(110, 38));
        btnAgregarItem.addActionListener(e -> agregarItem());

        JButton btnEliminarItem = EstiloUI.crearBotonPrimario("Quitar");
        btnEliminarItem.setPreferredSize(new Dimension(100, 38));
        btnEliminarItem.addActionListener(e -> eliminarItem());

        panelAgregar.add(lblProd);
        panelAgregar.add(cbProductos);
        panelAgregar.add(lblCant);
        panelAgregar.add(tfCantidad);
        panelAgregar.add(btnAgregarItem);
        panelAgregar.add(btnEliminarItem);

        // Tabla items
        modelItems = new DefaultTableModel(new Object[]{"ID", "Producto", "Cant", "Precio Unit", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableItems = new JTable(modelItems);
        EstiloUI.estilizarTabla(tableItems);
        JScrollPane spItems = EstiloUI.crearScrollPane(tableItems);

        // Totales y cerrar
        JPanel panelTotales = EstiloUI.crearPanelCard();
        panelTotales.setLayout(new BorderLayout());

        JPanel totalesInfo = new JPanel(new GridLayout(3, 2, 10, 5));
        totalesInfo.setOpaque(false);

        totalesInfo.add(EstiloUI.crearLabel("Subtotal:"));
        lblSubtotal = new JLabel("$0");
        lblSubtotal.setFont(EstiloUI.FUENTE_NORMAL);
        lblSubtotal.setForeground(EstiloUI.TEXTO_PRINCIPAL);
        totalesInfo.add(lblSubtotal);

        totalesInfo.add(EstiloUI.crearLabel("Impuesto (19%):"));
        lblImpuesto = new JLabel("$0");
        lblImpuesto.setFont(EstiloUI.FUENTE_NORMAL);
        lblImpuesto.setForeground(EstiloUI.TEXTO_SECUNDARIO);
        totalesInfo.add(lblImpuesto);

        totalesInfo.add(EstiloUI.crearLabel("TOTAL:"));
        lblTotal = new JLabel("$0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotal.setForeground(EstiloUI.ACENTO_DORADO);
        totalesInfo.add(lblTotal);

        JButton btnCerrar = EstiloUI.crearBotonPrimario("Cerrar Cuenta");
        btnCerrar.setPreferredSize(new Dimension(160, 45));
        btnCerrar.addActionListener(e -> cerrarCuenta());

        panelTotales.add(totalesInfo, BorderLayout.CENTER);
        panelTotales.add(btnCerrar, BorderLayout.EAST);

        rightPanel.add(panelAgregar, BorderLayout.NORTH);
        rightPanel.add(spItems, BorderLayout.CENTER);
        rightPanel.add(panelTotales, BorderLayout.SOUTH);

        // Body
        JPanel body = new JPanel(new BorderLayout(0, 0));
        body.setBackground(EstiloUI.FONDO_OSCURO);
        body.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        body.add(leftPanel, BorderLayout.WEST);
        body.add(rightPanel, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        // Listener seleccion de cuenta
        tableCuentas.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = tableCuentas.getSelectedRow();
            if (row >= 0) {
                int id = (int) modelCuentas.getValueAt(row, 0);
                seleccionarCuenta(id);
            }
        });

        refreshCuentas();
    }

    private void cargarMesas() {
        mesasDisponibles = mesaDAO.listarDisponibles();
        cbMesas.removeAllItems();
        for (Mesa m : mesasDisponibles) {
            cbMesas.addItem("Mesa " + m.getId() + " (cap: " + m.getCapacidad() + ")");
        }
    }

    private void cargarProductos() {
        productosDisponibles = productoDAO.listarDisponibles();
        cbProductos.removeAllItems();
        for (Producto p : productosDisponibles) {
            cbProductos.addItem(p.getNombre() + " - $" + String.format("%,.0f", p.getPrecio()));
        }
    }

    private void refreshCuentas() {
        modelCuentas.setRowCount(0);
        List<Cuenta> cuentas = cuentaDAO.listarAbiertas();
        for (Cuenta c : cuentas) {
            modelCuentas.addRow(new Object[]{c.getId(), "Mesa " + c.getMesaId(), "Abierta"});
        }
        cargarMesas();
    }

    private void seleccionarCuenta(int cuentaId) {
        List<Cuenta> cuentas = cuentaDAO.listarAbiertas();
        cuentaActual = null;
        for (Cuenta c : cuentas) {
            if (c.getId() == cuentaId) {
                cuentaActual = c;
                break;
            }
        }
        refreshItems();
    }

    private void refreshItems() {
        modelItems.setRowCount(0);
        if (cuentaActual == null) {
            actualizarTotales(0, 0, 0);
            return;
        }
        List<Item> items = cuentaDAO.listarItems(cuentaActual.getId());
        double subtotal = 0;
        for (Item it : items) {
            modelItems.addRow(new Object[]{
                it.getId(),
                it.getProductoNombre(),
                it.getCantidad(),
                String.format("$%,.0f", it.getPrecioUnit()),
                String.format("$%,.0f", it.getSubtotal())
            });
            subtotal += it.getSubtotal();
        }
        double impuesto = subtotal * TASA_IMPUESTO;
        double total = subtotal + impuesto;
        actualizarTotales(subtotal, impuesto, total);
    }

    private void actualizarTotales(double subtotal, double impuesto, double total) {
        lblSubtotal.setText(String.format("$%,.0f", subtotal));
        lblImpuesto.setText(String.format("$%,.0f", impuesto));
        lblTotal.setText(String.format("$%,.0f", total));
    }

    private void abrirCuenta() {
        if (cbMesas.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay mesas disponibles");
            return;
        }
        int idx = cbMesas.getSelectedIndex();
        if (idx < 0) return;
        Mesa mesa = mesasDisponibles.get(idx);
        int cuentaId = cuentaDAO.abrirCuenta(mesa.getId(), usuario.getId());
        if (cuentaId > 0) {
            refreshCuentas();
            JOptionPane.showMessageDialog(this, "Cuenta #" + cuentaId + " abierta en Mesa " + mesa.getId());
        } else {
            JOptionPane.showMessageDialog(this, "Error al abrir la cuenta");
        }
    }

    private void agregarItem() {
        if (cuentaActual == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una cuenta primero");
            return;
        }
        int idx = cbProductos.getSelectedIndex();
        if (idx < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto"); return; }
        try {
            int cantidad = Integer.parseInt(tfCantidad.getText().trim());
            if (cantidad <= 0) throw new NumberFormatException();
            Producto prod = productosDisponibles.get(idx);
            cuentaDAO.agregarItem(cuentaActual.getId(), prod.getId(), cantidad, prod.getPrecio());
            refreshItems();
            tfCantidad.setText("1");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cantidad invalida");
        }
    }

    private void eliminarItem() {
        if (cuentaActual == null) { JOptionPane.showMessageDialog(this, "Seleccione una cuenta"); return; }
        int row = tableItems.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un item de la lista"); return; }
        int itemId = (int) modelItems.getValueAt(row, 0);
        cuentaDAO.eliminarItem(itemId);
        refreshItems();
    }

    private void cerrarCuenta() {
        if (cuentaActual == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una cuenta primero");
            return;
        }
        List<Item> items = cuentaDAO.listarItems(cuentaActual.getId());
        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "La cuenta no tiene items");
            return;
        }

        double subtotal = items.stream().mapToDouble(Item::getSubtotal).sum();
        double impuesto = subtotal * TASA_IMPUESTO;
        double total = subtotal + impuesto;

        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("Cerrar cuenta #%d?\n\nSubtotal: $%,.0f\nImpuesto: $%,.0f\nTOTAL: $%,.0f",
                cuentaActual.getId(), subtotal, impuesto, total),
            "Confirmar Cierre", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            cuentaDAO.cerrarCuenta(cuentaActual.getId(), cuentaActual.getMesaId(), subtotal, impuesto, total);
            cuentaActual = null;
            refreshCuentas();
            refreshItems();
            JOptionPane.showMessageDialog(this, "Cuenta cerrada exitosamente");
        }
    }
}
