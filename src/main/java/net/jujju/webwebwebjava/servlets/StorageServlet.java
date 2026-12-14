package net.jujju.webwebwebjava.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import net.jujju.webwebwebjava.services.storage.IStorageService;

/**
 *
 * @author Адмін
 */

@Singleton
public class StorageServlet extends HttpServlet {
    public static final String SERVLET_PATH = "storage";
    public static String getPathPrefix(HttpServletRequest req) {
        return String.format(
                    "%s://%s:%d%s/%s/",
                    req.getScheme(),
                    req.getServerName(),
                    req.getServerPort(),
                    req.getContextPath(),
                    SERVLET_PATH
            );
    }
    private final IStorageService storageService;

    @Inject
    public StorageServlet(IStorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        int dotPosition = pathInfo.lastIndexOf('.');
        if (dotPosition < 0) {
            resp.setStatus(400);
            return;
        }
        String contentType;
        switch(pathInfo.substring(dotPosition)) {
            case ".jpg":
            case ".jpeg": contentType = "image/jpeg"; break;
            case ".png": contentType = "image/png"; break;
            case ".webp": contentType = "image/webp"; break;
            default: contentType = "application/octet-stream";
        }
        try(InputStream inputStream = storageService.getStream(pathInfo)) {
            resp.setHeader("Content-Type", contentType);
            inputStream.transferTo(resp.getOutputStream());
        }
        catch(IOException ignore) {
            resp.setStatus(404);
        }
    }
    
}
