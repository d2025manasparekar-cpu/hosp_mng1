import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Hosp extends JFrame {

    // Database connection
    Connection con;

    // GUI components
    JTextField tfId, tfName, tfDiagnosis, tfAddress, tfGender;
    JButton btnAdd, btnUpdate, btnDelete, btnView, btnReset;
    JTextArea taDisplay;

    public Hosp() {
        // 1. Initialize DB connection
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Load driver
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hospital_mng?useSSL=false&serverTimezone=UTC",
                "root",
                "2996"
            );
        } catch(Exception e) {
            JOptionPane.showMessageDialog(null, "DB Connection Failed: " + e.getMessage());
            System.exit(0);
        }

        // 2. JFrame setup
        setTitle("Hospital Management System");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 3. Labels & text fields
        gbc.gridx=0; gbc.gridy=0; add(new JLabel("Patient ID:"), gbc);
        gbc.gridx=1; tfId = new JTextField(20); add(tfId, gbc);

        gbc.gridx=0; gbc.gridy=1; add(new JLabel("Name:"), gbc);
        gbc.gridx=1; tfName = new JTextField(20); add(tfName, gbc);

        gbc.gridx=0; gbc.gridy=2; add(new JLabel("Diagnosis:"), gbc);
        gbc.gridx=1; tfDiagnosis = new JTextField(20); add(tfDiagnosis, gbc);

        gbc.gridx=0; gbc.gridy=3; add(new JLabel("Address:"), gbc);
        gbc.gridx=1; tfAddress = new JTextField(20); add(tfAddress, gbc);

        gbc.gridx=0; gbc.gridy=4; add(new JLabel("Gender:"), gbc);
        gbc.gridx=1; tfGender = new JTextField(20); add(tfGender, gbc);

        // 4. Buttons panel
        JPanel panelButtons = new JPanel();
        btnAdd = new JButton("Add");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnView = new JButton("View All");
        btnReset = new JButton("Reset");
        panelButtons.add(btnAdd);
        panelButtons.add(btnUpdate);
        panelButtons.add(btnDelete);
        panelButtons.add(btnView);
        panelButtons.add(btnReset);
        gbc.gridx=0; gbc.gridy=5; gbc.gridwidth=2; add(panelButtons, gbc);

        // 5. Text area for display
        taDisplay = new JTextArea(15,50);
        taDisplay.setEditable(false);
        JScrollPane scroll = new JScrollPane(taDisplay);
        gbc.gridx=0; gbc.gridy=6; gbc.gridwidth=2; add(scroll, gbc);

        // 6. Button actions
        btnAdd.addActionListener(e -> addPatient());
        btnUpdate.addActionListener(e -> updatePatient());
        btnDelete.addActionListener(e -> deletePatient());
        btnView.addActionListener(e -> viewPatients());
        btnReset.addActionListener(e -> resetFields());

        setVisible(true);
    }

    void addPatient() {
        try {
            String sql = "INSERT INTO patient(p_name, p_diagnosis, p_address, gender) VALUES(?,?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, tfName.getText());
            pst.setString(2, tfDiagnosis.getText());
            pst.setString(3, tfAddress.getText());
            pst.setString(4, tfGender.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Patient Added!");
            resetFields();
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void updatePatient() {
        try {
            String sql = "UPDATE patient SET p_name=?, p_diagnosis=?, p_address=?, gender=? WHERE p_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, tfName.getText());
            pst.setString(2, tfDiagnosis.getText());
            pst.setString(3, tfAddress.getText());
            pst.setString(4, tfGender.getText());
            pst.setInt(5, Integer.parseInt(tfId.getText()));
            int rows = pst.executeUpdate();
            if(rows>0) JOptionPane.showMessageDialog(this, "Patient Updated!");
            else JOptionPane.showMessageDialog(this, "ID not found!");
            resetFields();
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void deletePatient() {
        try {
            String sql = "DELETE FROM patient WHERE p_id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, Integer.parseInt(tfId.getText()));
            int rows = pst.executeUpdate();
            if(rows>0) JOptionPane.showMessageDialog(this, "Patient Deleted!");
            else JOptionPane.showMessageDialog(this, "ID not found!");
            resetFields();
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void viewPatients() {
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM patient");
            taDisplay.setText("");
            while(rs.next()) {
                taDisplay.append(
                    "ID:"+rs.getInt("p_id")+
                    ", Name:"+rs.getString("p_name")+
                    ", Diagnosis:"+rs.getString("p_diagnosis")+
                    ", Address:"+rs.getString("p_address")+
                    ", Gender:"+rs.getString("gender")+"\n"
                );
            }
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void resetFields() {
        tfId.setText(""); tfName.setText(""); tfDiagnosis.setText("");
        tfAddress.setText(""); tfGender.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Hosp());
    }
}
