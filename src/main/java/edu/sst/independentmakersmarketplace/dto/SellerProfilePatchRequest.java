package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public class SellerProfilePatchRequest {

    @Size(min = 2, max = 100, message = "Shop name must be between 2 and 100 characters")
    private String shopName;

    @Email(message = "Email must be valid")
    @Size(max = 254, message = "Email must be at most 254 characters")
    private String email;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "At most 10 categories are allowed")
    private List<@NotBlank(message = "Category cannot be blank") @Size(min = 1, max = 40, message = "Category must be between 1 and 40 characters") String> categories;

    private boolean shopNamePresent;
    private boolean emailPresent;
    private boolean descriptionPresent;
    private boolean categoriesPresent;

    public SellerProfilePatchRequest() {
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
        this.shopNamePresent = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
        this.categoriesPresent = true;
    }

    public boolean hasShopName() {
        return shopNamePresent;
    }

    public boolean hasEmail() {
        return emailPresent;
    }

    public boolean hasDescription() {
        return descriptionPresent;
    }

    public boolean hasCategories() {
        return categoriesPresent;
    }
}
