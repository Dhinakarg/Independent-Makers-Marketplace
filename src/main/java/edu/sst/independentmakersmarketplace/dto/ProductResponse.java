package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.entity.Product;
import java.util.List;

public class ProductResponse {

    private Long id;
    private String name;
    private String description;
    private List<String> tags;
    private Long ownerId;

    public static ProductResponse from(Product product) {
        ProductResponse res = new ProductResponse();
        res.id = product.getId();
        res.name = product.getName();
        res.description = product.getDescription();
        res.tags = product.getTags() == null ? List.of() : List.copyOf(product.getTags());
        res.ownerId = product.getOwner().getId();
        return res;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getTags() {
        return tags;
    }

    public Long getOwnerId() {
        return ownerId;
    }
}

