/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.jujju.webwebwebjava.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mysql.cj.jdbc.MysqlDataSource;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import net.jujju.webwebwebjava.data.dao.*;
import net.jujju.webwebwebjava.services.db.IDbService;

/**
 *
 * @author Адмін
 */
@Singleton
public class DbServlet extends HttpServlet {
    private final IDbService dbService;
    private final UserDao userDao;
    private final ProductSectionDao productSectionDao;
    private final ProductDao productDao;
    private final ProductVersionDao productVersionDao;
    private final CartDao cartDao;
    

    @Inject
    public DbServlet(IDbService dbService, UserDao userDao, ProductSectionDao productSectionDao, ProductDao productDao, ProductVersionDao productVersionDao, CartDao cartDao) {
        this.dbService = dbService;
        this.userDao = userDao;
        this.productSectionDao = productSectionDao;
        this.productDao = productDao;
        this.productVersionDao = productVersionDao;
        this.cartDao = cartDao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Connection connection = null;
        try {
            connection = dbService.getConnection();
            req.setAttribute("connection", "Ok");
        } catch (SQLException ex) {
            req.setAttribute("connection", ex.getMessage());
        }
        
        if (connection != null) {
            
            String attr = "";
            try {
                userDao.createTable();
                attr = "Create Tables OK";
                userDao.seedData();
                attr += ", Seed Data OK";
                
                productSectionDao.createTable();
                attr += "<br/> productSection: Create Tables OK ";
                productDao.createTable();
                attr += "<br/> product: Create Tables OK ";
                productVersionDao.createTable();
                attr += "<br/> productVersion: Create Tables OK ";
                cartDao.createTable();
                attr += "<br/> cartDao: Create Tables OK";
                
                productSectionDao.seedData();
                attr += "<br/> Seed Data OK";
            }
            catch (SQLException ex) {
                attr += "<br/>" + ex.getMessage();
            }
            req.setAttribute("sql", attr);
            
            String sql = "select current_timestamp, current_date " +
            "union all " +
            "select current_timestamp, current_date";
            try(Statement statement = connection.createStatement();
                ResultSet rs = statement.executeQuery(sql);
            ) {
                StringBuilder sb = new StringBuilder();
                while( rs.next() ) {
                    sb.append(
                            rs.getTimestamp(1)
                            .toInstant().toString()
                    )
                    .append(" ")
                    .append(
                            rs.getDate(2)
                            .toString())
                    .append("<br>");
                }
                req.setAttribute("sql2", sb.toString());
            }
            catch (SQLException ex) {
                req.setAttribute("sql", ex.getMessage());
            }
            String name = req.getParameter("name");
            if (name != null) {
                sql = "SELECT CONCAT('Hello, ', ?)";
                try(PreparedStatement prep = connection.prepareStatement(sql)) {
                    prep.setString(1, name);
                    ResultSet rs = prep.executeQuery();
                    rs.next();
                    req.setAttribute("sql3", rs.getString(1));
                    rs.close();
                }
                catch (SQLException ex) {
                    req.setAttribute("sql3", ex.getMessage());
                }
            }
            
            
            String uuidSql = "SELECT UUID() AS uuid_val";
            try (Statement statement = connection.createStatement();
                 ResultSet rs = statement.executeQuery(uuidSql)) {
                if (rs.next()) {
                    req.setAttribute("sql4", rs.getString("uuid_val"));
                }
            } catch (SQLException ex) {
                req.setAttribute("sql4", ex.getMessage());
            }
        }

        req.setAttribute("servlet", "db");
        req.getRequestDispatcher("index.jsp").forward(req, resp);
    }

}
