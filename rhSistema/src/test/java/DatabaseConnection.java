import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase utilitaria para gestionar la conexión a la base de datos MySQL.
 * Implementa el patrón Singleton para reutilizar la conexión.
 */
public class DatabaseConnection {

    // Parámetros de conexión - ajusta según tu entorno
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "empresa_rrhh";
    private static final String USER     = "root";
    private static final String PASSWORD = "tu_password";

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    /**
     * Obtiene una nueva conexión a la base de datos.
     * @return objeto Connection listo para usar
     * @throws SQLException si la conexión falla
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Cargar el driver JDBC de MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL no encontrado: " + e.getMessage());
        }
    }
}
