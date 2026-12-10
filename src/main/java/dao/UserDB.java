package dao;

import data.ConnectionPool;
import model.User;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDB {
    public static int insert(User user) {
        String query
                = "INSERT INTO email_subscribers (EMAIL, FIRSTNAME, LASTNAME) "
                + "VALUES (?, ?, ?) ON CONFLICT (email) DO NOTHING";
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = pool.getConnection();
            preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, user.getEmail());
            preparedStatement.setString(2, user.getFirstName());
            preparedStatement.setString(3, user.getLastName());
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                DBUtil.closePrepareStatement(preparedStatement);
            } finally {
                pool.freeConnection(connection);
            }
        }
    }

    public static int update(User user) {
        String query
                = "UPDATE email_subscribers SET "
                + "FIRSTNAME = ?, "
                + "LASTNAME = ? "
                + "WHERE EMAIL = ?";
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = pool.getConnection();
            preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, user.getEmail());
            preparedStatement.setString(2, user.getFirstName());
            preparedStatement.setString(3, user.getLastName());
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                DBUtil.closePrepareStatement(preparedStatement);
            } finally {
                pool.freeConnection(connection);
            }
        }
    }

    public static int delete(User user) {
        String query
                = "DELETE FROM email_subscribers "
                + "WHERE EMAIL = ?";
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = pool.getConnection();
            preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, user.getEmail());
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                DBUtil.closePrepareStatement(preparedStatement);
            } finally {
                pool.freeConnection(connection);
            }
        }
    }

    public static boolean emailExists(String email) {
        String query
                = "SELECT EMAIL FROM email_subscribers "
                + "WHERE EMAIL = ?";
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = pool.getConnection();
            preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            try {
                return resultSet.next();
            } finally {
                DBUtil.closeResultSet(resultSet);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                DBUtil.closePrepareStatement(preparedStatement);
            } finally {
                pool.freeConnection(connection);
            }
        }
    }

    public static User selectUser(String email) {
        String query
                = "SELECT * FROM email_subscribers "
                + "WHERE EMAIL = ?";
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = pool.getConnection();
            preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            try {
                if (!resultSet.next()) {
                    return null;
                }
                return new User(resultSet.getString("email"),
                        resultSet.getString("firstname"), resultSet.getString("lastname"));
            } finally {
                DBUtil.closeResultSet(resultSet);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                DBUtil.closePrepareStatement(preparedStatement);
            } finally {
                pool.freeConnection(connection);
            }
        }
    }
}
