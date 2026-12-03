import com.mongodb.client.MongoDatabase;

public class Main {
    public static void main(String[] args) {
        MongoDatabase database = MongoDBConnection.connect();

        if (database != null) {
            System.out.println("Konekcija na bazu PawPalDB je uspjela.");
            MongoDBConnection.disconnect();
        }
    }
}