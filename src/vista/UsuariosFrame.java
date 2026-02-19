package vista;

import dao.UsuarioDAO;
import modelo.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsuariosFrame extends JFrame {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private DefaultTableModel model;
    private JTable table;

    public UsuariosFrame() {
        EstiloUI.configurarFrame(this, "Usuarios - Napolitano", 750, 500);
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
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(100, 149, 237)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblTitulo = EstiloUI.crearTitulo("Gestion de Usuarios");
        header.add(lblTitulo, BorderLayout.WEST);

        // Tabla
        model = new DefaultTableModel(new Object[]{"ID", "Username", "Rol", "Activo"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        EstiloUI.estilizarTabla(table);
        JScrollPane sp = EstiloUI.crearScrollPane(table);

        // Formulario
        JPanel formPanel = EstiloUI.crearPanelCard();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setPreferredSize(new Dimension(240, 0));

        JLabel lblUser = EstiloUI.crearLabel("Username:");
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tfUser = EstiloUI.crearCampoTexto();
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = EstiloUI.crearLabel("Password:");
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tfPass = EstiloUI.crearCampoTexto();
        tfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRol = EstiloUI.crearLabel("Rol:");
        lblRol.setAlignmentX(Component.LEFT_ALIGNMENT);
        JComboBox<String> cbRol = EstiloUI.crearComboBox();
        cbRol.addItem("admin");
        cbRol.addItem("mesero");
        cbRol.addItem("cajero");
        cbRol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbRol.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnAgregar = EstiloUI.crearBotonVerde("Agregar Usuario");
        btnAgregar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAgregar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAgregar.addActionListener(e -> {
            String username = tfUser.getText().trim();
            String password = tfPass.getText().trim();
            String rol = (String) cbRol.getSelectedItem();
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos");
                return;
            }
            Usuario u = new Usuario(0, username, password, rol, true);
            if (usuarioDAO.insertar(u)) {
                refreshTable();
                tfUser.setText("");
                tfPass.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error al crear usuario (username duplicado?)");
            }
        });

        JButton btnEliminar = EstiloUI.crearBotonPrimario("Eliminar");
        btnEliminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEliminar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEliminar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un usuario"); return; }
            int id = (int) model.getValueAt(row, 0);
            String username = (String) model.getValueAt(row, 1);
            if ("admin".equals(username)) {
                JOptionPane.showMessageDialog(this, "No puede eliminar al administrador principal");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Eliminar usuario \"" + username + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                usuarioDAO.eliminar(id);
                refreshTable();
            }
        });

        formPanel.add(lblUser);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(tfUser);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(lblPass);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(tfPass);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(lblRol);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(cbRol);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(btnAgregar);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(btnEliminar);

        // Body
        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setBackground(EstiloUI.FONDO_OSCURO);
        body.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        body.add(sp, BorderLayout.CENTER);
        body.add(formPanel, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        List<Usuario> usuarios = usuarioDAO.listar();
        for (Usuario u : usuarios) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getRol(), u.isActivo() ? "Si" : "No"});
        }
    }
}
