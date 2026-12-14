package net.jujju.webwebwebjava.data.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.jujju.webwebwebjava.data.dto.UserAccess;
import net.jujju.webwebwebjava.data.dto.UserDto;
import net.jujju.webwebwebjava.data.models.UserSignupFormModel;
import net.jujju.webwebwebjava.rest.RestPagination;
import net.jujju.webwebwebjava.services.db.IDbService;
import net.jujju.webwebwebjava.services.kdf.IKdfService;

/**
 *
 * @author Адмін
 */
@Singleton
public class UserDao {

    private final IDbService dbService;
    private final Logger logger;
    private final IKdfService kdfService;

    @Inject
    public UserDao(IDbService dbService, Logger logger, IKdfService kdfService) {
        this.dbService = dbService;
        this.logger = logger;
        this.kdfService = kdfService;
    }
    
    public long getUserAccessCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM user_accesses";
        try(Statement stmt = dbService.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
    
    public List<UserAccess> getUserAccesses(RestPagination pagination) throws SQLException {
        String sql = String.format(
                "SELECT ua.id, ua.user_id, ua.login, ua.salt, ua.dk, ua.role, u.name, u.email " +
                "FROM user_accesses ua " +
                "JOIN users u ON ua.user_id = u.id " +
                "ORDER BY u.created_at " +
                "LIMIT %d OFFSET %d",
                pagination.getPageSize(),
                pagination.getPageSize() * (pagination.getPage() - 1)
        );
        
        try(Statement stmt = dbService.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            List<UserAccess> ret = new ArrayList<>();
            while(rs.next()) {
                ret.add(UserAccess.fromResultSet(rs));
            }
            return ret;
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
    
    public long getUserCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";
        try(Statement stmt = dbService.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
    
    public List<UserDto> getUsers(RestPagination pagination) throws SQLException {
        String sql = String.format(
                "SELECT * FROM users ORDER BY created_at LIMIT %d OFFSET %d",
                pagination.getPageSize(),
                pagination.getPageSize() * (pagination.getPage() - 1)
        );
        try(Statement stmt = dbService.getConnection().createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            List<UserDto> ret = new ArrayList<>();
            while(rs.next()) {
                ret.add(UserDto.fromResultSet(rs));
            }
            return ret;
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
    
    public UserAccess authenticate(String login, String password) throws SQLException {
        String sql = "SELECT ua.*, u.`name`, u.email, u.created_at "
                + "FROM user_accesses ua "
                + "JOIN users u ON ua.user_id = u.id "
                + "WHERE ua.login = ?";
        UserAccess ua = null;
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, login);
            try(ResultSet rs = prep.executeQuery()) {
                if(rs.next()) {
                    ua = UserAccess.fromResultSet(rs);
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
        if (ua != null) {
            String dk = kdfService.dk(password, ua.getSalt());
            if (!dk.equals(ua.getDk())) {
                ua = null;
            }
        }
        return ua;
    }
    
    public UserAccess authorize(String token) throws SQLException {
        String sql = "SELECT * FROM user_accesses ua WHERE ua.id = ?";
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, token);
            try( ResultSet rs = prep.executeQuery() ) {
                if(rs.next()) {
                    return UserAccess.fromResultSet(rs);
                }
            }
        }
        catch( SQLException ex ) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
        return null;
    }
    
    public UserAccess authorizeWithDetails(String token) throws SQLException {
        String sql = "SELECT ua.id, ua.user_id, ua.login, ua.salt, ua.dk, ua.role, u.name " +
                     "FROM user_accesses ua " +
                     "JOIN users u ON ua.user_id = u.id " +
                     "WHERE ua.id = ?";
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, token);
            try( ResultSet rs = prep.executeQuery() ) {
                if(rs.next()) {
                    return UserAccess.fromResultSet(rs, true);
                }
            }
        } catch( SQLException ex ) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
        return null;
    }

    public void signupUser(UserSignupFormModel formModel) throws SQLException {
        signupUser(formModel, "guest");
    }

    public void signupUser(UserSignupFormModel formModel, String role) throws SQLException {
        String name = formModel.getName();
        String email = formModel.getEmail();
        String login = formModel.getLogin();
        String password = formModel.getPassword();

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is invalid");
        }
        if (email == null || email.trim().isEmpty() || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Email is invalid");
        }
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Login is invalid");
        }
        if (password == null || password.trim().isEmpty() || password.length() < 4) {
            throw new IllegalArgumentException("Password is invalid. Min Length: 4 characters");
        }
        
        String sql = "SELECT COUNT(*) FROM user_accesses WHERE `login` = ?";
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, login);
            try (ResultSet rs = prep.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalArgumentException("Login is already taken. Please choose another one.");
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }

        sql = "INSERT INTO users(id, name, email) VALUES (?, ?, ?)";
        String userId = UUID.randomUUID().toString();
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, userId);
            prep.setString(2, name);
            prep.setString(3, email);
            prep.executeUpdate();
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }

        sql = "INSERT INTO user_accesses(id, user_id, `login`, salt, dk, role) VALUES (UUID(), ?, ?, ?, ?, ?)";
        String salt = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String dk = kdfService.dk(password, salt);
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, userId);
            prep.setString(2, login);
            prep.setString(3, salt);
            prep.setString(4, dk);
            prep.setString(5, role);
            prep.executeUpdate();
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    public void seedData() throws SQLException {
        String sql = "INSERT INTO users(id, name, email) "
                + "VALUES ("
                + "'855e7ead-b69a-4b62-bbb6-f5082eca0557', "
                + "'Default Administrator', "
                + "'change_me@some.mail') "
                + "ON DUPLICATE KEY UPDATE "
                + "name='Default Administrator', "
                + "email='change_me@some.mail'";
        try (Statement stmt = dbService.getConnection().createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }

        sql = "INSERT INTO user_accesses(id, user_id, `login`, salt, dk, role) "
                + "VALUES ("
                + "'48331014-a62b-41bf-9f24-e7b4be48c071', "
                + "'855e7ead-b69a-4b62-bbb6-f5082eca0557', "
                + "'admin', "
                + "?, "
                + "?, "
                + "'admin') "
                + "ON DUPLICATE KEY UPDATE "
                + "user_id='855e7ead-b69a-4b62-bbb6-f5082eca0557', "
                + "`login`='admin', "
                + "role='admin', "
                + "salt=?, "
                + "dk=?";
        String salt = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String dk = kdfService.dk("root", salt);
        try (PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, salt);
            prep.setString(2, dk);
            prep.setString(3, salt);
            prep.setString(4, dk);
            prep.executeUpdate();
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                + "id CHAR(36) NOT NULL PRIMARY KEY,"
                + "`name` VARCHAR(64) NOT NULL,"
                + "email VARCHAR(128) NOT NULL,"
                + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "deleted_at DATETIME"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Statement statement = dbService.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }

        sql = "CREATE TABLE IF NOT EXISTS user_accesses ("
                + "id CHAR(36) NOT NULL PRIMARY KEY,"
                + "user_id VARCHAR(36) NOT NULL,"
                + "`login` VARCHAR(64) NOT NULL UNIQUE,"
                + "salt CHAR(16) NOT NULL,"
                + "dk CHAR(32) NOT NULL,"
                + "role VARCHAR(64)"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Statement statement = dbService.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
}
