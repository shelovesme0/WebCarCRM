package ua.kpi.webcarcrm.common.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/**
 * One page of a list endpoint. Used instead of Spring's {@code Page} so the JSON shape is stable.
 *
 * @param content       items on this page
 * @param page          zero-based page number
 * @param size          requested page size
 * @param totalElements total number of matching items
 * @param totalPages    total number of pages
 * @param last          whether this is the last page (the UI hides "load more")
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return of(page, page.getContent());
    }

    /** Page metadata from {@code page}, items from {@code content} (already converted to DTOs). */
    public static <T> PageResponse<T> of(Page<?> page, List<T> content) {
        return new PageResponse<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isLast());
    }
}
