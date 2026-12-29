package edu.sst.independentmakersmarketplace.service;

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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerProfileService {

    private final SellerProfileRepository profileRepo;

    public SellerProfileService(SellerProfileRepository profileRepo) {
        this.profileRepo = profileRepo;
    }

    @Transactional
    public SellerProfileResponse create(SellerProfileCreateRequest req) {
        String email = requireEmail(req.getEmail());
        ensureEmailAvailable(email, null);

        SellerProfile profile = new SellerProfile(
                requireLength(req.getShopName(), 2, 100, "Shop name"),
                email,
                requireLength(req.getDescription(), 5, 1000, "Description"),
                cleanTags(req.getCategories())
        );

        return SellerProfileResponse.from(saveProfile(profile, email));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse findAll(int page, int size) {
        return SellerProfilePageResponse.from(profileRepo.findAll(pageable(page, size)));
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return SellerProfileResponse.from(getOrThrow(id));
    }

    @Transactional
    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest req) {
        SellerProfile profile = getOrThrow(id);
        String email = requireEmail(req.getEmail());
        ensureEmailAvailable(email, id);

        profile.setShopName(requireLength(req.getShopName(), 2, 100, "Shop name"));
        profile.setEmail(email);
        profile.setDescription(requireLength(req.getDescription(), 5, 1000, "Description"));
        profile.setCategories(cleanTags(req.getCategories()));

        return SellerProfileResponse.from(saveProfile(profile, email));
    }

    @Transactional
    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest req) {
        SellerProfile profile = getOrThrow(id);
        String emailToReport = profile.getEmail();

        if (req.hasShopName()) {
            profile.setShopName(requireLength(req.getShopName(), 2, 100, "Shop name"));
        }
        if (req.hasEmail()) {
            String email = requireEmail(req.getEmail());
            ensureEmailAvailable(email, id);
            profile.setEmail(email);
            emailToReport = email;
        }
        if (req.hasDescription()) {
            profile.setDescription(requireLength(req.getDescription(), 5, 1000, "Description"));
        }
        if (req.hasCategories()) {
            profile.setCategories(cleanTags(req.getCategories()));
        }

        return SellerProfileResponse.from(saveProfile(profile, emailToReport));
    }

    @Transactional(readOnly = true)
    public SellerProfilePageResponse searchByTag(String tag, int page, int size) {
        String trimmed = requireLength(tag, 1, 40, "Search tag");
        return SellerProfilePageResponse.from(profileRepo.findDistinctByTag(trimmed, pageable(page, size)));
    }

    SellerProfile getOrThrow(Long id) {
        return profileRepo.findById(id)
                .orElseThrow(() -> new SellerProfileNotFoundException("Seller profile not found: " + id));
    }

    private SellerProfile saveProfile(SellerProfile profile, String email) {
        try {
            return profileRepo.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateSellerProfileEmailException("Contact email is already in use: " + email);
        }
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        profileRepo.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateSellerProfileEmailException("Contact email is already in use: " + email);
            }
        });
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

    private String requireEmail(String value) {
        if (value == null) {
            throw new InvalidRequestException("Email cannot be null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidRequestException("Email cannot be blank");
        }
        if (trimmed.length() > 254 || !trimmed.contains("@") || trimmed.startsWith("@") || trimmed.endsWith("@")) {
            throw new InvalidRequestException("Email must be valid and at most 254 characters");
        }
        return trimmed;
    }

    private List<String> cleanTags(List<String> raw) {
        if (raw == null) {
            throw new InvalidRequestException("Categories array cannot be null");
        }
        if (raw.size() > 10) {
            throw new InvalidRequestException("At most 10 categories are allowed");
        }
        return raw.stream()
                .map(tag -> requireLength(tag, 1, 40, "Category"))
                .toList();
    }
}
