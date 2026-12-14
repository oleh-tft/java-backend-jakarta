package net.jujju.webwebwebjava.servlets;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.jujju.webwebwebjava.data.dao.ProductDao;
import net.jujju.webwebwebjava.data.dao.ProductSectionDao;
import net.jujju.webwebwebjava.data.dao.ProductVersionDao;
import net.jujju.webwebwebjava.data.dto.Product;
import net.jujju.webwebwebjava.data.dto.ProductSection;
import net.jujju.webwebwebjava.data.dto.ProductVersion;
import net.jujju.webwebwebjava.data.models.AdminProductViewModel;
import net.jujju.webwebwebjava.services.form.FormParseException;
import net.jujju.webwebwebjava.services.form.IFormParseResult;
import net.jujju.webwebwebjava.services.form.IFormParseService;
import net.jujju.webwebwebjava.services.storage.IStorageService;

/**
 *
 * @author Адмін
 */
@Singleton
public class AdminServlet extends HttpServlet {

    private final ProductSectionDao productSectionDao;
    private final ProductDao productDao;
    private final ProductVersionDao productVersionDao;
    private final IStorageService storageService;
    private final IFormParseService formParseService;

    @Inject
    public AdminServlet(ProductSectionDao productSectionDao, ProductDao productDao, ProductVersionDao productVersionDao, IStorageService storageService, IFormParseService formParseService) {
        this.productSectionDao = productSectionDao;
        this.productDao = productDao;
        this.productVersionDao = productVersionDao;
        this.storageService = storageService;
        this.formParseService = formParseService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("servlet", "admin");
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            homeView(req, resp);
        } else if ("/product".equals(pathInfo)) {
            productView(req, resp);
        } else if ("/section".equals(pathInfo)) {
            sectionView(req, resp);
        } else {
            notFoundView(req, resp);
        }
    }

    private void notFoundView(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        req.setAttribute("pathInfo", "404");

        req.getRequestDispatcher("../index.jsp").forward(req, resp);
    }

    private void homeView(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("pathInfo", "home");
        String pathInfo = req.getPathInfo();
        (pathInfo == null
                ? req.getRequestDispatcher("/index.jsp")
                : req.getRequestDispatcher("../index.jsp")).forward(req, resp);
    }

    private void productView(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("pathInfo", "product");
        try {
            req.setAttribute("viewModel", new AdminProductViewModel().setProductSections(productSectionDao.getSections()).setProducts(productDao.getAllProducts()));
        } catch (SQLException ex) {

        }
        req.getRequestDispatcher("../index.jsp").forward(req, resp);
    }

    private void sectionView(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("pathInfo", "section");
        try {
            req.setAttribute("viewModel", new AdminProductViewModel().setProductSections(productSectionDao.getSections()).setProducts(productDao.getAllProducts()));
        } catch (SQLException ex) {

        }
        req.getRequestDispatcher("../index.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("servlet", "admin");
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || "/".equals(pathInfo)) {
            homeView(req, resp);
        } else if ("/product".equals(pathInfo)) {
            processProductForm(req, resp);
        } else if ("/product-version".equals(pathInfo)) {
            processProductVersionForm(req, resp);
        } else if ("/section".equals(pathInfo)) {
            processSectionForm(req, resp);
        } else {
            notFoundView(req, resp);
        }
    }

    private void processProductVersionForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AdminProductViewModel viewModel = new AdminProductViewModel();
        try {
            viewModel.setProductSections(productSectionDao.getSections()).setProducts(productDao.getAllProducts());
            IFormParseResult form = formParseService.parse(req);
            String filename = storageService.save(form.getFiles().get("product-version-image"));
            Map<String, String> fields = form.getFields();
            List<String> errors = new ArrayList<>();

            String title = fields.get("product-version-title");
            if (title == null || title.trim().isEmpty()) {
                errors.add("Назва версії є обов'язковою.");
            } else if (title.length() > 64) {
                errors.add("Назва версії не може перевищувати 64 символи.");
            }

            String slug = fields.get("product-version-slug");
            if (slug == null || slug.trim().isEmpty()) {
                errors.add("slug версії є обов'язковим.");
            } else if (slug.length() > 64) {
                errors.add("slug версії не може перевищувати 64 символи.");
            }

            if (!errors.isEmpty()) {
                viewModel.setValidationErrors(errors);
            } else {
                ProductVersion productVersion = new ProductVersion()
                        .setTitleAddon(title)
                        .setDescriptionAddon(fields.get("product-version-description"))
                        .setSlugAddon(slug)
                        .setOrderInPrice(Long.parseLong(fields.get("product-version-order")))
                        .setPrice(Double.parseDouble(fields.get("product-version-price")))
                        .setStock(Long.parseLong(fields.get("product-version-stock")))
                        .setImageUrl(filename)
                        .setProductId(UUID.fromString(fields.get("product-id")));
                UUID productVersionId = productVersionDao.addProductVersion(productVersion);
                viewModel.setOkMessage(
                        "New ID: " + productVersionId);
            }

        } catch (IOException | SQLException | FormParseException ex) {
            viewModel.setExceptionMessage(ex.getMessage());
        }
        req.setAttribute("viewModel", viewModel);
        req.setAttribute("pathInfo", "product");
        req.getRequestDispatcher("../index.jsp").forward(req, resp);
    }

    private void processProductForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AdminProductViewModel viewModel = new AdminProductViewModel();
        try {
            viewModel.setProductSections(productSectionDao.getSections()).setProducts(productDao.getAllProducts());
            IFormParseResult form = formParseService.parse(req);
            Map<String, String> fields = form.getFields();
            List<String> errors = new ArrayList<>();

            String title = fields.get("product-title");
            if (title == null || title.trim().isEmpty()) {
                errors.add("Назва товару є обов'язковою.");
            } else if (title.length() > 64) {
                errors.add("Назва товару не може перевищувати 64 символи.");
            }

            String slug = fields.get("product-slug");
            if (slug == null || slug.trim().isEmpty()) {
                errors.add("slug товару є обов'язковим.");
            } else if (slug.length() > 64) {
                errors.add("slug товару не може перевищувати 64 символи.");
            }

            double price = 0;
            try {
                price = Double.parseDouble(fields.get("product-price"));
                if (price <= 0) {
                    errors.add("Ціна повинна бути більшою за нуль.");
                }
            } catch (Exception e) {
                errors.add("Вказано некоректний формат ціни.");
            }

            if (!errors.isEmpty()) {
                viewModel.setValidationErrors(errors);
            } else {
                String filename = storageService.save(form.getFiles().get("product-image"));

                Product product = new Product()
                        .setTitle(title)
                        .setDescription(fields.get("product-description"))
                        .setSectionId(UUID.fromString(fields.get("product-section-id")))
                        .setSlug(slug)
                        .setImageUrl(filename)
                        .setOrderInPrice(Long.parseLong(fields.get("product-order")));
                ProductVersion productVersion = new ProductVersion()
                        .setOrderInPrice(1)
                        .setPrice(price)
                        .setStock(Long.parseLong(fields.get("product-stock")));
                UUID productId = productDao.addProduct(product);
                productVersion.setProductId(productId);
                UUID productVersionId = productVersionDao.addProductVersion(productVersion);
                viewModel.setOkMessage("newIDs: " + productId + ", " + productVersionId);
            }
        } catch (IOException | SQLException | FormParseException ex) {
            viewModel.setExceptionMessage(ex.getMessage());
        }
        req.setAttribute("viewModel", viewModel);
        req.setAttribute("pathInfo", "product");
        req.getRequestDispatcher("../index.jsp").forward(req, resp);
    }

    private void processSectionForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AdminProductViewModel viewModel = new AdminProductViewModel();
        try {
            viewModel.setProductSections(productSectionDao.getSections()).setProducts(productDao.getAllProducts());
            IFormParseResult form = formParseService.parse(req);
            Map<String, String> fields = form.getFields();
            List<String> errors = new ArrayList<>();

            String title = fields.get("section-title");
            if (title == null || title.trim().isEmpty()) {
                errors.add("Назва секції є обов'язковою.");
            } else if (title.length() > 64) {
                errors.add("Назва секції не може перевищувати 64 символи.");
            }

            String slug = fields.get("section-slug");
            if (slug == null || slug.trim().isEmpty()) {
                errors.add("slug секції є обов'язковим.");
            } else if (slug.length() > 64) {
                errors.add("slug секції не може перевищувати 64 символи.");
            }

            if (!errors.isEmpty()) {
                viewModel.setValidationErrors(errors);
            } else {
                String filename = storageService.save(form.getFiles().get("section-image"));

                ProductSection section = new ProductSection()
                        .setTitle(title)
                        .setDescription(fields.get("section-description"))
                        .setSlug(slug)
                        .setImageUrl(filename)
                        .setOrderInPrice(Long.parseLong(fields.get("section-order")));
                String parentId = fields.get("section-parent-id");
                if (parentId != null && !"".equals(parentId)) {
                    section.setParentId(UUID.fromString(parentId));
                }

                UUID sectionId = productSectionDao.addProductSection(section);
                viewModel.setOkMessage("newIDs: " + sectionId);
            }
        } catch (IOException | SQLException | FormParseException ex) {
            viewModel.setExceptionMessage(ex.getMessage());
        }
        req.setAttribute("viewModel", viewModel);
        req.setAttribute("pathInfo", "section");
        req.getRequestDispatcher("../index.jsp").forward(req, resp);
    }
}
