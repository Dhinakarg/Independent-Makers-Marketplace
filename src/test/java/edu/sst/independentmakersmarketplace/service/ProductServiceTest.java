package edu.sst.independentmakersmarketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPageResponse;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.ProductNotFoundException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepo;

    @Mock
    private SellerProfileService profileService;

    @InjectMocks
    private ProductService service;

    @Test
    void createSavesListingForExistingOwner() {
        SellerProfile owner = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        owner.setId(1L);

        ProductCreateRequest req = new ProductCreateRequest();
        req.setName("Glazed tea mug");
        req.setDescription("Handmade blue stoneware mug");
        req.setTags(List.of("drinkware"));
        req.setOwnerId(1L);

        Product saved = new Product("Glazed tea mug", "Handmade blue stoneware mug", List.of("drinkware"), owner);
        saved.setId(10L);

        when(profileService.getOrThrow(1L)).thenReturn(owner);
        when(productRepo.save(any(Product.class))).thenReturn(saved);

        ProductResponse res = service.create(req);

        assertEquals(10L, res.getId());
        assertEquals(1L, res.getOwnerId());
        assertEquals("Glazed tea mug", res.getName());
    }

    @Test
    void createFailsWhenOwnerMissing() {
        ProductCreateRequest req = new ProductCreateRequest();
        req.setName("Glazed tea mug");
        req.setDescription("Handmade blue stoneware mug");
        req.setTags(List.of("drinkware"));
        req.setOwnerId(99L);

        when(profileService.getOrThrow(99L)).thenThrow(new SellerProfileNotFoundException("Seller profile not found: 99"));

        assertThrows(SellerProfileNotFoundException.class, () -> service.create(req));
    }

    @Test
    void findByIdThrowsProductNotFound() {
        when(productRepo.findById(55L)).thenReturn(Optional.empty());
        assertThrows(ProductNotFoundException.class, () -> service.findById(55L));
    }

    @Test
    void patchPreservesUnsetFieldsAndRejectsExplicitNull() {
        SellerProfile owner = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        owner.setId(1L);

        Product existing = new Product("Glazed tea mug", "Handmade blue stoneware mug", List.of("drinkware"), owner);
        existing.setId(10L);

        when(productRepo.findById(10L)).thenReturn(Optional.of(existing));
        when(productRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductPatchRequest rename = new ProductPatchRequest();
        rename.setName("Speckled tea mug");
        ProductResponse res = service.patch(10L, rename);
        assertEquals("Speckled tea mug", res.getName());
        assertEquals("Handmade blue stoneware mug", res.getDescription());
        assertEquals(List.of("drinkware"), res.getTags());
        assertEquals(1L, res.getOwnerId());

        ProductPatchRequest nullOwner = new ProductPatchRequest();
        nullOwner.setOwnerId(null);
        assertThrows(InvalidRequestException.class, () -> service.patch(10L, nullOwner));
    }

    @Test
    void findByOwnerIdChecksOwnerExistsFirst() {
        when(profileService.getOrThrow(42L)).thenThrow(new SellerProfileNotFoundException("Seller profile not found: 42"));
        assertThrows(SellerProfileNotFoundException.class, () -> service.findByOwnerId(42L, 0, 10));
    }

    @Test
    void searchByTagReturnsPageResponse() {
        SellerProfile owner = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        owner.setId(1L);
        Product mug = new Product("Glazed tea mug", "Handmade blue stoneware mug", List.of("drinkware"), owner);
        mug.setId(10L);

        Page<Product> page = new PageImpl<>(List.of(mug), PageRequest.of(0, 10), 1);
        when(productRepo.findDistinctByTag(any(), any(Pageable.class))).thenReturn(page);

        ProductPageResponse res = service.searchByTag("DRINKWARE", 0, 10);

        assertEquals(1, res.getContent().size());
        assertEquals("Glazed tea mug", res.getContent().get(0).getName());
        assertEquals(1, res.getTotalPages());
        assertTrue(res.isFirst());
        assertTrue(res.isLast());
    }
}
