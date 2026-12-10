package dao;

import data.ConnectionPool;

import java.sql.Connection;
import java.sql.SQLException;

public class SqlGatewayConnection {
    public static Connection getConnection() throws SQLException {
        return ConnectionPool.getInstance().getConnection();
    }
}
