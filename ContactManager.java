package Tasks.contactManager;

import javax.swing.*;

import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;

public class ContactManager {
    public static void main(String[] args) {
        ContactFrame contactFrame = new ContactFrame();
        contactFrame.setVisible(true);
    }
}

class ContactFrame extends JFrame {
    private final String FILE_NAME = "contacts.csv";
    private final JTextField nameInput;
    private final JTextField phoneInput;
    private final JTextField emailInput;
    private final JTable contactTable;
    private final DefaultTableModel tableModel;
    private final JScrollPane contactListArea;
    private final JButton addButton;
    private final JButton deleteButton;
    private final JButton editButton;

    public ContactFrame() {
        setTitle("Contact Manager");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(30, 30, 80, 25);
        add(nameLabel);

        nameInput = new JTextField();
        nameInput.setBounds(100, 30, 200, 25);
        add(nameInput);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(30, 70, 80, 25);
        add(phoneLabel);

        phoneInput = new JTextField(10);
        phoneInput.setBounds(100, 70, 200, 25);
        add(phoneInput);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(30, 110, 80, 25);
        add(emailLabel);

        emailInput = new JTextField();
        emailInput.setBounds(100, 110, 200, 25);
        add(emailInput);

        addButton = new JButton("Add Contact");
        addButton.setBounds(350, 120, 120, 30);
        add(addButton);

        deleteButton = new JButton("Delete Contact");
        deleteButton.setBounds(350, 80, 120, 30);
        add(deleteButton);

        editButton = new JButton("Edit Contact");
        editButton.setBounds(350, 40, 120, 30);
        add(editButton);

        String[] columnNames = { "Name", "Phone", "Email" };
        tableModel = new DefaultTableModel(columnNames, 0);
        contactTable = new JTable(tableModel);

        contactListArea = new JScrollPane(contactTable);
        contactListArea.setBounds(30, 180, 520, 300);
        add(contactListArea, BorderLayout.CENTER);
        loadFromCSV();

        addButton.addActionListener(this::addContact);
        deleteButton.addActionListener(this::deleteContact);
        editButton.addActionListener(this::editContact);
    }

    private void addContact(ActionEvent e) {
        String name = nameInput.getText().trim();
        String phone = phoneInput.getText().trim();
        String email = emailInput.getText().trim();
        if (!name.isEmpty() && !phone.isEmpty() && !email.isEmpty()) {
            tableModel.addRow(new Object[] { name, phone, email });
            saveToCSV();
            nameInput.setText("");
            phoneInput.setText("");
            emailInput.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Please fill all the fields.");
        }
    }

    private void deleteContact(ActionEvent e) {
        int selectedRow = contactTable.getSelectedRow();
        if (selectedRow != -1) {
            tableModel.removeRow(selectedRow);
            saveToCSV();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a contact to delete.");
        }
    }

    private void editContact(ActionEvent e) {
        int selectedRow = contactTable.getSelectedRow();
        if (selectedRow != -1) {
            String name = JOptionPane.showInputDialog("Enter new name: ", tableModel.getValueAt(selectedRow, 0));
            String phone = JOptionPane.showInputDialog("Enter new phone:", tableModel.getValueAt(selectedRow, 1));
            String email = JOptionPane.showInputDialog("Enter new email:", tableModel.getValueAt(selectedRow, 2));

            if (name == null || phone == null || email == null) {
                return; // Cancelled
            }

            tableModel.setValueAt(name, selectedRow, 0);
            tableModel.setValueAt(phone, selectedRow, 1);
            tableModel.setValueAt(email, selectedRow, 2);

            saveToCSV();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a contact to edit.");
        }
    }

    private void saveToCSV() {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(FILE_NAME))) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String name = tableModel.getValueAt(i, 0).toString();
                String phone = tableModel.getValueAt(i, 1).toString();
                String email = tableModel.getValueAt(i, 2).toString();
                writer.println(name + "," + phone + "," + email);
            }
        } catch (java.io.IOException ex) {
            ex.printStackTrace();
        }
    }

    private void loadFromCSV() {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    tableModel.addRow(new Object[] { parts[0], parts[1], parts[2] });
                }
            }
        } catch (java.io.IOException ex) {
            // File might not exist on first run; ignore
        }
    }
}
