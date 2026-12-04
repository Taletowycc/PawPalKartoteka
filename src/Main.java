import com.mongodb.client.MongoDatabase;
import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        MongoDatabase database = MongoDBConnection.connect();

        if (database == null) {
            JOptionPane.showMessageDialog(null, "Greška: Ne mogu se povezati na MongoDB! Provjerite da li je servis pokrenut.");
            return;
        }

        PasDAO pasDAO = new PasDAO(database);
        pasDAO.ubaciPocetnePse();

        KartotekaGUI prozor = new KartotekaGUI(pasDAO);
        prozor.setVisible(true);
    }
}