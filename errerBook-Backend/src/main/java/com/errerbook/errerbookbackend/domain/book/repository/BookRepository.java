package com.errerbook.errerbookbackend.domain.book.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.errerbook.errerbookbackend.domain.book.dto.response.BookDetailResponse;
import com.errerbook.errerbookbackend.domain.book.dto.response.BookListItemResponse;
import com.errerbook.errerbookbackend.domain.book.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {

	// 책장 목록. 오류 수는 삭제 안 된 오류만 세고, 정렬 기준이 같으면 id 순서로 고정
	@Query(value = """
		select new com.errerbook.errerbookbackend.domain.book.dto.response.BookListItemResponse(
		    b.id, b.code, b.name, b.logoUrl, count(e))
		from Book b
		left join ErrorEntry e on e.book = b and e.deletedAt is null
		where (:q is null or b.name like concat('%', :q, '%'))
		group by b.id, b.code, b.name, b.logoUrl, b.createdAt
		order by
		    case when :sort = 'ERRORS' then count(e) end desc,
		    case when :sort = 'NAME' then b.name end asc,
		    case when :sort = 'RECENT' then b.createdAt end desc,
		    b.id asc
		""",
		countQuery = "select count(b) from Book b where (:q is null or b.name like concat('%', :q, '%'))")
	Page<BookListItemResponse> findPage(String q, String sort, Pageable pageable);

	@Query("""
		select new com.errerbook.errerbookbackend.domain.book.dto.response.BookDetailResponse(
		    b.id, b.code, b.name, b.logoUrl,
		    (select count(e) from ErrorEntry e where e.book = b and e.deletedAt is null))
		from Book b
		where b.id = :bookId
		""")
	Optional<BookDetailResponse> findDetail(Long bookId);
}
