package com.test.java.books.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.test.java.books.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {

	// 도서명 부분 일치 검색 + 페이징
	// title like '%키워드%' 로 변환되고, Page 반환이라 전체 건수/전체 페이지 수도 같이 넘어옴
	Page<Book> findByTitleContaining(String title, Pageable pageable);

}
