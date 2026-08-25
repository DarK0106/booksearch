package com.test.java.books.controller;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.test.java.books.entity.Book;
import com.test.java.books.service.BookService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class BookController {

	private final BookService bookService;

	@GetMapping("/")
	public String search(@RequestParam(name = "keyword", defaultValue = "") String keyword,
						 @RequestParam(name = "page", defaultValue = "1") String page,
						 @RequestParam(name = "sort", defaultValue = "") String sort,
						 Model model) {

		// page 는 String 으로 받아서 직접 파싱한다.
		// int 로 받으면 ?page=abc 같은 값이 들어왔을 때 400 이 떨어지는데,
		// 검색 화면에서는 에러를 띄우기보다 1페이지로 보정하는 쪽이 자연스럽다고 판단.
		int pageNo;
		try {
			pageNo = Integer.parseInt(page);
		} catch (NumberFormatException e) {
			pageNo = 1;
		}

		Page<Book> result = bookService.search(keyword, pageNo, sort);

		model.addAttribute("keyword", keyword);
		model.addAttribute("sort", sort);
		model.addAttribute("books", result.getContent());
		model.addAttribute("page", result.getNumber() + 1);
		model.addAttribute("totalPages", result.getTotalPages());
		model.addAttribute("totalElements", result.getTotalElements());

		return "list";
	}

}
