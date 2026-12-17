import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class    Main {
    public static void main(String[] args) throws SQLException, IOException {
        final String URL = "jdbc:mysql://localhost:3306/souboros";
        final String USER = "root";
        final String PASSWORD = "";

        Path cesta = Path.of("data","students.csv");
        List<String> radky = Files.readAllLines(cesta);

        String insertSQL = "INSERT INTO students (Name, Age, Class) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);

            System.out.println("Připojení k databázi bylo úspěšné!");

            stmt.executeUpdate("DROP TABLE IF EXISTS students");

            String createTableSQL = """
                    CREATE TABLE IF NOT EXISTS students (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        Name VARCHAR(100) NOT NULL,
                        Age INT NOT NULL,
                        Class VARCHAR(10) NOT NULL
                    );
                    """;
            stmt.executeUpdate(createTableSQL);
            System.out.println("Tabulka 'auta' byla vytvořena.");

            for (int i = 1; i < radky.size(); i++) {
                String radek = radky.get(i).trim();
                if (radek.isEmpty()) continue;

                String[] casti = radek.split(",");
                String name = casti[0];
                int age = Integer.parseInt(casti[1]);
                String studentClass = casti[2];

                pstmt.setString(1, name);
                pstmt.setInt(2, age);
                pstmt.setString(3, studentClass);
                pstmt.executeUpdate();
            }

            System.out.println("Data byla vložena.\n");

            String nejmladsisql = "SELECT * FROM students ORDER BY age ASC LIMIT 1";

            try (ResultSet rs = stmt.executeQuery(nejmladsisql)){
                rs.next();
                System.out.println("Jmeno: "+rs.getString("Name") +
                        " vek: "+rs.getInt("Age")+" Trida: " +
                        rs.getString("Class"));
            }
            System.out.println("");

            String starsiNez18 = "SELECT * FROM students WHERE age >= 18";
            try (ResultSet rs = stmt.executeQuery(starsiNez18)){
                while (rs.next()) {
                    System.out.println("Jmeno: "+rs.getString("Name") +
                            " vek: "+rs.getInt("Age")+" Trida: " +
                            rs.getString("Class"));
                }
            }





        } catch (SQLException e) {
            System.err.println("Nastala chyba při práci s databází.");
            e.printStackTrace();
        }
    }
}