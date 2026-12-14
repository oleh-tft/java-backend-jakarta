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
import net.jujju.webwebwebjava.data.dto.ProductVersion;
import net.jujju.webwebwebjava.services.db.IDbService;

/**
 *
 * @author Адмін
 */
@Singleton
public class ProductVersionDao {
    
    private final IDbService dbService;
    private final Logger logger;
    
    @Inject
    public ProductVersionDao(IDbService dbService, Logger logger) {
        this.dbService = dbService;
        this.logger = logger;
    }
    
    public ProductVersion getById(String pvid) throws SQLException {
        String sql = "SELECT * FROM product_versions pv "
                + "JOIN products p ON pv.product_id = p.product_id "
                + "WHERE pv.product_version_id = ?";
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, pvid);
            try(ResultSet rs = prep.executeQuery()) {
                if (rs.next()) {
                    return ProductVersion.fromResultSet(rs);
                } else {
                    return null;
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
    
    public UUID addProductVersion(ProductVersion productVersion) throws SQLException {
        if (productVersion.getId() == null) {
            productVersion.setId(UUID.randomUUID());
        }
        String sql = "INSERT INTO product_versions(product_version_id, product_id,"
                + "product_version_title_addon, product_version_description_addon, product_version_slug_addon,"
                + "product_version_image_url, product_version_order,"
                + "product_version_price, product_version_stock) VALUES(?,?,?,?,?,?,?,?,?)";
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, productVersion.getId().toString());
            prep.setString(2, productVersion.getProductId().toString());
            prep.setString(3, productVersion.getTitleAddon());
            prep.setString(4, productVersion.getDescriptionAddon());
            prep.setString(5, productVersion.getSlugAddon());
            prep.setString(6, productVersion.getImageUrl());
            prep.setLong(7, productVersion.getOrderInPrice());
            prep.setDouble(8, productVersion.getPrice());
            prep.setLong(9, productVersion.getStock());
            prep.executeUpdate();
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
        return productVersion.getId();
    }
    
    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS product_versions ("
                + "product_version_id CHAR(36) NOT NULL PRIMARY KEY,"
                + "product_id CHAR(36) NOT NULL,"
                + "product_version_title_addon VARCHAR(64) NULL,"
                + "product_version_description_addon VARCHAR(512) NULL,"
                + "product_version_slug_addon VARCHAR(32) NULL,"
                + "product_version_image_url VARCHAR(128) NULL,"
                + "product_version_order BIGINT DEFAULT 1000000,"
                + "product_version_stock BIGINT DEFAULT 1,"
                + "product_version_price DECIMAL(18,2) NOT NULL,"
                + "product_version_deleted_at DATETIME NULL"
                + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Statement statement = dbService.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        } catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
}