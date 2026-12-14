package net.jujju.webwebwebjava.ioc;

import com.google.inject.servlet.ServletModule;
import net.jujju.webwebwebjava.filters.*;
import net.jujju.webwebwebjava.servlets.*;

/**
 *
 * @author Адмін
 */
public class IocServletsModule extends ServletModule {

    @Override
    protected void configureServlets() {
        filter("/*").through(EncodingFilter.class);
        filter("/*").through(CorsFilter.class);
        filter("/*").through(AuthFilter.class);
        filter("/*").through(LoggerFilter.class);
        
        serve("/").with(HomeServlet.class);
        serve("/about").with(AboutServlet.class);
        serve("/admin").with(AdminServlet.class);
        serve("/admin/*").with(AdminServlet.class);
        serve("/cart").with(CartServlet.class);
        serve("/cart/*").with(CartServlet.class);
        serve("/db").with(DbServlet.class);
        serve("/gson").with(GsonServlet.class);
        serve("/privacy").with(PrivacyServlet.class);
        serve("/product/*").with(ProductServlet.class);
        serve("/section").with(ProductSectionServlet.class);
        serve("/section/*").with(ProductSectionServlet.class);
        serve("/user").with(UserServlet.class);
        serve("/user/*").with(UserServlet.class);
        
        serve("/" + StorageServlet.SERVLET_PATH + "/*").with(StorageServlet.class);
    }
    
}
