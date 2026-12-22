package edu.sst.independentmakersmarketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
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
class SellerProfileServiceTest {

    @Mock
    private SellerProfileRepository profileRepo;

    @InjectMocks
    private SellerProfileService service;

    @Test
    void createSavesProfileAndReturnsDto() {
        SellerProfileCreateRequest req = new SellerProfileCreateRequest();
        req.setShopName("Clay Studio");
        req.setEmail("clay@example.test");
        req.setDescription("Makes ceramic kitchenware");
        req.setCategories(List.of("ceramics"));

        SellerProfile saved = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        saved.setId(1L);

        when(profileRepo.findByEmailIgnoreCase("clay@example.test")).thenReturn(Optional.empty());
        when(profileRepo.save(any(SellerProfile.class))).thenReturn(saved);

        SellerProfileResponse res = service.create(req);

        assertEquals(1L, res.getId());
        assertEquals("Clay Studio", res.getShopName());
        assertEquals(List.of("ceramics"), res.getCategories());
    }

    @Test
    void createRejectsDuplicateEmail() {
        SellerProfileCreateRequest req = new SellerProfileCreateRequest();
        req.setShopName("Clay Copy");
        req.setEmail("CLAY@example.test");
        req.setDescription("Duplicate email check");
        req.setCategories(List.of("ceramics"));

        SellerProfile existing = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        existing.setId(1L);

        when(profileRepo.findByEmailIgnoreCase("CLAY@example.test")).thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.create(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void findByIdThrowsNotFoundWhenMissing() {
        when(profileRepo.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.findById(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void patchPreservesUnsetAndNullFields() {
        SellerProfile existing = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        existing.setId(1L);

        SellerProfilePatchRequest req = new SellerProfilePatchRequest();
        req.setDescription("Updated ceramic studio");
        req.setEmail(null);

        when(profileRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepo.save(any(SellerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        SellerProfileResponse res = service.patch(1L, req);

        assertEquals("Clay Studio", res.getShopName());
        assertEquals("clay@example.test", res.getEmail());
        assertEquals("Updated ceramic studio", res.getDescription());
        assertEquals(List.of("ceramics"), res.getCategories());
    }

    @Test
    void replaceAllowsKeepingSameEmail() {
        SellerProfile existing = new SellerProfile("Clay Studio", "clay@example.test", "Old description", List.of("ceramics"));
        existing.setId(1L);

        SellerProfileReplaceRequest req = new SellerProfileReplaceRequest();
        req.setShopName("Clay Studio v2");
        req.setEmail("clay@example.test");
        req.setDescription("New description");
        req.setCategories(List.of("pottery", "ceramics"));

        when(profileRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepo.findByEmailIgnoreCase("clay@example.test")).thenReturn(Optional.of(existing));
        when(profileRepo.save(any(SellerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        SellerProfileResponse res = service.replace(1L, req);

        assertEquals(1L, res.getId());
        assertEquals("Clay Studio v2", res.getShopName());
        assertEquals(List.of("pottery", "ceramics"), res.getCategories());
    }

    @Test
    void searchByTagRejectsBlankTag() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.searchByTag("   "));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}

