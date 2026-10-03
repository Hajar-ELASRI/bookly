package com.bookly.api.catalog;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OpenLibraryDiscoveryService {
    private static final String FIELDS = "key,title,author_name,cover_i,first_publish_year";
    private static final Duration CACHE_AGE = Duration.ofMinutes(10);

    private final RestClient client;
    private final Map<String, Cached<List<DiscoveredBook>>> searchCache = new ConcurrentHashMap<>();
    private final Map<String, Cached<DiscoveredBook>> workCache = new ConcurrentHashMap<>();
    private final Map<String, Cached<BookDetails>> detailsCache = new ConcurrentHashMap<>();

    public OpenLibraryDiscoveryService() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        this.client = RestClient.builder()
                .baseUrl("https://openlibrary.org")
                .requestFactory(requestFactory)
                .defaultHeader("User-Agent", "Bookly/0.1")
                .build();
    }

    public List<DiscoveredBook> search(String rawQuery) {
        String query = rawQuery.trim();
        if (query.length() < 2 || query.length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search must contain 2 to 80 characters");
        }
        String cacheKey = query.toLowerCase(Locale.ROOT);
        Cached<List<DiscoveredBook>> cached = searchCache.get(cacheKey);
        if (cached != null && cached.isFresh()) return cached.value();

        List<DiscoveredBook> books = fetch(query);
        if (searchCache.size() >= 100) searchCache.clear();
        searchCache.put(cacheKey, new Cached<>(books, Instant.now().plus(CACHE_AGE)));
        for (DiscoveredBook book : books) {
            workCache.put(book.workKey(), new Cached<>(book, Instant.now().plus(CACHE_AGE)));
        }
        return books;
    }

    public DiscoveredBook findWork(String workKey) {
        if (!workKey.matches("OL[0-9]+W")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Open Library work id");
        }
        Cached<DiscoveredBook> cached = workCache.get(workKey);
        if (cached != null && cached.isFresh()) return cached.value();

        return search("key:/works/" + workKey).stream()
                .filter(book -> book.workKey().equals(workKey))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Open Library book not found"));
    }

    public BookDetails getDetails(String workKey) {
        DiscoveredBook summary = findWork(workKey);
        Cached<BookDetails> cached = detailsCache.get(workKey);
        if (cached != null && cached.isFresh()) return cached.value();

        try {
            Map<?, ?> response = client.get()
                    .uri("/works/{workKey}.json", workKey)
                    .retrieve()
                    .body(Map.class);
            if (response == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response from Open Library");
            }
            BookDetails details = mapDetails(summary, response);
            if (detailsCache.size() >= 200) detailsCache.clear();
            detailsCache.put(workKey, new Cached<>(details, Instant.now().plus(CACHE_AGE)));
            return details;
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Book details are temporarily unavailable", exception);
        }
    }

    private List<DiscoveredBook> fetch(String query) {
        try {
            Map<?, ?> response = client.get()
                    .uri(builder -> builder.path("/search.json")
                            .queryParam("q", query)
                            .queryParam("fields", FIELDS)
                            .queryParam("limit", 24)
                            .build())
                    .retrieve()
                    .body(Map.class);
            if (response == null || !(response.get("docs") instanceof List<?> documents)) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid response from Open Library");
            }
            List<DiscoveredBook> books = new ArrayList<>();
            for (Object document : documents) {
                if (!(document instanceof Map<?, ?> fields)) continue;
                DiscoveredBook book = mapDocument(fields);
                if (book != null) books.add(book);
                if (books.size() == 10) break;
            }
            return List.copyOf(books);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Book discovery is temporarily unavailable", exception);
        }
    }

    DiscoveredBook mapDocument(Map<?, ?> fields) {
        if (!(fields.get("key") instanceof String path) || !path.matches("/works/OL[0-9]+W")) return null;
        if (!(fields.get("title") instanceof String title) || title.isBlank() || title.length() > 255) return null;
        if (!(fields.get("author_name") instanceof List<?> authors) || authors.isEmpty()
                || !(authors.getFirst() instanceof String author) || author.isBlank() || author.length() > 255) return null;
        if (!(fields.get("cover_i") instanceof Number cover) || cover.longValue() <= 0) return null;
        Integer year = fields.get("first_publish_year") instanceof Number value ? value.intValue() : null;
        return new DiscoveredBook(path.substring("/works/".length()), title, author, cover.longValue(), year);
    }

    BookDetails mapDetails(DiscoveredBook summary, Map<?, ?> fields) {
        String description = null;
        Object rawDescription = fields.get("description");
        if (rawDescription instanceof String value) {
            description = value;
        } else if (rawDescription instanceof Map<?, ?> value && value.get("value") instanceof String text) {
            description = text;
        }
        if (description != null) {
            description = description.replaceAll("(?m)^[*_#]+|[*_]+", "").trim();
            if (description.length() > 4000) description = description.substring(0, 4000).trim() + "…";
        }

        List<String> subjects = fields.get("subjects") instanceof List<?> values
                ? values.stream()
                        .filter(String.class::isInstance)
                        .map(String.class::cast)
                        .map(String::trim)
                        .filter(value -> !value.isBlank() && !value.contains(":") && !value.contains("="))
                        .distinct()
                        .limit(8)
                        .toList()
                : List.of();
        return new BookDetails(summary.workKey(), summary.title(), summary.author(), summary.coverId(),
                summary.firstPublishYear(), description, subjects);
    }

    private record Cached<T>(T value, Instant expiresAt) {
        boolean isFresh() { return Instant.now().isBefore(expiresAt); }
    }
}
