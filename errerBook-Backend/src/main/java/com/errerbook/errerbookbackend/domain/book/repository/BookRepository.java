package com.errerbook.errerbookbackend.domain.book.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.book.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
}
