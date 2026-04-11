package com.example.dto;

/**
 * Request DTO for pagination parameters
 */
public class PaginationRequest {
    private final int page;
    private final int perPage;
    private final int offset;

    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_PER_PAGE = 10;
    public static final int MAX_PER_PAGE = 100;

    public PaginationRequest(Integer page, Integer perPage) {
        this.page = page != null && page > 0 ? page : DEFAULT_PAGE;
        this.perPage = perPage != null && perPage > 0
            ? Math.min(perPage, MAX_PER_PAGE)
            : DEFAULT_PER_PAGE;
        this.offset = (this.page - 1) * this.perPage;
    }

    public int getPage() {
        return page;
    }

    public int getPerPage() {
        return perPage;
    }

    public int getOffset() {
        return offset;
    }
}
