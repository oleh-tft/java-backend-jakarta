package net.jujju.webwebwebjava.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import net.jujju.webwebwebjava.services.hash.IHashService;
import net.jujju.webwebwebjava.services.timestamp.ITimestampService;

/**
 *
 * @author Адмін
 */
@Singleton
public class HomeServlet extends HttpServlet {
    private final IHashService _hashService;
    private final ITimestampService _timestampService;

    @Inject
    public HomeServlet(IHashService hashService, ITimestampService timestampService) {
        this._hashService = hashService;
        this._timestampService = timestampService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("servlet", "Home");
        req.setAttribute("hash", _hashService.hexDigest("123"));
        req.setAttribute("time10", _timestampService.getTimestampSeconds());
        req.setAttribute("time13", _timestampService.getTimestampMilliseconds());
        req.getRequestDispatcher("index.jsp")
                .forward(req, resp);
    }
}
