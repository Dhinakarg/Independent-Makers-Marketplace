package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPageResponse;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.ProductNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        if (req.getOwnerId() == null || req.getOwnerId() <= 0) {
            throw new InvalidRequestException("Owner ID must be positive");
        }
        SellerProfile owner = profileService.getOrThrow(req.getOwnerId());

        Product product = new Product(
                requireLength(req.getName(), 2, 100, "Product name"),
                requireLength(req.getDescription(), 5, 1000, "Description"),
                cleanTags(req.getTags()),
                owner
        );

        return ProductResponse.from(productRepo.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findAll(int page, int size) {
        return ProductPageResponse.from(productRepo.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(getOrThrow(id));
    }

    @Transactional
    public ProductResponse replace(Long id, ProductReplaceRequest req) {
        Product product = getOrThrow(id);
        if (req.getOwnerId() == null || req.getOwnerId() <= 0) {
            throw new InvalidRequestException("Owner ID must be positive");
        }
        SellerProfile owner = profileService.getOrThrow(req.getOwnerId());

        product.setName(requireLength(req.getName(), 2, 100, "Product name"));
        product.setDescription(requireLength(req.getDescription(), 5, 1000, "Description"));
        product.setTags(cleanTags(req.getTags()));
        product.setOwner(owner);

        return ProductResponse.from(productRepo.save(product));
    }

    @Transactional
    public ProductResponse patch(Long id, ProductPatchRequest req) {
        Product product = getOrThrow(id);

        if (req.hasName()) {
            product.setName(requireLength(req.getName(), 2, 100, "Product name"));
        }
        if (req.hasDescription()) {
            product.setDescription(requireLength(req.getDescription(), 5, 1000, "Description"));
        }
        if (req.hasTags()) {
            product.setTags(cleanTags(req.getTags()));
        }
        if (req.hasOwnerId()) {
            if (req.getOwnerId() == null || req.getOwnerId() <= 0) {
                throw new InvalidRequestException("Owner ID must be positive");
            }
            SellerProfile owner = profileService.getOrThrow(req.getOwnerId());
            product.setOwner(owner);
        }

        return ProductResponse.from(productRepo.save(product));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse searchByTag(String tag, int page, int size) {
        String trimmed = requireLength(tag, 1, 40, "Search tag");
        return ProductPageResponse.from(productRepo.findDistinctByTag(trimmed, pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findByOwnerId(Long ownerId, int page, int size) {
        profileService.getOrThrow(ownerId);
        return ProductPageResponse.from(productRepo.findByOwner_Id(ownerId, pageable(page, size)));
    }

    private Product getOrThrow(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
    }

    private Pageable pageable(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("Page must be 0 or greater");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestException("Size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    private String requireLength(String value, int min, int max, String label) {
        if (value == null) {
            throw new InvalidRequestException(label + " cannot be null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidRequestException(label + " cannot be blank");
        }
        if (trimmed.length() < min || trimmed.length() > max) {
            throw new InvalidRequestException(label + " must be between " + min + " and " + max + " characters");
        }
        return trimmed;
    }

    private List<String> cleanTags(List<String> raw) {
        if (raw == null) {
            throw new InvalidRequestException("Tags array cannot be null");
        }
        if (raw.size() > 10) {
            throw new InvalidRequestException("At most 10 tags are allowed");
        }
        return raw.stream()
                .map(tag -> requireLength(tag, 1, 40, "Tag"))
                .toList();
    }
}
