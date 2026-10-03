package com.bookly.api.catalog;

import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/books")
public class ShelfController {
    private final ShelfService shelfService;

    public ShelfController(ShelfService shelfService) {
        this.shelfService = shelfService;
    }

    @GetMapping
    public List<BookResponse> getShelf(@AuthenticationPrincipal UserDetails user) {
        return shelfService.getShelf(user.getUsername());
    }

    @PostMapping("/{bookId}")
    public BookResponse saveBook(@AuthenticationPrincipal UserDetails user, @PathVariable UUID bookId) {
        return shelfService.saveBook(user.getUsername(), bookId);
    }

    @PostMapping("/import")
    public BookResponse importBook(@AuthenticationPrincipal UserDetails user,
                                   @Valid @RequestBody ImportOpenLibraryBookRequest request) {
        return shelfService.importBook(user.getUsername(), request.workKey());
    }

    @PatchMapping("/{bookId}/status")
    public BookResponse updateReadingStatus(@AuthenticationPrincipal UserDetails user,
                                            @PathVariable UUID bookId,
                                            @Valid @RequestBody UpdateReadingStatusRequest request) {
        return shelfService.updateReadingStatus(user.getUsername(), bookId, request.readingStatus());
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> removeBook(@AuthenticationPrincipal UserDetails user, @PathVariable UUID bookId) {
        shelfService.removeBook(user.getUsername(), bookId);
        return ResponseEntity.noContent().build();
    }
}
