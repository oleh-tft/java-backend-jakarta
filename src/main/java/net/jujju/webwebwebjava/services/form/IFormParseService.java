package net.jujju.webwebwebjava.services.form;

import jakarta.servlet.http.HttpServletRequest;

/**
 *
 * @author Адмін
 */
public interface IFormParseService {
    
    IFormParseResult parse(HttpServletRequest req) throws FormParseException;
    
}
