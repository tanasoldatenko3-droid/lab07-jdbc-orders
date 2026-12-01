package by.bseu.pp.lab07;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public final class Database implements ConnectionProvider {
    private final String url;
    private final String user;
    private final String password;
    public Database(String url, String user, String password) {
        if (url == null || url.isBlank() || user == null || password == null)
            throw new IllegalArgumentException("Нужны JDBC URL, user и password");
        this.url = url; this.user = user; this.password = password;
    }
    /** TODO 1. Откройте новое соединение через DriverManager. Не закрывайте его здесь. */
    @Override public Connection openConnection() throws SQLException {
        // TODO 1: реализуйте по методическим указаниям.
        return DriverManager.getConnection(url, user, password);
    }
}
