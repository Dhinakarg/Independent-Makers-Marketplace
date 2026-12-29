package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public class ProductPatchRequest {

    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    private String name;

    @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
    private String description;

    @Size(max = 10, message = "At most 10 tags are allowed")
    private List<@NotBlank(message = "Tag cannot be blank") @Size(min = 1, max = 40, message = "Tag must be between 1 and 40 characters") String> tags;

    @Positive(message = "Owner ID must be positive")
    private Long ownerId;

    private boolean namePresent;
    private boolean descriptionPresent;
    private boolean tagsPresent;
    private boolean ownerIdPresent;

    public ProductPatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
        this.tagsPresent = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public boolean hasName() {
        return namePresent;
    }

    public boolean hasDescription() {
        return descriptionPresent;
    }

    public boolean hasTags() {
        return tagsPresent;
    }

    public boolean hasOwnerId() {
        return ownerIdPresent;
    }
}
