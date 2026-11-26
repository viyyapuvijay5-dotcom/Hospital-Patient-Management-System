import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class HospitalGUI extends JFrame {

    String url = "jdbc:mysql://localhost:3306/hospital_db";
    String user = "root";
    String password = "Karthik@2006";

    JTextField id = new JTextField();
    JTextField name = new JTextField();
    JTextField age = new JTextField();
    JTextField gender = new JTextField();
    JTextField phone = new JTextField();
    JTextField address = new JTextField();
    JTextField disease = new JTextField();

    DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Name", "Age", "Gender", "Phone",
            "Address", "Disease", "Admission Date"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    JTable table = new JTable(model);

    Color navy = new Color(25, 45, 80);
    Color blue = new Color(45, 110, 220);
    Color background = new Color(245, 248, 252);

    public HospitalGUI() {
        setTitle("Hospital Patient Record Management System");
        setSize(1200, 700);
        setMinimumSize(new Dimension(1000, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(background);

        // Professional table design
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setForeground(new Color(40, 50, 65));
        table.setBackground(Color.WHITE);
        table.setGridColor(new Color(225, 230, 238));
        table.setSelectionBackground(new Color(210, 230, 255));
        table.setSelectionForeground(navy);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(navy);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(
            new Dimension(0, 38));
        table.getTableHeader().setReorderingAllowed(false);

        int[] widths = {55, 150, 60, 90, 115, 200, 150, 120};

        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i)
                .setPreferredWidth(widths[i]);
        }

        // Patient form
        JPanel form = new JPanel(new GridLayout(7, 2, 8, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(
            15, 12, 15, 12));

        addField(form, "Patient ID:", id);
        addField(form, "Patient Name:", name);
        addField(form, "Age:", age);
        addField(form, "Gender:", gender);
        addField(form, "Phone:", phone);
        addField(form, "Address:", address);
        addField(form, "Disease:", disease);

        // Buttons
        JButton add = makeButton("Add Patient", blue);
        JButton view = makeButton("View Patients", navy);
        JButton search = makeButton("Search Patient", blue);
        JButton update = makeButton("Update Patient",
            new Color(0, 130, 110));
        JButton delete = makeButton("Delete Patient",
            new Color(190, 55, 55));
        JButton clear = makeButton("Clear Fields",
            new Color(100, 110, 125));

        add.addActionListener(e -> addPatient());
        view.addActionListener(e -> viewPatients());
        search.addActionListener(e -> searchPatient());
        update.addActionListener(e -> updatePatient());
        delete.addActionListener(e -> deletePatient());
        clear.addActionListener(e -> clearFields());

        JPanel buttons = new JPanel(new GridLayout(3, 2, 8, 8));
        buttons.setBackground(Color.WHITE);
        buttons.setBorder(BorderFactory.createEmptyBorder(
            10, 8, 8, 8));

        buttons.add(add);
        buttons.add(view);
        buttons.add(search);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        JLabel formTitle = new JLabel("  PATIENT DETAILS");
        formTitle.setFont(new Font("Arial", Font.BOLD, 17));
        formTitle.setForeground(navy);
        formTitle.setOpaque(true);
        formTitle.setBackground(Color.WHITE);
        formTitle.setBorder(BorderFactory.createEmptyBorder(
            12, 0, 12, 0));

        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.setBackground(Color.WHITE);
        left.setPreferredSize(new Dimension(370, 0));
        left.setBorder(BorderFactory.createLineBorder(
            new Color(225, 230, 238)));

        left.add(formTitle, BorderLayout.NORTH);
        left.add(form, BorderLayout.CENTER);
        left.add(buttons, BorderLayout.SOUTH);

        // Main heading
        JLabel heading = new JLabel(
            "HOSPITAL PATIENT RECORD MANAGEMENT SYSTEM",
            SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(navy);
        heading.setBorder(BorderFactory.createEmptyBorder(
            18, 10, 18, 10));

        // Table section
        JLabel tableTitle = new JLabel("  REGISTERED PATIENTS");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 17));
        tableTitle.setForeground(navy);
        tableTitle.setBorder(BorderFactory.createEmptyBorder(
            5, 0, 10, 0));

        JPanel right = new JPanel(new BorderLayout(5, 10));
        right.setBackground(background);
        right.add(tableTitle, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(15, 10));
        content.setBackground(background);
        content.setBorder(BorderFactory.createEmptyBorder(
            15, 15, 15, 15));
        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(heading, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        // Select a patient to fill the form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() >= 0) {
                int r = table.convertRowIndexToModel(
                    table.getSelectedRow());

                id.setText(cell(r, 0));
                name.setText(cell(r, 1));
                age.setText(cell(r, 2));
                gender.setText(cell(r, 3));
                phone.setText(cell(r, 4));
                address.setText(cell(r, 5));
                disease.setText(cell(r, 6));
            }
        });

        viewPatients();
        setVisible(true);
    }

    void addField(JPanel panel, String label, JTextField field) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setForeground(navy);

        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(150, 30));

        panel.add(l);
        panel.add(field);
    }

    JButton makeButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(145, 36));
        return b;
    }

    String cell(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    void addPatient() {
        try {
            if (name.getText().trim().isEmpty()
                    || age.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Enter patient name and age.");
                return;
            }

            int a = Integer.parseInt(age.getText().trim());
            if (a < 0) {
                JOptionPane.showMessageDialog(this,
                    "Age cannot be negative.");
                return;
            }

            String sql = "INSERT INTO patients " +
                "(name, age, gender, phone, address, disease, admission_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE)";

            try (Connection c = connect();
                 PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, name.getText().trim());
                p.setInt(2, a);
                p.setString(3, gender.getText().trim());
                p.setString(4, phone.getText().trim());
                p.setString(5, address.getText().trim());
                p.setString(6, disease.getText().trim());
                p.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "Patient added!");
            clearFields();
            viewPatients();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Age must be a number.");
        } catch (SQLException e) {
            error(e);
        }
    }

    void viewPatients() {
        model.setRowCount(0);

        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM patients")) {
            while (r.next()) {
                model.addRow(new Object[]{
                    r.getInt("patient_id"),
                    r.getString("name"),
                    r.getInt("age"),
                    r.getString("gender"),
                    r.getString("phone"),
                    r.getString("address"),
                    r.getString("disease"),
                    r.getDate("admission_date")
                });
            }
        } catch (SQLException e) {
            error(e);
        }
    }

    void searchPatient() {
        try {
            int patientId = Integer.parseInt(id.getText().trim());
            String sql =
                "SELECT * FROM patients WHERE patient_id=?";

            try (Connection c = connect();
                 PreparedStatement p = c.prepareStatement(sql)) {
                p.setInt(1, patientId);

                try (ResultSet r = p.executeQuery()) {
                    if (r.next()) {
                        name.setText(r.getString("name"));
                        age.setText(String.valueOf(r.getInt("age")));
                        gender.setText(r.getString("gender"));
                        phone.setText(r.getString("phone"));
                        address.setText(r.getString("address"));
                        disease.setText(r.getString("disease"));
                        JOptionPane.showMessageDialog(this,
                            "Patient found!");
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Patient not found.");
                    }
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid Patient ID.");
        } catch (SQLException e) {
            error(e);
        }
    }

    void updatePatient() {
        try {
            int patientId = Integer.parseInt(id.getText().trim());

            if (name.getText().trim().isEmpty()
                    || age.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Enter patient name and age.");
                return;
            }

            int a = Integer.parseInt(age.getText().trim());
            if (a < 0) {
                JOptionPane.showMessageDialog(this,
                    "Age cannot be negative.");
                return;
            }

            String sql = "UPDATE patients SET name=?, age=?, gender=?, " +
                "phone=?, address=?, disease=? WHERE patient_id=?";

            try (Connection c = connect();
                 PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, name.getText().trim());
                p.setInt(2, a);
                p.setString(3, gender.getText().trim());
                p.setString(4, phone.getText().trim());
                p.setString(5, address.getText().trim());
                p.setString(6, disease.getText().trim());
                p.setInt(7, patientId);

                int count = p.executeUpdate();
                JOptionPane.showMessageDialog(this,
                    count > 0 ? "Patient updated!"
                              : "Patient ID not found.");
            }

            viewPatients();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid Patient ID and age.");
        } catch (SQLException e) {
            error(e);
        }
    }

    void deletePatient() {
        try {
            int patientId = Integer.parseInt(id.getText().trim());

            int answer = JOptionPane.showConfirmDialog(this,
                "Delete patient ID " + patientId + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (answer != JOptionPane.YES_OPTION) {
                return;
            }

            try (Connection c = connect();
                 PreparedStatement p = c.prepareStatement(
                     "DELETE FROM patients WHERE patient_id=?")) {
                p.setInt(1, patientId);

                int count = p.executeUpdate();
                JOptionPane.showMessageDialog(this,
                    count > 0 ? "Patient deleted!"
                              : "Patient ID not found.");
            }

            clearFields();
            viewPatients();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Enter a valid Patient ID.");
        } catch (SQLException e) {
            error(e);
        }
    }

    void clearFields() {
        id.setText("");
        name.setText("");
        age.setText("");
        gender.setText("");
        phone.setText("");
        address.setText("");
        disease.setText("");
        table.clearSelection();
    }

    void error(SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Database error: " + e.getMessage());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HospitalGUI::new);
    }
}