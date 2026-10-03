package com.bookly.api.catalog;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SavedBookRepository extends JpaRepository<SavedBook, UUID> {
    @Query("select saved from SavedBook saved join fetch saved.book where saved.user.id = :userId order by saved.savedAt desc")
    List<SavedBook> findShelf(@Param("userId") UUID userId);

    boolean existsByUser_IdAndBook_Id(UUID userId, UUID bookId);

    Optional<SavedBook> findByUser_IdAndBook_Id(UUID userId, UUID bookId);

    long deleteByUser_IdAndBook_Id(UUID userId, UUID bookId);
}
