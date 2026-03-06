package com.example.demo.google;

import com.example.demo.db.Book;
import com.example.demo.db.BookRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GoogleBookService {
    private final RestClient restClient;
    private  final BookRepository bookRepository;

    public GoogleBookService(@Value("${google.books.base-url:https://www.googleapis.com/books/v1}") String baseUrl,BookRepository bookRepository) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.bookRepository=bookRepository;

    }

    public GoogleBook searchBooks(String query, Integer maxResults, Integer startIndex) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/volumes")
                        .queryParam("q", query)
                        .queryParam("maxResults", maxResults != null ? maxResults : 10)
                        .queryParam("startIndex", startIndex != null ? startIndex : 0)
                        .build())
                .retrieve()
                .body(GoogleBook.class);
    }
    public Book addBookFromGoogle(String googleId) {
            GoogleBook.Item googleItem;
            try {
                googleItem = restClient.get()
                        .uri("/volumes/{id}", googleId)
                        .retrieve()
                        .body(GoogleBook.Item.class);
            } catch (HttpClientErrorException e) {
                if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    throw new ResponseStatusException(
                            HttpStatus.TOO_MANY_REQUESTS,
                            "Google API quota exceeded. Please try again later."
                    );
                } else if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                    throw new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Book with id " + googleId + " not found on Google Books."
                    );
                } else {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_GATEWAY,
                            "Failed to fetch book from Google Books API: " + e.getMessage()
                    );
                }
            }

            if (googleItem == null || googleItem.volumeInfo() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid book data from Google API");
            }

            GoogleBook.VolumeInfo info = googleItem.volumeInfo();

            Book book = new Book();
            book.setId(googleItem.id());
            book.setTitle(info.title());
            if (info.authors() != null && !info.authors().isEmpty()) {
                book.setAuthor(info.authors().get(0));
            }
            book.setPageCount(info.pageCount());
            return bookRepository.save(book);
        }

}

