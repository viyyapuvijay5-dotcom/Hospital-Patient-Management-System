import java.sql.*;
import java.util.Scanner;

public class HospitalApp {

    static final String URL =
        "jdbc:mysql://localhost:3306/hospital_db";
    static final String USER = "root";

    // Replace with your actual MySQL root password.
    static final String PASSWORD = "Karthik@2006";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection con = DriverManager.getConnection(
                URL, USER, PASSWORD)) {

            System.out.println("================================");
            System.out.println(" HOSPITAL PATIENT RECORD SYSTEM");
            System.out.println("================================");

            while (true) {
                System.out.println("\n1. Add Patient");
                System.out.println("2. View All Patients");
                System.out.println("3. Search Patient by ID");
                System.out.println("4. Update Patient");
                System.out.println("5. Delete Patient");
                System.out.println("6. Exit");
                System.out.print("Enter choice: ");

                String choice = sc.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            addPatient(con);
                            break;
                        case "2":
                            viewPatients(con);
                            break;
                        case "3":
                            searchPatient(con);
                            break;
                        case "4":
                            updatePatient(con);
                            break;
                        case "5":
                            deletePatient(con);
                            break;
                        case "6":
                            System.out.println("Thank you!");
                            return;
                        default:
                            System.out.println("Invalid choice.");
                    }
                } catch (SQLException e) {
                    System.out.println(
                        "Database operation failed: " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid input: " + e.getMessage());
                }
            }

        } catch (SQLException e) {
            System.out.println("Cannot connect to MySQL.");
            System.out.println("Check MySQL service, database,");
            System.out.println("username, password and JDBC driver.");
            System.out.println("Details: " + e.getMessage());
        }
    }

    static void addPatient(Connection con)
            throws SQLException {

        System.out.print("Patient name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                "Name cannot be empty.");
        }

        int age = readAge();

        System.out.print("Gender: ");
        String gender = sc.nextLine().trim();

        System.out.print("Phone: ");
        String phone = sc.nextLine().trim();

        System.out.print("Address: ");
        String address = sc.nextLine().trim();

        System.out.print("Disease: ");
        String disease = sc.nextLine().trim();

        String sql = "INSERT INTO patients " +
            "(name, age, gender, phone, address, disease, " +
            "admission_date) VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE)";

        try (PreparedStatement ps =
                con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setString(6, disease);

            ps.executeUpdate();
            System.out.println("Patient added successfully!");
        }
    }

    static void viewPatients(Connection con)
            throws SQLException {

        String sql = "SELECT * FROM patients ORDER BY patient_id";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {
                found = true;
                printPatient(rs);
                System.out.println("----------------------------");
            }

            if (!found) {
                System.out.println("No patient records found.");
            }
        }
    }

    static void searchPatient(Connection con)
            throws SQLException {

        int id = readId();

        String sql =
            "SELECT * FROM patients WHERE patient_id = ?";

        try (PreparedStatement ps =
                con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    printPatient(rs);
                } else {
                    System.out.println("Patient not found.");
                }
            }
        }
    }

    static void updatePatient(Connection con)
            throws SQLException {

        int id = readId();

        System.out.print("New patient name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                "Name cannot be empty.");
        }

        int age = readAge();

        System.out.print("New gender: ");
        String gender = sc.nextLine().trim();

        System.out.print("New phone: ");
        String phone = sc.nextLine().trim();

        System.out.print("New address: ");
        String address = sc.nextLine().trim();

        System.out.print("New disease: ");
        String disease = sc.nextLine().trim();

        String sql = "UPDATE patients SET name=?, age=?, " +
            "gender=?, phone=?, address=?, disease=? " +
            "WHERE patient_id=?";

        try (PreparedStatement ps =
                con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address);
            ps.setString(6, disease);
            ps.setInt(7, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient updated successfully!");
            } else {
                System.out.println("Patient ID not found.");
            }
        }
    }

    static void deletePatient(Connection con)
            throws SQLException {

        int id = readId();

        System.out.print(
            "Delete patient ID " + id + "? Type YES to confirm: ");

        String confirm = sc.nextLine().trim();

        if (!confirm.equals("YES")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        String sql =
            "DELETE FROM patients WHERE patient_id = ?";

        try (PreparedStatement ps =
                con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Patient deleted successfully!");
            } else {
                System.out.println("Patient ID not found.");
            }
        }
    }

    static int readId() {
        System.out.print("Enter patient ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        if (id <= 0) {
            throw new IllegalArgumentException(
                "ID must be positive.");
        }

        return id;
    }

    static int readAge() {
        System.out.print("Age: ");
        int age = Integer.parseInt(sc.nextLine().trim());

        if (age < 0 || age > 130) {
            throw new IllegalArgumentException(
                "Age must be between 0 and 130.");
        }

        return age;
    }

    static void printPatient(ResultSet rs)
            throws SQLException {

        System.out.println("Patient ID: "
            + rs.getInt("patient_id"));
        System.out.println("Name: "
            + rs.getString("name"));
        System.out.println("Age: "
            + rs.getInt("age"));
        System.out.println("Gender: "
            + rs.getString("gender"));
        System.out.println("Phone: "
            + rs.getString("phone"));
        System.out.println("Address: "
            + rs.getString("address"));
        System.out.println("Disease: "
            + rs.getString("disease"));
        System.out.println("Admission Date: "
            + rs.getDate("admission_date"));
    }
}