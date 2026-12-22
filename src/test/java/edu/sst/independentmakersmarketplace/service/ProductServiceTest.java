package edu.sst.independentmakersmarketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import edu.sst.independentmakersmarketplace.dto.ProductCreateRequest;
import edu.sst.independentmakersmarketplace.dto.ProductPatchRequest;
import edu.sst.independentmakersmarketplace.dto.ProductResponse;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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

        when(profileService.getOrThrow(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found: 99"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(req));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void patchPreservesUnsetFields() {
        SellerProfile owner = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        owner.setId(1L);

        Product existing = new Product("Glazed tea mug", "Handmade blue stoneware mug", List.of("drinkware"), owner);
        existing.setId(10L);

        ProductPatchRequest req = new ProductPatchRequest();
        req.setName("Speckled tea mug");

        when(productRepo.findById(10L)).thenReturn(Optional.of(existing));
        when(productRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResponse res = service.patch(10L, req);

        assertEquals("Speckled tea mug", res.getName());
        assertEquals("Handmade blue stoneware mug", res.getDescription());
        assertEquals(List.of("drinkware"), res.getTags());
        assertEquals(1L, res.getOwnerId());
    }

    @Test
    void findByOwnerIdChecksOwnerExistsFirst() {
        when(profileService.getOrThrow(42L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found: 42"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.findByOwnerId(42L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void searchByTagReturnsMatchingListings() {
        SellerProfile owner = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        owner.setId(1L);
        Product mug = new Product("Glazed tea mug", "Handmade blue stoneware mug", List.of("drinkware"), owner);
        mug.setId(10L);

        when(productRepo.findDistinctByTag("DRINKWARE")).thenReturn(List.of(mug));

        List<ProductResponse> res = service.searchByTag("DRINKWARE");

        assertEquals(1, res.size());
        assertEquals("Glazed tea mug", res.get(0).getName());
    }
}

