package com.test.java.books.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.test.java.books.entity.Book;
import com.test.java.books.repository.BookRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookService {

	private final BookRepository bookRepository;

	// 한 페이지당 보여줄 건수
	private static final int PAGE_SIZE = 10;

	public Page<Book> search(String keyword, int page, String sort) {

		// 페이지 번호가 1보다 작으면 1페이지로 보정
		if (page < 1) {
			page = 1;
		}

		// 키워드가 없으면 빈 문자열 > like '%%' 가 되어 전체 목록이 조회됨
		String word = (keyword == null) ? "" : keyword.trim();

		// PageRequest 는 0부터 시작하므로 -1
		return bookRepository.findByTitleContaining(word, PageRequest.of(page - 1, PAGE_SIZE, toSort(sort)));
	}

	// 정렬 조건을 화면에서 문자열로 받아 Sort 로 변환한다.
	// 컬럼명을 그대로 받지 않고 정해진 값만 매핑하는 이유는,
	// 존재하지 않는 컬럼명이 넘어오면 예외가 나기 때문에 허용 값을 여기서 고정하기 위함.
	private Sort toSort(String sort) {

		if (sort == null) {
			return Sort.by(Sort.Direction.ASC, "id");
		}

		return switch (sort) {
			case "priceDesc" -> Sort.by(Sort.Direction.DESC, "price");
			case "priceAsc" -> Sort.by(Sort.Direction.ASC, "price");
			case "title" -> Sort.by(Sort.Direction.ASC, "title");
			default -> Sort.by(Sort.Direction.ASC, "id");
		};
	}

}
