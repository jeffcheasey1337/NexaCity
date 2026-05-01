// ════════════════════════════════════════════════════════
// SearchController.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.controller;

import com.nexacity.server.dto.response.*;
import com.nexacity.server.search.SearchService;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Поиск", description = "Глобальный поиск по всем модулям")
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @Operation(
        summary     = "Глобальный поиск",
        description = "Поиск по товарам, ресторанам, событиям и курсам одним запросом. " +
                      "Использует pg_trgm similarity — устойчив к опечаткам."
    )
    @Parameter(name = "q",    description = "Поисковый запрос (мин. 2 символа)", required = true)
    @Parameter(name = "page", description = "Страница (с 1)")
    @Parameter(name = "size", description = "Результатов на страницу (макс. 20)")
    @GetMapping
    public ResponseEntity<ApiResponse<SearchResult>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "1")  int page,
            @RequestParam(defaultValue = "10") int size) {

        if (q == null || q.trim().length() < 2) {
            return ResponseEntity.ok(ApiResponse.ok(SearchResult.empty()));
        }
        return ResponseEntity.ok(ApiResponse.ok(searchService.search(q.trim(), page, size)));
    }

    @Operation(summary = "Автодополнение (suggest)", description = "Быстрые подсказки при вводе")
    @GetMapping("/suggest")
    public ResponseEntity<ApiResponse<java.util.List<String>>> suggest(
            @RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok(searchService.suggest(q, 5)));
    }
}

// ════════════════════════════════════════════════════════
// SearchService.java
// ════════════════════════════════════════════════════════
package com.nexacity.server.search;

import com.nexacity.server.dto.response.*;
import com.nexacity.server.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final ProductRepository    productRepo;
    private final RestaurantRepository restaurantRepo;
    private final EventRepository      eventRepo;
    private final CourseRepository     courseRepo;

    private static final double SIMILARITY_THRESHOLD = 0.15;

    @Cacheable(value = "search", key = "#q + '_' + #page + '_' + #size")
    public SearchResult search(String q, int page, int size) {
        String normalized = q.toLowerCase().trim();
        PageRequest pageable = PageRequest.of(page - 1, size);

        log.debug("Search: q='{}' page={} size={}", q, page, size);

        // Параллельный поиск во всех таблицах через pg_trgm
        List<ProductDto>    products    = productRepo.searchBySimilarity(normalized, SIMILARITY_THRESHOLD, pageable);
        List<RestaurantDto> restaurants = restaurantRepo.searchBySimilarity(normalized, SIMILARITY_THRESHOLD, pageable);
        List<EventDto>      events      = eventRepo.searchBySimilarity(normalized, SIMILARITY_THRESHOLD, pageable);
        List<CourseDto>     courses     = courseRepo.searchBySimilarity(normalized, SIMILARITY_THRESHOLD, pageable);

        // Добавить highlight — выделить совпадающий фрагмент
        highlight(products,    q);
        highlight(restaurants, q);
        highlight(events,      q);
        highlight(courses,     q);

        return SearchResult.builder()
            .query(q)
            .products(products)
            .restaurants(restaurants)
            .events(events)
            .courses(courses)
            .totalCount(products.size() + restaurants.size() + events.size() + courses.size())
            .build();
    }

    public List<String> suggest(String q, int limit) {
        String normalized = q.toLowerCase().trim();
        if (normalized.length() < 2) return Collections.emptyList();

        Set<String> suggestions = new LinkedHashSet<>();
        // Соединяем подсказки из разных источников
        productRepo.suggestTitles(normalized, limit).forEach(suggestions::add);
        restaurantRepo.suggestNames(normalized, limit).forEach(suggestions::add);
        eventRepo.suggestTitles(normalized, limit).forEach(suggestions::add);
        courseRepo.suggestTitles(normalized, limit).forEach(suggestions::add);

        return suggestions.stream().limit(limit).collect(Collectors.toList());
    }

    // Выделить совпадение тегом <mark>
    private <T extends HasTitle> void highlight(List<T> items, String query) {
        String lower = query.toLowerCase();
        for (T item : items) {
            String title = item.getTitle();
            if (title == null) continue;
            int idx = title.toLowerCase().indexOf(lower);
            if (idx >= 0) {
                String highlighted = title.substring(0, idx)
                    + "<mark>" + title.substring(idx, idx + query.length()) + "</mark>"
                    + title.substring(idx + query.length());
                item.setHighlightedTitle(highlighted);
            }
        }
    }
}

// ════════════════════════════════════════════════════════
// SearchResult.java — DTO ответа
// ════════════════════════════════════════════════════════
package com.nexacity.server.search;

import com.nexacity.server.dto.response.*;
import lombok.*;
import java.util.List;

@Data @Builder
public class SearchResult {
    public String          query;
    public List<ProductDto>    products;
    public List<RestaurantDto> restaurants;
    public List<EventDto>      events;
    public List<CourseDto>     courses;
    public int             totalCount;

    public static SearchResult empty() {
        return SearchResult.builder()
            .products(List.of()).restaurants(List.of())
            .events(List.of()).courses(List.of())
            .totalCount(0).build();
    }
}

// HasTitle — маркер интерфейс для highlight
package com.nexacity.server.search;

public interface HasTitle {
    String getTitle();
    void setHighlightedTitle(String t);
}

// ════════════════════════════════════════════════════════
// ProductRepository — pg_trgm методы (добавить в существующий)
// ════════════════════════════════════════════════════════
// В ProductRepository.java добавить:
/*
@Query(value = """
    SELECT * FROM products
    WHERE is_active = true
      AND similarity(lower(title), :q) > :threshold
    ORDER BY similarity(lower(title), :q) DESC
    LIMIT :#{#pageable.pageSize} OFFSET :#{#pageable.offset}
    """, nativeQuery = true)
List<ProductEntity> searchBySimilarity(
    @Param("q") String q,
    @Param("threshold") double threshold,
    Pageable pageable);

@Query(value = """
    SELECT DISTINCT title FROM products
    WHERE is_active = true
      AND lower(title) LIKE lower(concat(:q, '%'))
    ORDER BY title
    LIMIT :limit
    """, nativeQuery = true)
List<String> suggestTitles(@Param("q") String q, @Param("limit") int limit);
*/
