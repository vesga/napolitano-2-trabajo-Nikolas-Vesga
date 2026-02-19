package vista;

import dao.MesaDAO;
import modelo.Mesa;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MesasFrame extends JFrame {

    private final MesaDAO mesaDAO = new MesaDAO();
    private DefaultTableModel model;
    private JTable table;

    public MesasFrame() {
        EstiloUI.configurarFrame(this, "Mesas - Napolitano", 750, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(EstiloUI.FONDO_OSCURO);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(EstiloUI.FONDO_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, EstiloUI.ACENTO_AZUL),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblTitulo = EstiloUI.crearTitulo("Gestion de Mesas");
        header.add(lblTitulo, BorderLayout.WEST);

        // Tabla
        model = new DefaultTableModel(new Object[]{"ID", "Capacidad", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        EstiloUI.estilizarTabla(table);
        refreshTable();
        JScrollPane sp = EstiloUI.crearScrollPane(table);

        // Panel formulario
        JPanel formPanel = EstiloUI.crearPanelCard();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setPreferredSize(new Dimension(240, 0));

        JLabel lblCap = EstiloUI.crearLabel("Capacidad de la mesa:");
        lblCap.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tfCap = EstiloUI.crearCampoTexto();
        tfCap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfCap.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAgregar = EstiloUI.crearBotonVerde("Agregar Mesa");
        btnAgregar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAgregar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAgregar.addActionListener(e -> {
            try {
                int cap = Integer.parseInt(tfCap.getText().trim());
                if (cap <= 0) throw new NumberFormatException();
                Mesa m = new Mesa(0, cap, "Disponible");
                if (mesaDAO.insertar(m)) {
                    refreshTable();
                    tfCap.setText("");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingrese una capacidad valida");
            }
        });

        JButton btnToggle = EstiloUI.crearBotonDorado("Cambiar Estado");
        btnToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnToggle.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione una mesa"); return; }
            int id = (int) model.getValueAt(row, 0);
            String estadoActual = (String) model.getValueAt(row, 2);
            String[] opciones = {"Disponible", "Ocupada", "Reservada"};
            String nuevo = (String) JOptionPane.showInputDialog(this, "Nuevo estado:",
                "Cambiar Estado", JOptionPane.PLAIN_MESSAGE, null, opciones, estadoActual);
            if (nuevo != null) {
                mesaDAO.actualizarEstado(id, nuevo);
                refreshTable();
            }
        });

        JButton btnEliminar = EstiloUI.crearBotonPrimario("Eliminar Mesa");
        btnEliminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEliminar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEliminar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione una mesa"); return; }
            int id = (int) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Eliminar mesa #" + id + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                mesaDAO.eliminar(id);
                refreshTable();
            }
        });

        formPanel.add(lblCap);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(tfCap);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(btnAgregar);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(btnToggle);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(btnEliminar);

        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setBackground(EstiloUI.FONDO_OSCURO);
        body.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        body.add(sp, BorderLayout.CENTER);
        body.add(formPanel, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void refreshTable() {
        model.setRowCount(0);
        List<Mesa> mesas = mesaDAO.listar();
        for (Mesa m : mesas) {
            model.addRow(new Object[]{m.getId(), m.getCapacidad(), m.getEstado()});
        }
    }
}
