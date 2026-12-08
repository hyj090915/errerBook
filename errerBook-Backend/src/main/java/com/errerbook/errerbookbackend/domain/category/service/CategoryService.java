package com.errerbook.errerbookbackend.domain.category.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.errerbook.errerbookbackend.domain.category.dto.response.CategoryResponse;
import com.errerbook.errerbookbackend.domain.category.repository.CategoryRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

	private final CategoryRepository categoryRepository;

	public List<CategoryResponse> findAll() {
		return categoryRepository.findAllByOrderBySortOrderAsc().stream()
			.map(category -> new CategoryResponse(
				category.getCode(), category.getName(), category.getColorHex(), category.getTintHex()))
			.toList();
	}
}
