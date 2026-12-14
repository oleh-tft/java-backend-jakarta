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
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.jujju.webwebwebjava.data.dao.CartDao;
import net.jujju.webwebwebjava.data.dao.ProductVersionDao;
import net.jujju.webwebwebjava.data.dto.Cart;
import net.jujju.webwebwebjava.data.dto.CartItem;
import net.jujju.webwebwebjava.data.dto.Product;
import net.jujju.webwebwebjava.data.dto.ProductVersion;
import net.jujju.webwebwebjava.data.dto.UserAccess;
import net.jujju.webwebwebjava.data.models.CartTypeModel;
import net.jujju.webwebwebjava.rest.RestMeta;
import net.jujju.webwebwebjava.rest.RestResponse;

/**
 *
 * @author Адмін
 */
@Singleton
public class CartServlet extends HttpServlet {

    private final CartDao cartDao;
    private final ProductVersionDao productVersionDao;
    private final Gson gson;
    private UUID userId;
    private final RestMeta meta = new RestMeta()
            .setManipulations(new String[]{"GET", "POST", "DELETE", "PATCH"})
            .setLinks(new HashMap<>(Map.ofEntries(
                    Map.entry("ActiveCart", "GET /cart"),
                    Map.entry("UpdateCartItemQuantity", "PATCH /cart?ciiud={cart-item-id}&inc={delta}"),
                    Map.entry("AddProductVersion", "POST /cart?pvid={product-version-id}"),
                    Map.entry("DropCartItem", "DELETE /cart?ciid={cart-item-id}"),
                    Map.entry("DropActiveCart", "DELETE /cart?status=0"),
                    Map.entry("CheckoutActiveCart", "DELETE /cart?status=1")
            )));

    @Inject
    public CartServlet(CartDao cartDao, Gson gson, ProductVersionDao productVersionDao) {
        this.cartDao = cartDao;
        this.gson = gson;
        this.productVersionDao = productVersionDao;
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        userId = null;
        UserAccess ua = (UserAccess) req.getAttribute("auth");
        meta.setServerTime(System.currentTimeMillis()).setServiceName("API 'User carts'");
        resp.setContentType("application/json");
        if (ua == null) {
            resp.getWriter().print(gson.toJson(RestResponse.Unauthorized(meta, null)));
        } else {
            userId = ua.getUserId();
            super.service(req, resp);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        RestResponse restResponse;
        if (pathInfo == null) {
            restResponse = this.getOpenCart(req);
        } else {
            String[] pathParts = pathInfo.split("/");
            restResponse = switch (pathParts[1]) {
                case "" ->
                    this.getOpenCart(req);
                case "history" ->
                    this.getCartHistory(req);
                case "ordered" ->
                    this.getOrderedCarts();
                case "dropped" ->
                    this.getDroppedCarts();
                case "id" ->
                    pathParts.length < 3
                    ? RestResponse.BadRequest(meta.setDataType("string"), "Path invalid: /cart/id/{id} required")
                    : this.getCartById(pathParts[2], req);
                case "repeat" ->
                    pathParts.length < 3
                    ? RestResponse.BadRequest(meta.setDataType("string"), "Path invalid: /cart/repeat/{id} required")
                    : this.repeatCartById(pathParts[2], req);
                default ->
                    RestResponse.NotFound(
                    meta.setDataType("string"),
                    "Path not found: " + pathInfo);
            };
        }
        resp.getWriter().print(gson.toJson(restResponse));
    }

    private RestResponse repeatCartById(String id, HttpServletRequest req) {
        meta.setParameters(Map.of("id", id));
        Cart cart;
        Cart activeCart;
        try {
            cart = cartDao.getCartById(id);
            activeCart = cartDao.getOrCreate(userId);
        } catch (SQLException ignored) {
            return RestResponse.ErrorInternal(meta, null);
        }
        if (cart == null) {
            return RestResponse.NotFound(meta, null);
        }
        {
            for (CartItem ci : cart.getCartItems()) {
                CartItem aci = activeCart
                        .getCartItems()
                        .stream()
                        .filter((c) -> c.getProductVersionId().equals(ci.getProductVersionId()))
                        .findFirst()
                        .orElse(null);
                if (aci == null) {
                    activeCart.getCartItems().add(ci.setId(null));
                } else {
                    int cnt = Math.max(aci.getQuantity(), ci.getQuantity());
                    aci.setQuantity(cnt);
                }
            }
            try {
                cartDao.cartToDb(activeCart);
                if (Objects.equals(cart.getStatus(), 0)) {
                    cartDao.hardDeleteCart(cart);
                }
            } catch (SQLException ignored) {
                return RestResponse.ErrorInternal(meta, null);
            }
        }
        return RestResponse.Ok(meta,
                getActiveCart(req)
        );
    }

    private RestResponse getCartById(String id, HttpServletRequest req) {
        meta.setParameters(Map.of("id", id));
        Cart cart;
        try {
            cart = cartDao.getCartById(id);
        } catch (SQLException ignored) {
            return RestResponse.ErrorInternal(meta, null);
        }
        if (cart == null) {
            return RestResponse.NotFound(meta, null);
        }
        if (!cart.getUserId().equals(userId)) {
            return RestResponse.Forbidden(meta.setDataType("string"), "This cart belongs to another user");
        }
        return RestResponse.Ok(meta, CartTypeModel.fromCart(cart.updateUrls(StorageServlet.getPathPrefix(req))));
    }

    private RestResponse getOpenCart(HttpServletRequest req) {
        Cart activeCart = getActiveCart(req);
        meta.setDataType(activeCart == null ? "null" : "object");
        return RestResponse.Ok(meta, activeCart);
    }

    private RestResponse getCartHistory(HttpServletRequest req) {
        String prefix = StorageServlet.getPathPrefix(req);
        try {
            return RestResponse.Ok(meta,
                    cartDao.userCartHistory(userId)
                            .stream()
                            .peek(cart -> {
                                for (CartItem ci : cart.getCartItems()) {
                                    ProductVersion pv = ci.getProductVersion();
                                    String imgUrl = pv.getImageUrl();
                                    if (pv.getImageUrl() != null) {
                                        pv.setImageUrl(prefix + imgUrl);
                                    }
                                    Product p = pv.getProduct();
                                    if (p != null) {
                                        imgUrl = p.getImageUrl();
                                        if (p.getImageUrl() != null) {
                                            p.setImageUrl(prefix + imgUrl);
                                        }
                                    }
                                }
                            })
                            .map(CartTypeModel::fromCart)
                            .sorted(Comparator.comparing(CartTypeModel::getCreateDt).reversed())
                            .toArray()
            );
        } catch (SQLException ignored) {
            return RestResponse.ErrorInternal(meta, null);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RestResponse restResponse = null;
        meta.setServiceName(meta.getServiceName() + ": Add Item");
        String pvid = req.getParameter("pvid");
        if (pvid == null) {
            restResponse = RestResponse.QueryParamMissed(
                    meta.setDataType("string"),
                    "'pvid' - product version id"
            );
        } else {
            ProductVersion pv = null;
            boolean isQueryOk;
            try {
                pv = productVersionDao.getById(pvid);
                isQueryOk = true;
            } catch (SQLException ex) {
                restResponse = RestResponse.ErrorInternal(
                        meta.setDataType("null"),
                        null
                );
                isQueryOk = false;
            }
            if (isQueryOk) {
                if (pv == null) {
                    restResponse = RestResponse.NotFound(
                            meta.setDataType("null"),
                            null
                    );
                } else if (pv.getDeletedAt() != null) {
                    restResponse = RestResponse.Unprocessable(
                            meta.setDataType("string"),
                            "Product version deleted"
                    );
                } else if (pv.getStock() == 0) {
                    restResponse = RestResponse.Unprocessable(
                            meta.setDataType("string"),
                            "Product out of stock"
                    );
                } else {
                    String cartItemId;
                    try {
                        cartItemId = cartDao.addToCart(userId, pv);
                        if (cartItemId == null) {
                            restResponse = RestResponse.AlreadyReported(meta.setDataType("string"), "Product is already in cart");
                        } else {
                            restResponse = RestResponse.Ok(meta.setDataType("object"), getActiveCart(req));
                        }
                    } catch (SQLException ex) {
                        restResponse = RestResponse.ErrorInternal(
                                meta.setDataType("null"),
                                null
                        );
                    }
                }
            }
        }

        resp.getWriter().print(gson.toJson(restResponse));
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RestResponse restResponse = null;
        meta.setServiceName(meta.getServiceName() + ": Update Cart Item Quantity");
        String ciid = req.getParameter("ciid");
        String inc = req.getParameter("inc");
        int delta = 0;
        CartItem item = null;
        boolean isProcessOk = false;

        if (ciid == null) {
            restResponse = RestResponse.QueryParamMissed(
                    meta.setDataType("string"),
                    "'ciid' - cart item id"
            );
        } else if (inc == null) {
            restResponse = RestResponse.QueryParamMissed(
                    meta.setDataType("string"),
                    "'inc' - delta to change quantity"
            );
        } else {
            try {
                delta = Integer.parseInt(inc);
                if (delta == 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ignore) {
                restResponse = RestResponse.ParameterInvalid(
                        meta.setDataType("string"),
                        "'inc' - must be non-zero integer"
                );
            }
        }

        if (delta != 0) {
            Cart cart = getActiveCart(req);
            if (cart == null) {
                restResponse = RestResponse.Unprocessable(
                        meta.setDataType("string"),
                        "User has no opened cart"
                );
            } else {
                item = cart.getCartItems().stream()
                        .filter((ci) -> ci.getId().toString().equals(ciid))
                        .findFirst().orElse(null);
                if (item == null) {
                    try {
                        if (cartDao.isCartItemExists(ciid)) {
                            restResponse = RestResponse.Unprocessable(
                                    meta.setDataType("string"),
                                    "User has no item in cart"
                            );
                        } else {
                            restResponse = RestResponse.NotFound(
                                    meta.setDataType("string"),
                                    "Cart item not found"
                            );
                        }
                    } catch (SQLException ex) {
                        restResponse = RestResponse.ErrorInternal(
                                meta.setDataType("null"),
                                "Internal Database Error"
                        );
                    }
                }
            }
        }

        if (item != null) {
            isProcessOk = false;
            ProductVersion pv = item.getProductVersion();
            if (pv == null) {
                restResponse = RestResponse.ErrorInternal(
                        meta.setDataType("string"),
                        "Error extraction product ProductVersion from cart item"
                );
            } else {
                Product p = pv.getProduct();
                if (p == null) {
                    restResponse = RestResponse.ErrorInternal(
                            meta.setDataType("string"),
                            "Error extraction Product from cart item"
                    );
                } else {
                    long newQuantity = item.getQuantity() + delta;
                    if (newQuantity < 0) {
                        restResponse = RestResponse.BadRequest(
                                meta.setDataType("string"),
                                "'inc' causes negative quantity"
                        );
                    } else if (newQuantity == 0) {
                        restResponse = RestResponse.BadRequest(
                                meta.setDataType("string"),
                                "'inc' causes zero quantity. For deletion use DELETE request"
                        );
                    } else if (newQuantity > pv.getStock()) {
                        restResponse = RestResponse.Conflict(
                                meta.setDataType("string"),
                                "'inc' exceeded stock limit"
                        );
                    } else {
                        isProcessOk = true;
                    }
                }
            }
        }

        if (isProcessOk) {
            try {
                cartDao.updateCartItem(item, delta);
                restResponse = RestResponse.Ok(
                        meta.setDataType("object"),
                        getActiveCart(req)
                );
            } catch (SQLException ignored) {
                restResponse = RestResponse.ErrorInternal(
                        meta.setDataType("null"),
                        null
                );
            }
        }

        resp.getWriter().print(gson.toJson(restResponse));
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RestResponse restResponse;
        String ciid = req.getParameter("ciid");
        restResponse = ciid != null
                ? dropCartItem(req)
                : switch (req.getParameter("status")) {
            case "0" ->
                dropActiveCart();
            case "1" ->
                checkoutActiveCart();
            case null ->
                RestResponse.QueryParamMissed(meta, "'ciid' or 'status' must be present");
            default ->
                RestResponse.ParameterInvalid(meta, "'status' only 0 or 1");
        };

        resp.getWriter().print(gson.toJson(restResponse));
    }

    private RestResponse getOrderedCarts() {
        try {
            return RestResponse.Ok(meta,
                    cartDao.getCartHistoryByStatus(userId, 1)
                            .stream()
                            .map(CartTypeModel::fromCart)
                            .toArray()
            );
        } catch (SQLException ignored) {
            return RestResponse.ErrorInternal(meta, null);
        }
    }

    private RestResponse getDroppedCarts() {
        try {
            return RestResponse.Ok(meta,
                    cartDao.getCartHistoryByStatus(userId, 0)
                            .stream()
                            .map(CartTypeModel::fromCart)
                            .toArray()
            );
        } catch (SQLException ignored) {
            return RestResponse.ErrorInternal(meta, null);
        }
    }

    private RestResponse dropCartItem(HttpServletRequest req) {
        String ciid = req.getParameter("ciid");
        meta.setServiceName(meta.getServiceName() + ": Drop Cart Item");

        try {
            Cart activeCart = cartDao.getUserActiveCart(userId);
            if (activeCart == null) {
                return RestResponse.Unprocessable(meta.setDataType("string"), "User has no open cart");
            }

            Cart itemCart = cartDao.getCartByCartItemId(ciid);

            if (itemCart == null) {
                return RestResponse.NotFound(meta.setDataType("string"), "Cart item not found");
            }

            if (!itemCart.getUserId().equals(userId)) {
                return RestResponse.Forbidden(meta.setDataType("string"), "Cart item belongs to another user");
            }

            if (!itemCart.getId().equals(activeCart.getId())) {
                return RestResponse.Conflict(meta.setDataType("string"), "Cart item does not belong to the active cart");
            }
            
            boolean isDeleteOk = cartDao.deleteCartItem(userId, ciid);
            if (isDeleteOk) {
                if (activeCart.getCartItems().isEmpty()) {
                    cartDao.hardDeleteCart(activeCart);
                }
            }
            if (isDeleteOk) {
                return RestResponse.Ok(meta.setDataType("object"), getActiveCart(req));
            } else {
                return RestResponse.ErrorInternal(meta.setDataType("string"), "Failed to delete item");
            }
        } catch (SQLException ignored) {
            return RestResponse.ErrorInternal(meta.setDataType("null"), null);
        }
    }

    private RestResponse dropActiveCart() {
        meta.setServiceName(meta.getServiceName() + ": Drop Active Cart");
        return setCartStatus((byte) 0);
    }

    private RestResponse checkoutActiveCart() {
        meta.setServiceName(meta.getServiceName() + ": Checkout Active Cart");
        return setCartStatus((byte) 1);
    }

    private RestResponse setCartStatus(byte status) {
        try {
            return cartDao.updateCartStatus(userId, status)
                    ? RestResponse.Ok(meta.setDataType("null"), null)
                    : RestResponse.Unprocessable(meta.setDataType("string"), "User has no open cart");
        } catch (SQLException ignored) {
            return RestResponse.ErrorInternal(meta.setDataType("null"), null);
        }
    }

    private Cart getActiveCart(HttpServletRequest req) {
        Cart activeCart;
        try {
            activeCart = cartDao.getUserActiveCart(userId);
        } catch (SQLException ignored) {
            return null;
        }
        if (activeCart == null) {
            return null;
        }
        String prefix = StorageServlet.getPathPrefix(req);
        for (CartItem ci : activeCart.getCartItems()) {
            ProductVersion pv = ci.getProductVersion();
            String imgUrl = pv.getImageUrl();
            if (pv.getImageUrl() != null) {
                pv.setImageUrl(prefix + imgUrl);
            }
            Product p = pv.getProduct();
            if (p != null) {
                imgUrl = p.getImageUrl();
                if (p.getImageUrl() != null) {
                    p.setImageUrl(prefix + imgUrl);
                }
            }
        }
        return activeCart;
    }

}
