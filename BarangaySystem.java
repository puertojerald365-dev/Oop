import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.PrinterException;
import java.sql.*;

public class BarangaySystem extends JFrame {

    JTextField nameField, addressField, ageField, contactField;
    JTextField usernameField;
    JPasswordField passwordField;

    JComboBox<String> certificateBox;

    JTable table;
    DefaultTableModel model;

    JButton saveButton, generateButton, searchButton;
    JButton clearButton, printButton;

    Connection con;

    public BarangaySystem() {

        loginSystem();
    }

    // ================= LOGIN SYSTEM =================

    public void loginSystem() {

        connectDatabase();
        createTable();

        JFrame loginFrame = new JFrame("Barangay Staff Login");

        loginFrame.setSize(400, 250);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(EXIT_ON_CLOSE);
        loginFrame.setLayout(new GridLayout(4, 2, 10, 10));

        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");

        loginFrame.add(userLabel);
        loginFrame.add(usernameField);

        loginFrame.add(passLabel);
        loginFrame.add(passwordField);

        loginFrame.add(new JLabel());
        loginFrame.add(loginButton);

        loginButton.addActionListener(e -> {

            try {

                String sql =
                        "SELECT * FROM users "
                        + "WHERE username=? AND password=?";

                PreparedStatement pst =
                        con.prepareStatement(sql);

                pst.setString(1,
                        usernameField.getText());

                pst.setString(2,
                        passwordField.getText());

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {

                    JOptionPane.showMessageDialog(
                            loginFrame,
                            "Login Successful");

                    loginFrame.dispose();

                    openMainSystem();

                } else {

                    JOptionPane.showMessageDialog(
                            loginFrame,
                            "Invalid Username or Password");
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        loginFrame,
                        ex.getMessage());
            }
        });

        loginFrame.setVisible(true);
    }

    // ================= MAIN SYSTEM =================

    public void openMainSystem() {

        setTitle("Barangay Certificate Management System");

        setSize(1100, 600);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // ===== TOP PANEL =====

        JPanel topPanel = new JPanel();

        topPanel.setBackground(new Color(0, 102, 204));

        JLabel title =
                new JLabel(
                        "BARANGAY CERTIFICATE MANAGEMENT SYSTEM");

        title.setForeground(Color.WHITE);

        title.setFont(
                new Font("Arial", Font.BOLD, 24));

        topPanel.add(title);

        add(topPanel, BorderLayout.NORTH);

        // ===== FORM PANEL =====

        JPanel formPanel = new JPanel();

        formPanel.setLayout(
                new GridLayout(10, 2, 10, 10));

        formPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Resident Information"));

        nameField = new JTextField();

        addressField = new JTextField();

        ageField = new JTextField();

        contactField = new JTextField();

        certificateBox = new JComboBox<>(new String[]{

                "Barangay Clearance",

                "Certificate of Residency",

                "Certificate of Indigency"
        });

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Address:"));
        formPanel.add(addressField);

        formPanel.add(new JLabel("Age:"));
        formPanel.add(ageField);

        formPanel.add(new JLabel("Contact:"));
        formPanel.add(contactField);

        formPanel.add(new JLabel("Certificate Type:"));
        formPanel.add(certificateBox);

        // ===== BUTTONS =====

        saveButton = new JButton("Save Resident");

        generateButton = new JButton("Generate Certificate");

        searchButton = new JButton("Search");

        clearButton = new JButton("Clear");

        printButton = new JButton("Print");

        formPanel.add(saveButton);
        formPanel.add(generateButton);

        formPanel.add(searchButton);
        formPanel.add(clearButton);

        formPanel.add(printButton);

        add(formPanel, BorderLayout.WEST);

        // ===== TABLE =====

        model = new DefaultTableModel();

        model.addColumn("ID");

        model.addColumn("Name");

        model.addColumn("Address");

        model.addColumn("Age");

        model.addColumn("Contact");

        table = new JTable(model);

        JScrollPane pane = new JScrollPane(table);

        add(pane, BorderLayout.CENTER);

        loadResidents();

        // ===== BUTTON ACTIONS =====

        saveButton.addActionListener(e -> saveResident());

        generateButton.addActionListener(
                e -> generateCertificate());

        searchButton.addActionListener(
                e -> searchResident());

        clearButton.addActionListener(
                e -> clearFields());

        printButton.addActionListener(
                e -> printCertificate());

        // ===== TABLE CLICK =====

        table.addMouseListener(new MouseAdapter() {

            public void mouseClicked(MouseEvent e) {

                int row = table.getSelectedRow();

                nameField.setText(
                        model.getValueAt(row, 1).toString());

                addressField.setText(
                        model.getValueAt(row, 2).toString());

                ageField.setText(
                        model.getValueAt(row, 3).toString());

                contactField.setText(
                        model.getValueAt(row, 4).toString());
            }
        });

        setVisible(true);
    }

    // ================= DATABASE =================

    public void connectDatabase() {

        try {

            Class.forName("org.sqlite.JDBC");

            con = DriverManager.getConnection(
                    "jdbc:sqlite:barangay.db");

            System.out.println("Connected");

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }

    public void createTable() {

        try {

            Statement stmt =
                    con.createStatement();

            // RESIDENT TABLE

            String residentTable =
                    "CREATE TABLE IF NOT EXISTS residents ("
                            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + "fullname TEXT,"
                            + "address TEXT,"
                            + "age INTEGER,"
                            + "contact TEXT)";

            stmt.execute(residentTable);

            // USER TABLE

            String userTable =
                    "CREATE TABLE IF NOT EXISTS users ("
                            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                            + "username TEXT,"
                            + "password TEXT)";

            stmt.execute(userTable);

            // DEFAULT LOGIN ACCOUNT

            String insertUser =
                    "INSERT INTO users(username,password) "
                            + "SELECT 'admin','1234' "
                            + "WHERE NOT EXISTS("
                            + "SELECT 1 FROM users "
                            + "WHERE username='admin')";

            stmt.execute(insertUser);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }

    // ================= SAVE RESIDENT =================

    public void saveResident() {

        try {

            String sql =
                    "INSERT INTO residents"
                            + "(fullname,address,age,contact)"
                            + "VALUES(?,?,?,?)";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setString(1,
                    nameField.getText());

            pst.setString(2,
                    addressField.getText());

            pst.setInt(3,
                    Integer.parseInt(ageField.getText()));

            pst.setString(4,
                    contactField.getText());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Resident Saved Successfully");

            loadResidents();

            clearFields();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }

    // ================= LOAD RESIDENTS =================

    public void loadResidents() {

        try {

            model.setRowCount(0);

            String sql =
                    "SELECT * FROM residents";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("id"),

                        rs.getString("fullname"),

                        rs.getString("address"),

                        rs.getInt("age"),

                        rs.getString("contact")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }

    // ================= SEARCH =================

    public void searchResident() {

        String keyword =
                JOptionPane.showInputDialog(
                        this,
                        "Enter Resident Name");

        try {

            model.setRowCount(0);

            String sql =
                    "SELECT * FROM residents "
                            + "WHERE fullname LIKE ?";

            PreparedStatement pst =
                    con.prepareStatement(sql);

            pst.setString(1,
                    "%" + keyword + "%");

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{

                        rs.getInt("id"),

                        rs.getString("fullname"),

                        rs.getString("address"),

                        rs.getInt("age"),

                        rs.getString("contact")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }

    // ================= GENERATE CERTIFICATE =================

    public void generateCertificate() {

        String certificateType =
                certificateBox
                        .getSelectedItem()
                        .toString();

        String text =

                "REPUBLIC OF THE PHILIPPINES\n\n"

                        + "BARANGAY CERTIFICATE\n\n"

                        + "This is to certify that "

                        + nameField.getText()

                        + " residing at "

                        + addressField.getText()

                        + " is a resident of this barangay.\n\n"

                        + "Certificate Type: "

                        + certificateType

                        + "\n\nIssued this day for legal purposes.\n\n"

                        + "Barangay Captain Signature: _____________";

        JTextArea area =
                new JTextArea(text);

        area.setFont(
                new Font("Serif",
                        Font.PLAIN,
                        18));

        area.setLineWrap(true);

        area.setWrapStyleWord(true);

        JOptionPane.showMessageDialog(

                this,

                new JScrollPane(area),

                "Certificate Preview",

                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ================= PRINT CERTIFICATE =================

    public void printCertificate() {

        String certificateType =
                certificateBox
                        .getSelectedItem()
                        .toString();

        String text =

                "REPUBLIC OF THE PHILIPPINES\n\n"

                        + "BARANGAY CERTIFICATE\n\n"

                        + "This is to certify that "

                        + nameField.getText()

                        + " residing at "

                        + addressField.getText()

                        + " is a resident of this barangay.\n\n"

                        + "Certificate Type: "

                        + certificateType

                        + "\n\nIssued this day for legal purposes.\n\n"

                        + "Barangay Captain Signature: _____________";

        JTextArea area =
                new JTextArea(text);

        try {

            area.print();

        } catch (PrinterException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }

    // ================= CLEAR =================

    public void clearFields() {

        nameField.setText("");

        addressField.setText("");

        ageField.setText("");

        contactField.setText("");
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new BarangaySystem());
    }
}