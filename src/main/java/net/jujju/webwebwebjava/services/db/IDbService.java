package net.jujju.webwebwebjava.services.db;

import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author Адмін
 */
public interface IDbService {
    Connection getConnection() throws SQLException;
    boolean testConnection();
    void reconnect() throws SQLException;
}
