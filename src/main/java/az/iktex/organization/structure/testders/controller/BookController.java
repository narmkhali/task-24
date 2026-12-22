package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.request.BookRequest;
import az.iktex.organization.structure.testders.response.BookResponse;
import az.iktex.organization.structure.testders.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Book", description = "Kitab əməliyyatları")
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @Operation(summary = "Kitab yarat",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 409 (ERR-2501): bu adda kitab var")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse create(@Valid @RequestBody BookRequest request) {
        return bookService.create(request);
    }

    @Operation(summary = "Kitabı müəllifləri ilə gətir",
            description = "404 (ERR-2500): kitab tapılmadı")
    @GetMapping("/{id}")
    public BookResponse getById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @Operation(summary = "Bütün kitablar",
            description = "title verilsə, ada görə axtarır")
    @GetMapping
    public List<BookResponse> getAll(@RequestParam(required = false) String title) {
        return bookService.getAll(title);
    }

    @Operation(summary = "Qiyməti verilən məbləğdən çox olmayan kitablar",
            description = "400 (ERR-1004): mütləq parametr göndərilməyib")
    @GetMapping("/cheaper-than")
    public List<BookResponse> getAllCheaperThan(@RequestParam BigDecimal price) {
        return bookService.getAllCheaperThan(price);
    }

    @Operation(summary = "Kitabı yenilə",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2500): kitab tapılmadı; 409 (ERR-2501): bu adda kitab var")
    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request);
    }

    @Operation(summary = "Kitabı sil",
            description = "Müəlliflər qalır. 404 (ERR-2500): kitab tapılmadı")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }

    @Operation(summary = "Kitaba müəllif bağla",
            description = "404 (ERR-2500): kitab tapılmadı; 404 (ERR-2400): müəllif tapılmadı; 409 (ERR-2502): bu müəllif artıq kitaba bağlıdır")
    @PostMapping("/{bookId}/authors/{authorId}")
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse addAuthor(@PathVariable Long bookId, @PathVariable Long authorId) {
        return bookService.addAuthor(bookId, authorId);
    }

    @Operation(summary = "Müəllifi kitabdan ayır",
            description = "404 (ERR-2503): bu müəllif kitaba bağlı deyil")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{bookId}/authors/{authorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAuthor(@PathVariable Long bookId, @PathVariable Long authorId) {
        bookService.removeAuthor(bookId, authorId);
    }
}
