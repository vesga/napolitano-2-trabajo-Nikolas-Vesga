package vista;

import dao.UsuarioDAO;
import modelo.Usuario;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField tfUser;
    private JPasswordField pfPass;
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginFrame() {
        setTitle("Napolitano POS");
        setSize(420, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(EstiloUI.FONDO_OSCURO);

        // Panel central con el formulario
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(EstiloUI.FONDO_OSCURO);
        center.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        // Logo / Titulo
        JLabel lblLogo = new JLabel("NAPOLITANO", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblLogo.setForeground(EstiloUI.ACENTO_DORADO);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Punto de Venta", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(EstiloUI.TEXTO_SECUNDARIO);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Separador visual
        JPanel lineaSep = new JPanel();
        lineaSep.setBackground(EstiloUI.ACENTO_ROJO);
        lineaSep.setMaximumSize(new Dimension(80, 3));
        lineaSep.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Campos
        JLabel lblUser = EstiloUI.crearLabel("Usuario");
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfUser = EstiloUI.crearCampoTexto();
        tfUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = EstiloUI.crearLabel("Contrasena");
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        pfPass = EstiloUI.crearCampoPassword();
        pfPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pfPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Boton
        JButton btnLogin = EstiloUI.crearBotonPrimario("Iniciar Sesion");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> login());

        // Enter para login
        pfPass.addActionListener(e -> login());
        tfUser.addActionListener(e -> pfPass.requestFocus());

        // Info
        JLabel lblInfo = new JLabel("admin / 1234  |  mesero / 1111", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfo.setForeground(EstiloUI.BORDE_SUTIL);
        lblInfo.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(lblLogo);
        center.add(Box.createVerticalStrut(5));
        center.add(lblSub);
        center.add(Box.createVerticalStrut(15));
        center.add(lineaSep);
        center.add(Box.createVerticalStrut(35));
        center.add(lblUser);
        center.add(Box.createVerticalStrut(6));
        center.add(tfUser);
        center.add(Box.createVerticalStrut(18));
        center.add(lblPass);
        center.add(Box.createVerticalStrut(6));
        center.add(pfPass);
        center.add(Box.createVerticalStrut(30));
        center.add(btnLogin);
        center.add(Box.createVerticalStrut(20));
        center.add(lblInfo);

        root.add(center, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void login() {
        String u = tfUser.getText().trim();
        String p = new String(pfPass.getPassword());

        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos",
                "Atencion", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario user = usuarioDAO.login(u, p);
        if (user != null) {
            new MenuPrincipal(user).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contrasena incorrectos",
                "Error de autenticacion", JOptionPane.ERROR_MESSAGE);
            pfPass.setText("");
            pfPass.requestFocus();
        }
    }
}
