package net.jujju.webwebwebjava.servlets;

import com.google.gson.Gson;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.jujju.webwebwebjava.data.dao.UserDao;
import net.jujju.webwebwebjava.data.dto.UserAccess;
import net.jujju.webwebwebjava.data.models.UserSignupFormModel;
import net.jujju.webwebwebjava.data.models.UserTypeModel;
import net.jujju.webwebwebjava.rest.RestMeta;
import net.jujju.webwebwebjava.rest.RestPagination;
import net.jujju.webwebwebjava.rest.RestResponse;
import net.jujju.webwebwebjava.rest.RestStatus;

/**
 *
 * @author Адмін
 */
@Singleton
public class UserServlet extends HttpServlet {

    private final UserDao userDao;
    private final Gson gson;
    private final Logger logger;
    private RestMeta meta = new RestMeta()
            .setServiceName("API 'Users'")
            .setManipulations(new String[]{"GET", "POST"})
            .setLinks(new HashMap<>(Map.ofEntries(
                    Map.entry("auth", "/"),
                    Map.entry("list", "/all")
            )));

    @Inject
    public UserServlet(UserDao userDao, Gson gson, Logger logger) {
        this.userDao = userDao;
        this.gson = gson;
        this.logger = logger;
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        meta.setServerTime(System.currentTimeMillis());
        super.service(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserSignupFormModel formModel = gson.fromJson(
                req.getReader(),
                UserSignupFormModel.class
        );
        RestResponse restResponse;
        meta.setDataType("null");
        try {
            userDao.signupUser(formModel);
            restResponse = RestResponse.Ok(meta, null);
        } catch (SQLException ex) {
            restResponse = RestResponse.ErrorInternal(meta, null);
        }
        resp.getWriter().print(gson.toJson(restResponse));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            this.authenticate(req, resp);
        } else if ("/all".equals(pathInfo)) {
            this.getAllUsers(req, resp);
        } else if ("/access".equals(pathInfo)) {
            this.getAccessList(req, resp);
        } else {
            resp.getWriter().print(
                    gson.toJson(
                            RestResponse.NotFound(
                                    new RestMeta()
                                            .setServiceName("API service 'Users'")
                                            .setDataType("string"),
                                    "Path not found: " + pathInfo
                            )));
        }
    }
    
    private void getAccessList(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RestResponse restResponse;
        RestPagination pagination;
        try {
            pagination = RestPagination.fromRequest(req, userDao.getUserAccessCount());
            restResponse = RestResponse.Ok(
                    meta
                        .setCacheTime(1000)
                        .setDataType("array")
                        .setPagination(pagination),
                    userDao.getUserAccesses(pagination)
            );
        } catch (SQLException ex) {
            restResponse = RestResponse.ErrorInternal(meta.setDataType("null"), null);
        } catch (Exception ex) {
            restResponse = RestResponse.BadRequest(meta.setDataType("string"), ex.getMessage());
        }

        resp.setContentType("application/json");
        resp.getWriter().print(gson.toJson(restResponse));
    }

    private void getAllUsers(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RestResponse restResponse;
        RestPagination pagination;
        try {
            pagination = RestPagination.fromRequest(req, userDao.getUserCount());
            restResponse = RestResponse.Ok(
                    meta
                        .setCacheTime(1000)
                        .setDataType("array")
                        .setPagination(pagination),
                    userDao.getUsers(pagination)
            );
        } catch (SQLException ex) {
            restResponse = RestResponse.ErrorInternal(meta.setDataType("null"), null);
        } catch (Exception ex) {
            restResponse = RestResponse.BadRequest(meta.setDataType("string"), ex.getMessage());
        }

        resp.getWriter().print(gson.toJson(restResponse));
    }

    private void authenticate(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        String authHeader = req.getHeader("Authorization");
        RestResponse restResponse;

        if (authHeader == null || authHeader.isEmpty()) {
            restResponse = new RestResponse(RestStatus.HeaderRequired, meta.setDataType("string"), "Missing 'Authorization' header");
        } else {
            String scheme = "Basic ";
            if (!authHeader.startsWith(scheme)) {
                restResponse = new RestResponse(RestStatus.HeaderMalformed, meta.setDataType("string"), "Authorization scheme must be " + scheme);
            } else {
                try {
                    String credentials = authHeader.substring(scheme.length());
                    String userPass = new String(Base64.getDecoder().decode(credentials));
                    String[] parts = userPass.split(":", 2);
                    
                    if (parts.length != 2) {
                        restResponse = new RestResponse(RestStatus.HeaderMalformed, meta.setDataType("string"), "User-Pass malformed");
                    } else {
                        UserAccess ua = userDao.authenticate(parts[0], parts[1]);
                        if (ua == null) {
                            restResponse = new RestResponse(RestStatus.Unauthorized, meta.setDataType("string"), "Credentials rejected");
                        } else {
                            UserTypeModel utm = new UserTypeModel()
                                .setAddress("Default Address")
                                .setDob( ua.getUser().getCreatedAt().toString() )
                                .setEmail( ua.getUser().getEmail() )
                                .setImageUrl(StorageServlet.getPathPrefix(req) + "no-photo.png")
                                .setLogin( ua.getLogin() )
                                .setName( ua.getUser().getName() )
                                .setToken( ua.getId().toString() );
                            restResponse = RestResponse.Ok(meta.setDataType("object"), utm);
                        }
                    }
                } catch (IllegalArgumentException ex) {
                    restResponse = new RestResponse(RestStatus.HeaderMalformed, meta.setDataType("string"), "Invalid Base64 encoding");
                } catch (SQLException ex) {
                    restResponse = RestResponse.ErrorInternal(meta.setDataType("string"), "Internal Error");
                }
            }
        }
        resp.setContentType("application/json");
        resp.getWriter().print(gson.toJson(restResponse));
    }
}
