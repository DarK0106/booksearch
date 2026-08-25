package com.test.java.books.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;

@Entity
@Table(name = "books")
@Getter
public class Book {

	@Id
	private Long id;

	private String title;
	private String author;
	private String publisher;
	private String category;

	@Column(name = "published_date")
	private String publishedDate;

	private String isbn;
	private int price;
	private int stock;

}
