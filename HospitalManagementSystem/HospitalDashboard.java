import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class HospitalDashboard extends JFrame {

    private final String url =
        "jdbc:mysql://localhost:3306/hospital_db";
    private final String user = "root";
    private final String password = "Karthik@2006";

    private JLabel countLabel;

    public HospitalDashboard() {
        setTitle("Hospital Management System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color navy = new Color(25, 45, 80);
        Color blue = new Color(45, 110, 220);
        Color bg = new Color(245, 248, 252);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("HOSPITAL MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Patient Record Management System");
        sub.setFont(new Font("Arial", Font.PLAIN, 14));
        sub.setForeground(Color.WHITE);

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(sub);
        header.add(heading, BorderLayout.WEST);

        JPanel sidebar = new JPanel(new GridLayout(4, 1, 0, 12));
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(25, 15, 25, 15));

        JButton dashboardBtn = makeButton("Dashboard", blue);
        JButton manageBtn = makeButton("Manage Patients", Color.WHITE);
        JButton refreshBtn = makeButton("Refresh Statistics", Color.WHITE);
        JButton exitBtn = makeButton("Exit", Color.WHITE);

        dashboardBtn.setForeground(Color.WHITE);
        manageBtn.setForeground(navy);
        refreshBtn.setForeground(navy);
        exitBtn.setForeground(navy);

        sidebar.add(dashboardBtn);
        sidebar.add(manageBtn);
        sidebar.add(refreshBtn);
        sidebar.add(exitBtn);

        JPanel main = new JPanel(new BorderLayout(15, 25));
        main.setBackground(bg);
        main.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel welcome = new JLabel("Welcome to Your Hospital");
        welcome.setFont(new Font("Arial", Font.BOLD, 27));
        welcome.setForeground(navy);

        JLabel description = new JLabel(
            "Manage patient records from one central dashboard.");
        description.setFont(new Font("Arial", Font.PLAIN, 15));

        JPanel intro = new JPanel(new GridLayout(2, 1, 0, 8));
        intro.setOpaque(false);
        intro.add(welcome);
        intro.add(description);

        JPanel card = new JPanel(new GridLayout(2, 1, 0, 15));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 6, 0, 0, blue),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)));

        JLabel cardTitle = new JLabel("TOTAL REGISTERED PATIENTS");
        cardTitle.setFont(new Font("Arial", Font.BOLD, 16));
        cardTitle.setForeground(navy);

        countLabel = new JLabel("Loading...");
        countLabel.setFont(new Font("Arial", Font.BOLD, 34));
        countLabel.setForeground(blue);

        card.add(cardTitle);
        card.add(countLabel);

        JLabel footer = new JLabel(
            "Database: hospital_db | Patient records management");
        footer.setForeground(new Color(90, 100, 115));

        main.add(intro, BorderLayout.NORTH);
        main.add(card, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(main, BorderLayout.CENTER);

        manageBtn.addActionListener(e -> {
            new HospitalGUI().setVisible(true);
        });

        refreshBtn.addActionListener(e -> refreshCount());
        dashboardBtn.addActionListener(e -> refreshCount());
        exitBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                this, "Exit the application?", "Confirm Exit",
                JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        refreshCount();
        setVisible(true);
    }

    private JButton makeButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void refreshCount() {
        String sql = "SELECT COUNT(*) FROM patients";

        try (Connection c =
                 DriverManager.getConnection(url, user, password);
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(sql)) {

            if (r.next()) {
                countLabel.setText(String.valueOf(r.getInt(1)));
            }

        } catch (SQLException e) {
            countLabel.setText("Unavailable");
            JOptionPane.showMessageDialog(
                this, "Database connection failed:\n" + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HospitalDashboard::new);
    }
}