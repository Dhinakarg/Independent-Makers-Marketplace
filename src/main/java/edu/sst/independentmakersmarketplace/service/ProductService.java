package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository productRepo;
    private final SellerProfileService profileService;

    public ProductService(ProductRepository productRepo, SellerProfileService profileService) {
        this.productRepo = productRepo;
        this.profileService = profileService;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest req) {
        SellerProfile owner = profileService.getOrThrow(req.getOwnerId());

        Product product = new Product(
                req.getName().trim(),
                req.getDescription().trim(),
                cleanTags(req.getTags()),
                owner
        );

        return ProductResponse.from(productRepo.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepo.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(getOrThrow(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest req) {
        Product product = getOrThrow(id);
        SellerProfile owner = profileService.getOrThrow(req.getOwnerId());

        product.setName(req.getName().trim());
        product.setDescription(req.getDescription().trim());
        product.setTags(cleanTags(req.getTags()));
        product.setOwner(owner);

        return ProductResponse.from(productRepo.save(product));
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest req) {
        Product product = getOrThrow(id);

        if (req.getName() != null) {
            product.setName(requireNonBlank(req.getName(), "Product name cannot be blank"));
        }
        if (req.getDescription() != null) {
            product.setDescription(requireNonBlank(req.getDescription(), "Description cannot be blank"));
        }
        if (req.getTags() != null) {
            product.setTags(cleanTags(req.getTags()));
        }
        if (req.getOwnerId() != null) {
            SellerProfile owner = profileService.getOrThrow(req.getOwnerId());
            product.setOwner(owner);
        }

        return ProductResponse.from(productRepo.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        String trimmed = requireNonBlank(tag, "Search tag is required");
        return productRepo.findDistinctByTag(trimmed).stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        profileService.getOrThrow(ownerId);
        return productRepo.findByOwner_Id(ownerId).stream()
                .map(ProductResponse::from)
                .toList();
    }

    private Product getOrThrow(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private List<String> cleanTags(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one tag is required");
        }
        return raw.stream()
                .map(tag -> requireNonBlank(tag, "Tag cannot be blank"))
                .toList();
    }
}

