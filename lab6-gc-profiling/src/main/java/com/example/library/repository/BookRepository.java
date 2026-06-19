package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторій CRUD-операцій над книгами.
 */
public interface BookRepository extends JpaRepository<Book, Long> {
}
