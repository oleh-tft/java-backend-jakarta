package net.jujju.webwebwebjava.data.models;

import java.util.List;
import net.jujju.webwebwebjava.data.dto.Product;
import net.jujju.webwebwebjava.data.dto.ProductSection;

/**
 *
 * @author Адмін
 */
public class AdminProductViewModel {
    
    private List<ProductSection> productSections;
    private List<Product> products;
    private String exceptionMessage;
    private String okMessage;
    private List<String> validationErrors;

    public List<Product> getProducts() {
        return products;
    }

    public AdminProductViewModel setProducts(List<Product> products) {
        this.products = products;
        return this;
    }
    
    public List<String> getValidationErrors() {
        return validationErrors;
    }

    public AdminProductViewModel setValidationErrors(List<String> validationErrors) {
        this.validationErrors = validationErrors;
        return this;
    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }

    public AdminProductViewModel setExceptionMessage(String exceptionMessage) {
        this.exceptionMessage = exceptionMessage;
        return this;
    }

    public String getOkMessage() {
        return okMessage;
    }

    public AdminProductViewModel setOkMessage(String okMessage) {
        this.okMessage = okMessage;
        return this;
    }
    
    

    public List<ProductSection> getProductSections() {
        return productSections;
    }

    public AdminProductViewModel setProductSections(List<ProductSection> productSections) {
        this.productSections = productSections;
        return this;
    }
    
}
