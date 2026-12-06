import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PasDAO {

    private MongoCollection<Document> kolekcija;

    public PasDAO(MongoDatabase database) {
        kolekcija = database.getCollection("Psi");
    }

    public void ubaciPocetnePse() {
        if (kolekcija.countDocuments() == 0) {
            dodajPsa("Rex", 3, "Mješanac", "U skloništu", "Srednji");
            dodajPsa("Luna", 2, "Labrador", "U skloništu", "Veliki");
            dodajPsa("Boris", 7, "Mješanac", "U skloništu", "Srednji");
            dodajPsa("Zara", 1, "Husky", "U skloništu", "Veliki");
        }
    }

    public void dodajPsa(String ime, int dob, String pasmina, String status, String velicina) {
        Document pas = new Document("ime", ime)
                .append("dob", dob)
                .append("pasmina", pasmina)
                .append("status", status)
                .append("velicina", velicina);

        kolekcija.insertOne(pas);
        zapisiLog("UPIS", "Dodan pas: " + ime + " (" + pasmina + ", dob: " + dob + ", status: " + status + ", veličina: " + velicina + ")");
    }

    public List<Document> dohvatiSvePse() {
        List<Document> lista = new ArrayList<>();
        for (Document pas : kolekcija.find()) {
            lista.add(pas);
        }
        return lista;
    }

    public void azurirajPsa(String id, String ime, int dob, String pasmina, String status, String velicina) {
        ObjectId objectId = new ObjectId(id);

        kolekcija.updateOne(
                Filters.eq("_id", objectId),
                Updates.combine(
                        Updates.set("ime", ime),
                        Updates.set("dob", dob),
                        Updates.set("pasmina", pasmina),
                        Updates.set("status", status),
                        Updates.set("velicina", velicina)
                )
        );

        zapisiLog("AŽURIRANJE", "Ažuriran pas ID=" + id + " -> " + ime + " (" + pasmina + ", dob: " + dob + ", status: " + status + ", veličina: " + velicina + ")");
    }

    public void obrisiPsa(String id, String ime) {
        ObjectId objectId = new ObjectId(id);
        kolekcija.deleteOne(Filters.eq("_id", objectId));

        zapisiLog("BRISANJE", "Izbrisan karton psa: " + ime + " (ID=" + id + ")");
    }

    public void udomiPsa(String id, String ime) {
        ObjectId objectId = new ObjectId(id);

        kolekcija.updateOne(
                Filters.eq("_id", objectId),
                Updates.set("status", "Udomljen")
        );

        zapisiLog("UDOMLJAVANJE", "Pas udomljen: " + ime + " (ID=" + id + ")");
    }

    private void zapisiLog(String akcija, String opis) {
        String vrijeme = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String linija = "[" + vrijeme + "] " + akcija + " - " + opis + "\n";

        try (FileWriter writer = new FileWriter("dnevnik_aktivnosti.log", true)) {
            writer.write(linija);
        } catch (IOException e) {
            System.out.println("Greška pri upisu u log datoteku: " + e.getMessage());
        }
    }
}