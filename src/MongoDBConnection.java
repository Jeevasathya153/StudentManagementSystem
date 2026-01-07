import com.mongodb.MongoClient;
import com.mongodb.MongoClientURI;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;

public class MongoDBConnection {

    private static final String URI = "mongodb://localhost:27017";
    private static final String DATABASE_NAME = "student_db";
    private static final String COLLECTION_NAME = "student";

    private static MongoClient mongoClient;

    static {
        try {
            MongoClientURI uri = new MongoClientURI(URI);
            mongoClient = new MongoClient(uri);
            System.out.println("Connected to Local MongoDB successfully!");
        } catch (Exception e) {
            System.out.println("Error connecting to MongoDB: " + e.getMessage());
        }
    }

    public static MongoDatabase getDatabase() {
        MongoDatabase database = mongoClient.getDatabase(DATABASE_NAME);

        // Check if collection exists
        boolean exists = database.listCollectionNames()
                .into(new ArrayList<>())
                .contains(COLLECTION_NAME);

        if (!exists) {
            database.createCollection(COLLECTION_NAME);
            System.out.println("Collection '" + COLLECTION_NAME + "' created successfully!");
        }

        return database;
    }

    public static MongoCollection<Document> getCollection() {
        return getDatabase().getCollection(COLLECTION_NAME);
    }

    public static void closeConnection() {
        if (mongoClient != null) {
            mongoClient.close();
            System.out.println("MongoDB Connection Closed.");
        }
    }
}
