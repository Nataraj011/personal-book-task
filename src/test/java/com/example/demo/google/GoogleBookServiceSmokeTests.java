package com.example.demo.google;

import com.example.demo.db.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class GoogleBookServiceSmokeTests {

    @Autowired
    private GoogleBookService googleBookService;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setup() {
        bookRepository.deleteAll();
    }

    // ------------------- Search Books Smoke Test -------------------
    @Test
    void search_effectiveJava_returnsStructuredResults() {
        GoogleBook result = googleBookService.searchBooks("effective+java", 5, 0);
        assertThat(result).isNotNull();
        assertThat(result.kind()).isEqualTo("books#volumes");
        assertThat(result.totalItems()).isGreaterThan(0);
        assertThat(result.items()).isNotNull();
        assertThat(result.items()).isNotEmpty();

        GoogleBook.Item first = result.items().get(0);
        assertThat(first.id()).isNotBlank();
        assertThat(first.selfLink()).isNotBlank();
        assertThat(first.volumeInfo()).isNotNull();
        assertThat(first.volumeInfo().title()).isEqualTo("Effective Java");
        assertThat(first.volumeInfo().authors()).isNotNull();
        assertThat(first.volumeInfo().language()).isNotNull();
        assertThat(first.searchInfo()).isNotNull();
        assertThat(first.searchInfo().textSnippet()).isNotNull();
    }

    // ------------------- Add Book Smoke Tests -------------------
// ------------------- Add Book Smoke Tests -------------------
    // ------------------- Add Book Smoke Tests -------------------
    @Test
    void addBookFromGoogle_invalidId_throwsNotFoundOrServerError() {
        String invalidGoogleId = "this_id_does_not_exist_12345";

        try {
            googleBookService.addBookFromGoogle(invalidGoogleId);
            org.junit.jupiter.api.Assertions.fail("Expected exception not thrown");
        } catch (Exception ex) {
            if (ex instanceof org.springframework.web.server.ResponseStatusException) {
                org.assertj.core.api.Assertions.assertThat(((org.springframework.web.server.ResponseStatusException) ex).getStatusCode())
                        .isEqualTo(org.springframework.http.HttpStatus.NOT_FOUND);
            } else if (ex instanceof org.springframework.web.client.HttpServerErrorException) {
                System.out.println("Google API temporarily unavailable, caught: " + ex.getClass().getSimpleName());
            } else {
                throw new RuntimeException("Unexpected exception type", ex);
            }
        }
    }



}