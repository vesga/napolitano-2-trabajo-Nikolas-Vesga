package vista;

import dao.CategoriaDAO;
import dao.ProductoDAO;
import modelo.Categoria;
import modelo.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductosFrame extends JFrame {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private DefaultTableModel model;
    private JTable table;
    private JComboBox<String> cbCategorias;
    private List<Categoria> categorias;

    public ProductosFrame() {
        EstiloUI.configurarFrame(this, "Productos - Napolitano", 850, 520);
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
            BorderFactory.createMatteBorder(0, 0, 2, 0, EstiloUI.ACENTO_DORADO),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        JLabel lblTitulo = EstiloUI.crearTitulo("Menu de Productos");
        header.add(lblTitulo, BorderLayout.WEST);

        // Tabla
        model = new DefaultTableModel(new Object[]{"ID", "Nombre", "Precio", "Categoria", "Disponible"}, 0) {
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
        formPanel.setPreferredSize(new Dimension(260, 0));

        JLabel lblNombre = EstiloUI.crearLabel("Nombre del producto:");
        lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tfNombre = EstiloUI.crearCampoTexto();
        tfNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfNombre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPrecio = EstiloUI.crearLabel("Precio:");
        lblPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField tfPrecio = EstiloUI.crearCampoTexto();
        tfPrecio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblCat = EstiloUI.crearLabel("Categoria:");
        lblCat.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbCategorias = EstiloUI.crearComboBox();
        cbCategorias.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbCategorias.setAlignmentX(Component.LEFT_ALIGNMENT);
        cargarCategorias();

        JButton btnAgregar = EstiloUI.crearBotonVerde("Agregar Producto");
        btnAgregar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAgregar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAgregar.addActionListener(e -> {
            try {
                String nombre = tfNombre.getText().trim();
                double precio = Double.parseDouble(tfPrecio.getText().trim());
                if (nombre.isEmpty() || precio <= 0) throw new IllegalArgumentException();
                int catIdx = cbCategorias.getSelectedIndex();
                int catId = catIdx >= 0 ? categorias.get(catIdx).getId() : 1;
                Producto p = new Producto(0, nombre, precio, catId, true);
                if (productoDAO.insertar(p)) {
                    refreshTable();
                    tfNombre.setText("");
                    tfPrecio.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Datos invalidos. Verifique nombre y precio.");
            }
        });

        JButton btnEditar = EstiloUI.crearBotonDorado("Editar Seleccionado");
        btnEditar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEditar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEditar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto"); return; }
            int id = (int) model.getValueAt(row, 0);
            String nombreActual = (String) model.getValueAt(row, 1);
            Object precioObj = model.getValueAt(row, 2);
            String nuevoNombre = JOptionPane.showInputDialog(this, "Nombre:", nombreActual);
            if (nuevoNombre == null) return;
            String nuevoPrecio = JOptionPane.showInputDialog(this, "Precio:", precioObj);
            if (nuevoPrecio == null) return;
            try {
                Producto p = new Producto(id, nuevoNombre, Double.parseDouble(nuevoPrecio), 1, true);
                productoDAO.actualizar(p);
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Precio invalido");
            }
        });

        JButton btnEliminar = EstiloUI.crearBotonPrimario("Eliminar");
        btnEliminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEliminar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEliminar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto"); return; }
            int id = (int) model.getValueAt(row, 0);
            String nombre = (String) model.getValueAt(row, 1);
            int confirm = JOptionPane.showConfirmDialog(this, "Eliminar \"" + nombre + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                productoDAO.eliminar(id);
                refreshTable();
            }
        });

        formPanel.add(lblNombre);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(tfNombre);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(lblPrecio);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(tfPrecio);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(lblCat);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(cbCategorias);
        formPanel.add(Box.createVerticalStrut(20));
        formPanel.add(btnAgregar);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(btnEditar);
        formPanel.add(Box.createVerticalStrut(10));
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

    private void cargarCategorias() {
        categorias = categoriaDAO.listar();
        cbCategorias.removeAllItems();
        for (Categoria c : categorias) {
            cbCategorias.addItem(c.getNombre());
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        List<Producto> productos = productoDAO.listar();
        for (Producto p : productos) {
            model.addRow(new Object[]{
                p.getId(),
                p.getNombre(),
                String.format("$%,.0f", p.getPrecio()),
                p.getCategoriaNombre() != null ? p.getCategoriaNombre() : "Sin categoria",
                p.isDisponible() ? "Si" : "No"
            });
        }
    }
}
