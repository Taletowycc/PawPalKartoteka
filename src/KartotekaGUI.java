import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KartotekaGUI extends JFrame {

    private PasDAO pasDAO;

    // Polja za unos
    private JTextField txtIme = new JTextField();
    private JTextField txtDob = new JTextField();
    private JTextField txtPasmina = new JTextField();
    private JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"U skloništu", "Udomljen", "Na liječenju"});
    private JComboBox<String> cmbVelicina = new JComboBox<>(new String[]{"Mali", "Srednji", "Veliki"});

    // Tabela
    private DefaultTableModel tableModel;
    private JTable tabela;

    public KartotekaGUI(PasDAO pasDAO) {
        this.pasDAO = pasDAO;

        setTitle("PawPal Kartoteka");
        setSize(800, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // 1. GORNJI DIO: Forma za unos podataka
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

        // 2. DUGMAD
        JPanel dugmadPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnUpisi = new JButton("Upiši psa");
        dugmadPanel.add(btnUpisi);

        JPanel gornjiPanel = new JPanel(new BorderLayout());
        gornjiPanel.add(formaPanel, BorderLayout.CENTER);
        gornjiPanel.add(dugmadPanel, BorderLayout.SOUTH);
        add(gornjiPanel, BorderLayout.NORTH);

        // 3. CENTRALNI DIO: Tabela sa svim psima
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

        // Akcija za upis psa
        btnUpisi.addActionListener(e -> upisiPsa());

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
}