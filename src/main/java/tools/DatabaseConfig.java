package tools;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String DATABASE_PATH = System.getenv("DATABASE_PATH");
    private static Path getDatabasePath(){
        Path databesePath;
        if (DATABASE_PATH!=null&& !DATABASE_PATH.isBlank()){
            databesePath = Path.of(DATABASE_PATH).toAbsolutePath();
        }else {
            databesePath = Path.of(System.getProperty("user.home"
            ),"currency-exchange","currency.bd").toAbsolutePath();
        }
        if(!Files.isRegularFile(databesePath)){
            throw new IllegalStateException("Database file not found:" + databesePath);
        }
        if (!Files.isReadable(databesePath)){
            throw new IllegalStateException("No access for reading database: " + databesePath);
        }
        return databesePath;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        }catch (ClassNotFoundException e){
            throw new IllegalStateException("SQLite JDBC driver not found");
        }

        Path databasePath = getDatabasePath();
        return DriverManager.getConnection("jdbc:sqlite:" + databasePath);
    }
}
