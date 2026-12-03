import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoDBConnection {

    private static final String CONNECTION_STRING = "mongodb://localhost:27017";
    private static MongoClient mongoClient;

    public static MongoDatabase connect() {
        try {
            mongoClient = MongoClients.create(CONNECTION_STRING);
            MongoDatabase database = mongoClient.getDatabase("PawPalDB");

            // Provjera veze sa serverom
            database.runCommand(new Document("ping", 1));
            System.out.println("Uspješno povezivanje na MongoDB!");
            System.out.println("Baza: " + database.getName());

            return database;
        } catch (Exception e) {
            System.out.println("Greška prilikom povezivanja na MongoDB!");
            e.printStackTrace();
            return null;
        }
    }

    public static void disconnect() {
        if (mongoClient != null) {
            mongoClient.close();
            mongoClient = null;
            System.out.println("MongoDB konekcija zatvorena.");
        }
    }
}