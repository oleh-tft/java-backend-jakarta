/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package net.jujju.webwebwebjava.filters;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import net.jujju.webwebwebjava.data.dao.UserDao;

/**
 *
 * @author Адмін
 */
//@WebFilter("/*")
@Singleton
public class AuthFilter implements Filter {
    
    private final UserDao userDao;

    @Inject
    public AuthFilter(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public void doFilter(ServletRequest sr, ServletResponse sr1, FilterChain fc) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) sr;
        String token = null;
        String authHeader = req.getHeader("Authorization");
        if (authHeader != null) {
            String authScheme = "Bearer ";
            if (authHeader.startsWith(authScheme)) {
                token = authHeader.substring(authScheme.length());
                try {
                    sr.setAttribute("auth", userDao.authorize(token));
                } catch (SQLException ignored) {}
            }
        }
        
        if (token == null) {
            token = req.getParameter("ua");
        }

        if (token != null) {
            try {
                sr.setAttribute("auth", userDao.authorizeWithDetails(token));
            } catch (SQLException ignored) {}
        }
        
        fc.doFilter(sr, sr1);
    }
    
}
