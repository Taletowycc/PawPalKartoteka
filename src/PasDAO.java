import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class PasDAO {

    private MongoCollection<Document> kolekcija;

    public PasDAO(MongoDatabase database) {
        kolekcija = database.getCollection("Psi");
    }

    // Početni podaci pri prvom pokretanju ako je kolekcija prazna
    public void ubaciPocetnePse() {
        if (kolekcija.countDocuments() == 0) {
            dodajPsa("Rex", 3, "Mješanac", "U skloništu", "Srednji");
            dodajPsa("Luna", 2, "Labrador", "U skloništu", "Veliki");
            dodajPsa("Boris", 7, "Mješanac", "U skloništu", "Srednji");
            dodajPsa("Zara", 1, "Husky", "U skloništu", "Veliki");
        }
    }

    // CREATE - upis novog psa
    public void dodajPsa(String ime, int dob, String pasmina, String status, String velicina) {
        Document pas = new Document("ime", ime)
                .append("dob", dob)
                .append("pasmina", pasmina)
                .append("status", status)
                .append("velicina", velicina);

        kolekcija.insertOne(pas);
    }

    // READ - dohvatanje svih pasa iz baze
    public List<Document> dohvatiSvePse() {
        List<Document> lista = new ArrayList<>();
        for (Document pas : kolekcija.find()) {
            lista.add(pas);
        }
        return lista;
    }
}