import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class KartotekaGUI extends JFrame {

    private PasDAO pasDAO;

    private JTextField txtIme = new JTextField();
    private JTextField txtDob = new JTextField();
    private JTextField txtPasmina = new JTextField();
    private JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"U skloništu", "Udomljen", "Na liječenju"});
    private JComboBox<String> cmbVelicina = new JComboBox<>(new String[]{"Mali", "Srednji", "Veliki"});

    private DefaultTableModel tableModel;
    private JTable tabela;
    private String odabraniId = null;

    public KartotekaGUI(PasDAO pasDAO) {
        this.pasDAO = pasDAO;

        setTitle("PawPal Kartoteka");
        setSize(800, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formaPanel = new JPanel(new GridLayout(5, 2, 8, 6));
        formaPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        formaPanel.add(new JLabel("Ime psa:"));
        formaPanel.add(txtIme);

        formaPanel.add(new JLabel("Dob (godine):"));
        formaPanel.add(txtDob);

        formaPanel.add(new JLabel("Pasmina:"));
        formaPanel.add(txtPasmina);

        formaPanel.add(new JLabel("Status:"));
        formaPanel.add(cmbStatus);

        formaPanel.add(new JLabel("Veličina:"));
        formaPanel.add(cmbVelicina);

        JPanel dugmadPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnUpisi = new JButton("Upiši psa");
        JButton btnAzuriraj = new JButton("Ažuriraj");
        JButton btnBrisi = new JButton("Briši");
        JButton btnUdomi = new JButton("Udomi psa");
        JButton btnExport = new JButton("Export");

        dugmadPanel.add(btnUpisi);
        dugmadPanel.add(btnAzuriraj);
        dugmadPanel.add(btnBrisi);
        dugmadPanel.add(btnUdomi);
        dugmadPanel.add(btnExport);

        JPanel gornjiPanel = new JPanel(new BorderLayout());
        gornjiPanel.add(formaPanel, BorderLayout.CENTER);
        gornjiPanel.add(dugmadPanel, BorderLayout.SOUTH);
        add(gornjiPanel, BorderLayout.NORTH);

        String[] kolone = {"ID", "Ime", "Dob", "Pasmina", "Status", "Veličina"};
        tableModel = new DefaultTableModel(kolone, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(tableModel);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int red = tabela.getSelectedRow();
            if (red != -1) {
                odabraniId = tableModel.getValueAt(red, 0).toString();
                txtIme.setText(tableModel.getValueAt(red, 1).toString());
                txtDob.setText(tableModel.getValueAt(red, 2).toString());
                txtPasmina.setText(tableModel.getValueAt(red, 3).toString());
                cmbStatus.setSelectedItem(tableModel.getValueAt(red, 4).toString());
                cmbVelicina.setSelectedItem(tableModel.getValueAt(red, 5).toString());
            }
        });

        btnUpisi.addActionListener(e -> upisiPsa());
        btnAzuriraj.addActionListener(e -> azurirajPsa());
        btnBrisi.addActionListener(e -> brisiPsa());
        btnUdomi.addActionListener(e -> udomiPsa());
        btnExport.addActionListener(e -> exportujIzvjestaj());

        osvjeziTabelu();
    }

    private void osvjeziTabelu() {
        tableModel.setRowCount(0);
        List<Document> psi = pasDAO.dohvatiSvePse();

        for (Document pas : psi) {
            String id = pas.getObjectId("_id").toHexString();
            String ime = pas.getString("ime");
            Integer dob = pas.getInteger("dob");
            String pasmina = pas.getString("pasmina");
            String status = pas.getString("status");
            String velicina = pas.getString("velicina");

            tableModel.addRow(new Object[]{id, ime, dob, pasmina, status, velicina});
        }
    }

    private void ocistiPolja() {
        odabraniId = null;
        txtIme.setText("");
        txtDob.setText("");
        txtPasmina.setText("");
        cmbStatus.setSelectedIndex(0);
        cmbVelicina.setSelectedIndex(0);
        tabela.clearSelection();
    }

    private void upisiPsa() {
        String ime = txtIme.getText().trim();
        String dobTekst = txtDob.getText().trim();
        String pasmina = txtPasmina.getText().trim();
        String status = cmbStatus.getSelectedItem().toString();
        String velicina = cmbVelicina.getSelectedItem().toString();

        if (ime.isEmpty() || dobTekst.isEmpty() || pasmina.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Molimo popunite sva polja!");
            return;
        }

        try {
            int dob = Integer.parseInt(dobTekst);
            pasDAO.dodajPsa(ime, dob, pasmina, status, velicina);
            osvjeziTabelu();
            ocistiPolja();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Dob mora biti broj!");
        }
    }

    private void azurirajPsa() {
        if (odabraniId == null) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite redak u tablici!");
            return;
        }

        String ime = txtIme.getText().trim();
        String dobTekst = txtDob.getText().trim();
        String pasmina = txtPasmina.getText().trim();
        String status = cmbStatus.getSelectedItem().toString();
        String velicina = cmbVelicina.getSelectedItem().toString();

        if (ime.isEmpty() || dobTekst.isEmpty() || pasmina.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Molimo popunite sva polja!");
            return;
        }

        try {
            int dob = Integer.parseInt(dobTekst);
            pasDAO.azurirajPsa(odabraniId, ime, dob, pasmina, status, velicina);
            osvjeziTabelu();
            ocistiPolja();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Dob mora biti broj!");
        }
    }

    private void brisiPsa() {
        int red = tabela.getSelectedRow();
        if (red == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite redak u tablici!");
            return;
        }

        String id = tableModel.getValueAt(red, 0).toString();
        String ime = tableModel.getValueAt(red, 1).toString();

        int potvrda = JOptionPane.showConfirmDialog(
                this,
                "Jeste li sigurni da želite izbrisati ovaj karton?",
                "Brisanje kartona",
                JOptionPane.YES_NO_OPTION
        );

        if (potvrda == JOptionPane.YES_OPTION) {
            pasDAO.obrisiPsa(id, ime);
            osvjeziTabelu();
            ocistiPolja();
        }
    }

    private void udomiPsa() {
        int red = tabela.getSelectedRow();
        if (red == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite psa u tablici!");
            return;
        }

        String id = tableModel.getValueAt(red, 0).toString();
        String ime = tableModel.getValueAt(red, 1).toString();

        int potvrda = JOptionPane.showConfirmDialog(
                this,
                "Potvrđujete li udomljenje psa " + ime + "?",
                "Udomljavanje",
                JOptionPane.YES_NO_OPTION
        );

        if (potvrda == JOptionPane.YES_OPTION) {
            pasDAO.udomiPsa(id, ime);
            osvjeziTabelu();
            ocistiPolja();
        }
    }

    private void exportujIzvjestaj() {
        List<Document> psi = pasDAO.dohvatiSvePse();

        int ukupno = psi.size();
        int uSklonistu = 0;
        int udomljeni = 0;
        int naLijecenju = 0;

        int mali = 0;
        int srednji = 0;
        int veliki = 0;

        for (Document pas : psi) {
            String status = pas.getString("status");
            String velicina = pas.getString("velicina");

            if ("U skloništu".equals(status)) uSklonistu++;
            else if ("Udomljen".equals(status)) udomljeni++;
            else if ("Na liječenju".equals(status)) naLijecenju++;

            if ("Mali".equals(velicina)) mali++;
            else if ("Srednji".equals(velicina)) srednji++;
            else if ("Veliki".equals(velicina)) veliki++;
        }

        try (FileWriter writer = new FileWriter("izvjestaj_pawpal.txt")) {
            writer.write("Ukupno pasa: " + ukupno + "\n");
            writer.write("U skloništu: " + uSklonistu + "\n");
            writer.write("Udomljeni: " + udomljeni + "\n");
            writer.write("Na liječenju: " + naLijecenju + "\n\n");

            writer.write("Po veličini:\n");
            writer.write("Mali: " + mali + "\n");
            writer.write("Srednji: " + srednji + "\n");
            writer.write("Veliki: " + veliki + "\n");

            JOptionPane.showMessageDialog(this, "Izvještaj je sačuvan u datoteku: izvjestaj_pawpal.txt");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Greška pri izvozu izvještaja: " + e.getMessage());
        }
    }
}