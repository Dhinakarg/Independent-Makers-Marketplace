package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SellerProfileService {

    private final SellerProfileRepository profileRepo;

    public SellerProfileService(SellerProfileRepository profileRepo) {
        this.profileRepo = profileRepo;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest req) {
        String email = req.getEmail().trim();
        ensureEmailAvailable(email, null);

        SellerProfile profile = new SellerProfile(
                req.getShopName().trim(),
                email,
                req.getDescription().trim(),
                cleanTags(req.getCategories())
        );

        return SellerProfileResponse.from(profileRepo.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return profileRepo.findAll().stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return SellerProfileResponse.from(getOrThrow(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest req) {
        SellerProfile profile = getOrThrow(id);
        String email = req.getEmail().trim();
        ensureEmailAvailable(email, id);

        profile.setShopName(req.getShopName().trim());
        profile.setEmail(email);
        profile.setDescription(req.getDescription().trim());
        profile.setCategories(cleanTags(req.getCategories()));

        return SellerProfileResponse.from(profileRepo.save(profile));
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest req) {
        SellerProfile profile = getOrThrow(id);

        if (req.getShopName() != null) {
            profile.setShopName(requireNonBlank(req.getShopName(), "Shop name cannot be blank"));
        }
        if (req.getEmail() != null) {
            String email = requireNonBlank(req.getEmail(), "Email cannot be blank");
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
        }
        if (req.getDescription() != null) {
            profile.setDescription(requireNonBlank(req.getDescription(), "Description cannot be blank"));
        }
        if (req.getCategories() != null) {
            profile.setCategories(cleanTags(req.getCategories()));
        }

        return SellerProfileResponse.from(profileRepo.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        String trimmed = requireNonBlank(tag, "Search tag is required");
        return profileRepo.findDistinctByTag(trimmed).stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    SellerProfile getOrThrow(Long id) {
        return profileRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller profile not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        profileRepo.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email is already in use: " + email);
            }
        });
    }

    private String requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }

    private List<String> cleanTags(List<String> raw) {
        if (raw == null || raw.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one category is required");
        }
        return raw.stream()
                .map(tag -> requireNonBlank(tag, "Category cannot be blank"))
                .toList();
    }
}

