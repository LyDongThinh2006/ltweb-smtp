package data;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class ConnectionPool {
    private static ConnectionPool instance;

    private final DataSource dataSource;

    private ConnectionPool() {
        try {
            dataSource = InitialContext.doLookup("java:comp/env/jdbc/sqlconnection");
        } catch (NamingException e) {
            throw new IllegalStateException("Tomcat JNDI resource jdbc/sqlconnection is unavailable", e);
        }
    }

    public static synchronized ConnectionPool getInstance() {
        if (instance == null) {
            instance = new ConnectionPool();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void freeConnection(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
