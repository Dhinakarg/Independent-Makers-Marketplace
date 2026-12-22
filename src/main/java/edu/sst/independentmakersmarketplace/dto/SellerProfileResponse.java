package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import java.util.List;

public class SellerProfileResponse {

    private Long id;
    private String shopName;
    private String email;
    private String description;
    private List<String> categories;

    public static SellerProfileResponse from(SellerProfile profile) {
        SellerProfileResponse res = new SellerProfileResponse();
        res.id = profile.getId();
        res.shopName = profile.getShopName();
        res.email = profile.getEmail();
        res.description = profile.getDescription();
        res.categories = profile.getCategories() == null ? List.of() : List.copyOf(profile.getCategories());
        return res;
    }

    public Long getId() {
        return id;
    }

    public String getShopName() {
        return shopName;
    }

    public String getEmail() {
        return email;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getCategories() {
        return categories;
    }
}

