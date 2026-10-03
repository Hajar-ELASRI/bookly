package com.bookly.api.journal;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReadingNoteRepository extends JpaRepository<ReadingNote, UUID> {
    @Query("select note from ReadingNote note join fetch note.book where note.user.id = :userId order by note.createdAt desc")
    List<ReadingNote> findJournal(@Param("userId") UUID userId);
}
