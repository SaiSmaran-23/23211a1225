package com.campus.maintenance.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated response wrapper for API endpoints that return collections.
 *
 * <p>Encapsulates a page of results along with pagination metadata such as
 * page number, page size, total elements, total pages, and a flag indicating
 * whether the current page is the last one.</p>
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * Page<TaskDto> page = taskRepository.findAll(pageable);
 * PagedResponse<TaskDto> response = PagedResponse.of(page);
 * }</pre>
 *
 * @param <T> the type of elements contained in this page
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PagedResponse<T> {

    /**
     * The list of items on the current page.
     */
    private List<T> content;

    /**
     * The zero-based page number of the current page.
     */
    private int pageNumber;

    /**
     * The maximum number of items per page.
     */
    private int pageSize;

    /**
     * The total number of elements across all pages.
     */
    private long totalElements;

    /**
     * The total number of pages available.
     */
    private int totalPages;

    /**
     * Whether this is the last page of results.
     */
    private boolean last;

    /**
     * Whether this is the first page of results.
     */
    private boolean first;

    /**
     * The number of elements on the current page (may be less than pageSize
     * on the last page).
     */
    private int numberOfElements;

    /**
     * Whether the current page has no content.
     */
    private boolean empty;

    /**
     * Creates a PagedResponse from the given parameters.
     *
     * @param content       the items on the current page
     * @param pageNumber    the zero-based page number
     * @param pageSize      the maximum number of items per page
     * @param totalElements the total number of elements across all pages
     * @param <T>           the type of elements
     * @return a fully populated PagedResponse
     */
    public static <T> PagedResponse<T> of(List<T> content, int pageNumber, int pageSize, long totalElements) {
        int totalPages = pageSize > 0 ? (int) Math.ceil((double) totalElements / pageSize) : 0;

        return PagedResponse.<T>builder()
                .content(content)
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .last(pageNumber >= totalPages - 1)
                .first(pageNumber == 0)
                .numberOfElements(content != null ? content.size() : 0)
                .empty(content == null || content.isEmpty())
                .build();
    }

    /**
     * Creates an empty PagedResponse with no content.
     *
     * @param pageNumber the zero-based page number
     * @param pageSize   the maximum number of items per page
     * @param <T>        the type of elements
     * @return an empty PagedResponse
     */
    public static <T> PagedResponse<T> empty(int pageNumber, int pageSize) {
        return PagedResponse.<T>builder()
                .content(List.of())
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .totalElements(0L)
                .totalPages(0)
                .last(true)
                .first(true)
                .numberOfElements(0)
                .empty(true)
                .build();
    }
}
