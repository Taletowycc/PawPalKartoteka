import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class PasDAO {

    private MongoCollection<Document> kolekcija;

    public PasDAO(MongoDatabase database) {
        kolekcija = database.getCollection("Psi");
    }

    // Početni podaci
    public void ubaciPocetnePse() {
        if (kolekcija.countDocuments() == 0) {
            dodajPsa("Rex", 3, "Mješanac", "U skloništu", "Srednji");
            dodajPsa("Luna", 2, "Labrador", "U skloništu", "Veliki");
            dodajPsa("Boris", 7, "Mješanac", "U skloništu", "Srednji");
            dodajPsa("Zara", 1, "Husky", "U skloništu", "Veliki");
        }
    }

    // CREATE
    public void dodajPsa(String ime, int dob, String pasmina, String status, String velicina) {
        Document pas = new Document("ime", ime)
                .append("dob", dob)
                .append("pasmina", pasmina)
                .append("status", status)
                .append("velicina", velicina);

        kolekcija.insertOne(pas);
    }

    // READ
    public List<Document> dohvatiSvePse() {
        List<Document> lista = new ArrayList<>();
        for (Document pas : kolekcija.find()) {
            lista.add(pas);
        }
        return lista;
    }

    // UPDATE po ID-u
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
    }

    // DELETE
    public void obrisiPsa(String id) {
        ObjectId objectId = new ObjectId(id);
        kolekcija.deleteOne(Filters.eq("_id", objectId));
    }

    // UDOMLJAVANJE
    public void udomiPsa(String id) {
        ObjectId objectId = new ObjectId(id);

        kolekcija.updateOne(
                Filters.eq("_id", objectId),
                Updates.set("status", "Udomljen")
        );
    }
}