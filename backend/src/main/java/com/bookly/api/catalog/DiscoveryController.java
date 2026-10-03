package com.bookly.api.catalog;

import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/discovery/books")
public class DiscoveryController {
    private final OpenLibraryDiscoveryService discoveryService;

    public DiscoveryController(OpenLibraryDiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @GetMapping
    public ResponseEntity<List<DiscoveredBook>> search(
            @RequestParam(defaultValue = "subject:fiction") String q
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofMinutes(10)).cachePublic())
                .body(discoveryService.search(q));
    }

    @GetMapping("/{workKey}")
    public ResponseEntity<BookDetails> details(@PathVariable String workKey) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofMinutes(10)).cachePublic())
                .body(discoveryService.getDetails(workKey));
    }
}
