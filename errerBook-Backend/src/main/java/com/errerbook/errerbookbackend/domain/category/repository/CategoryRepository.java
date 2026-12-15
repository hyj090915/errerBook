package com.errerbook.errerbookbackend.domain.category.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.errerbook.errerbookbackend.domain.category.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

	List<Category> findAllByOrderBySortOrderAsc();

	Optional<Category> findByCode(String code);
}
