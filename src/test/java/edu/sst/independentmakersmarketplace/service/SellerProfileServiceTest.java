package edu.sst.independentmakersmarketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePageResponse;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateSellerProfileEmailException;
import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;
import edu.sst.independentmakersmarketplace.exception.SellerProfileNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class SellerProfileServiceTest {

    @Mock
    private SellerProfileRepository profileRepo;

    @InjectMocks
    private SellerProfileService service;

    @Test
    void createSavesProfileAndTrimsFields() {
        SellerProfileCreateRequest req = new SellerProfileCreateRequest();
        req.setShopName("  Clay Studio  ");
        req.setEmail("  clay@example.test ");
        req.setDescription("  Makes ceramic kitchenware  ");
        req.setCategories(List.of(" ceramics "));

        SellerProfile saved = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        saved.setId(1L);

        when(profileRepo.findByEmailIgnoreCase("clay@example.test")).thenReturn(Optional.empty());
        when(profileRepo.saveAndFlush(any(SellerProfile.class))).thenReturn(saved);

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

        assertThrows(DuplicateSellerProfileEmailException.class, () -> service.create(req));
    }

    @Test
    void createTranslatesDbUniqueViolation() {
        SellerProfileCreateRequest req = new SellerProfileCreateRequest();
        req.setShopName("Clay Copy");
        req.setEmail("clay@example.test");
        req.setDescription("Concurrent duplicate");
        req.setCategories(List.of("ceramics"));

        when(profileRepo.findByEmailIgnoreCase("clay@example.test")).thenReturn(Optional.empty());
        when(profileRepo.saveAndFlush(any(SellerProfile.class))).thenThrow(new DataIntegrityViolationException("unique"));

        assertThrows(DuplicateSellerProfileEmailException.class, () -> service.create(req));
    }

    @Test
    void findByIdThrowsNotFoundWhenMissing() {
        when(profileRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(SellerProfileNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void patchRejectsExplicitNullForRequiredField() {
        SellerProfile existing = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        existing.setId(1L);

        SellerProfilePatchRequest req = new SellerProfilePatchRequest();
        req.setEmail(null);

        when(profileRepo.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(InvalidRequestException.class, () -> service.patch(1L, req));
    }

    @Test
    void patchEmptyBodyIsNoOpAndCanClearCategories() {
        SellerProfile existing = new SellerProfile("Clay Studio", "clay@example.test", "Makes ceramic kitchenware", List.of("ceramics"));
        existing.setId(1L);

        SellerProfilePatchRequest empty = new SellerProfilePatchRequest();
        when(profileRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(profileRepo.saveAndFlush(any(SellerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        SellerProfileResponse noOpRes = service.patch(1L, empty);
        assertEquals("Clay Studio", noOpRes.getShopName());
        assertEquals("clay@example.test", noOpRes.getEmail());
        assertEquals(List.of("ceramics"), noOpRes.getCategories());

        SellerProfilePatchRequest clearTags = new SellerProfilePatchRequest();
        clearTags.setCategories(List.of());

        SellerProfileResponse clearedRes = service.patch(1L, clearTags);
        assertEquals(List.of(), clearedRes.getCategories());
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
        when(profileRepo.saveAndFlush(any(SellerProfile.class))).thenAnswer(inv -> inv.getArgument(0));

        SellerProfileResponse res = service.replace(1L, req);

        assertEquals(1L, res.getId());
        assertEquals("Clay Studio v2", res.getShopName());
        assertEquals(List.of("pottery", "ceramics"), res.getCategories());
    }

    @Test
    void emptySearchPageSetsFirstAndLastTrue() {
        Page<SellerProfile> emptyPage = new PageImpl<>(List.of(), PageRequest.of(2, 10), 0);
        when(profileRepo.findDistinctByTag(any(), any(Pageable.class))).thenReturn(emptyPage);

        SellerProfilePageResponse res = service.searchByTag("woodwork", 2, 10);

        assertEquals(0, res.getTotalElements());
        assertEquals(0, res.getTotalPages());
        assertTrue(res.isFirst());
        assertTrue(res.isLast());
        assertTrue(res.getContent().isEmpty());
    }

    @Test
    void searchByTagRejectsBlankAndTooLongTag() {
        assertThrows(InvalidRequestException.class, () -> service.searchByTag("   ", 0, 10));
        assertThrows(InvalidRequestException.class, () -> service.searchByTag("a".repeat(41), 0, 10));
    }

    @Test
    void trimmedLengthValidationRejectsShortShopName() {
        SellerProfileCreateRequest req = new SellerProfileCreateRequest();
        req.setShopName("  A  ");
        req.setEmail("a@example.test");
        req.setDescription("Valid description");
        req.setCategories(List.of());

        assertThrows(InvalidRequestException.class, () -> service.create(req));
    }
}
