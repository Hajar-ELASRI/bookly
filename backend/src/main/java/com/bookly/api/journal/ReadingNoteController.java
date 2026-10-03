package com.bookly.api.journal;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me/notes")
public class ReadingNoteController {
    private final ReadingNoteService noteService;

    public ReadingNoteController(ReadingNoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<ReadingNoteResponse> getJournal(@AuthenticationPrincipal UserDetails user) {
        return noteService.getJournal(user.getUsername());
    }

    @PostMapping
    public ResponseEntity<ReadingNoteResponse> createNote(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody CreateReadingNoteRequest request
    ) {
        ReadingNoteResponse note = noteService.createNote(user.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(note);
    }
}
