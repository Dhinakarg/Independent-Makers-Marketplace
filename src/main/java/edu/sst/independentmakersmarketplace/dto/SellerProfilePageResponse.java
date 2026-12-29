package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import java.util.List;
import org.springframework.data.domain.Page;

public class SellerProfilePageResponse {

    private List<SellerProfileResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    public static SellerProfilePageResponse from(Page<SellerProfile> result) {
        SellerProfilePageResponse res = new SellerProfilePageResponse();
        boolean empty = result.getTotalElements() == 0;
        res.content = result.getContent().stream().map(SellerProfileResponse::from).toList();
        res.page = result.getNumber();
        res.size = result.getSize();
        res.totalElements = result.getTotalElements();
        res.totalPages = result.getTotalPages();
        res.first = empty || result.isFirst();
        res.last = empty || result.isLast();
        return res;
    }

    public List<SellerProfileResponse> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public boolean isLast() {
        return last;
    }
}

