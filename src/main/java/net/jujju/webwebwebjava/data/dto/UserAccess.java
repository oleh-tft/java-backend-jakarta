package net.jujju.webwebwebjava.data.dto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.UUID;

/**
 *
 * @author Адмін
 */
public class UserAccess {

    private UUID id;
    private UUID userId;
    private String login;
    private String salt;
    private String dk;
    private String role;

    private UserDto user;
    private String name;

    public static UserAccess fromResultSet(ResultSet rs) throws SQLException {
        return UserAccess.fromResultSet(rs, false);
    }

    public static UserAccess fromResultSet(ResultSet rs, boolean includeName) throws SQLException {
        UserAccess ua = new UserAccess();
        UUID userId = UUID.fromString(rs.getString("user_id"));
        ua.setId(UUID.fromString(rs.getString("id")));
        ua.setUserId(userId);
        ua.setLogin(rs.getString("login"));
        ua.setSalt(rs.getString("salt"));
        ua.setDk(rs.getString("dk"));
        ua.setRole(rs.getString("role"));

        if (includeName) {
            ua.setName(rs.getString("name"));
        } else {
            try {
                ua.setUser(new UserDto()
                        .setId(userId)
                        .setName(rs.getString("name"))
                        .setEmail(rs.getString("email"))
                        .setCreatedAt(new Date(rs.getTimestamp("created_at").getTime()))
                );
            } catch (SQLException ignored) {
            }
        }
        return ua;
    }

    public UserDto getUser() {
        return user;
    }

    public void setUser(UserDto user) {
        this.user = user;
    }

    public String getName() {
        return name;
    }

    public UserAccess setName(String name) {
        this.name = name;
        return this;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getDk() {
        return dk;
    }

    public void setDk(String dk) {
        this.dk = dk;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
