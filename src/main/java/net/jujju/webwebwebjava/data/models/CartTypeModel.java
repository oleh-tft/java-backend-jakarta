package net.jujju.webwebwebjava.data.models;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.jujju.webwebwebjava.data.dto.Cart;
import net.jujju.webwebwebjava.data.dto.CartItem;

/**
 *
 * @author Адмін
 */
public class CartTypeModel {

    public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
    private List<CartItem> cartItems = new ArrayList<>();
    private double price;
    private String id;
    private String createDt;
    private String deleteDt;
    private String orderDt;
    
    public static CartTypeModel fromCart(Cart cart) {
        return new CartTypeModel()
            .setCartItems(cart.getCartItems())
            .setId(cart.getId().toString())
            .setPrice(cart.getPrice())
            .setCreateDt(dateFormat.format(cart.getOpenAt()))
            .setDeleteDt(Objects.equals(cart.getStatus(), 0) ? dateFormat.format(cart.getCloseAt()) : null)
            .setOrderDt(Objects.equals(cart.getStatus(), 1) ? dateFormat.format(cart.getCloseAt()) : null);
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public CartTypeModel setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
        return this;
    }

    public double getPrice() {
        return price;
    }

    public CartTypeModel setPrice(double price) {
        this.price = price;
        return this;
    }

    public String getId() {
        return id;
    }

    public CartTypeModel setId(String id) {
        this.id = id;
        return this;
    }

    public String getCreateDt() {
        return createDt;
    }

    public CartTypeModel setCreateDt(String createDt) {
        this.createDt = createDt;
        return this;
    }

    public String getDeleteDt() {
        return deleteDt;
    }

    public CartTypeModel setDeleteDt(String deleteDt) {
        this.deleteDt = deleteDt;
        return this;
    }

    public String getOrderDt() {
        return orderDt;
    }

    public CartTypeModel setOrderDt(String orderDt) {
        this.orderDt = orderDt;
        return this;
    }
    
    
}
