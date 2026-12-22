package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.request.AuthorRequest;
import az.iktex.organization.structure.testders.response.AuthorResponse;
import az.iktex.organization.structure.testders.response.BookResponse;
import az.iktex.organization.structure.testders.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Author", description = "Müəllif əməliyyatları")
@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @Operation(summary = "Müəllif yarat",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 409 (ERR-2401): bu müəllif artıq var")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest request) {
        return authorService.create(request);
    }

    @Operation(summary = "Müəllifi gətir",
            description = "404 (ERR-2400): müəllif tapılmadı")
    @GetMapping("/{id}")
    public AuthorResponse getById(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @Operation(summary = "Bütün müəlliflər",
            description = "country verilsə, ona görə filter olunur")
    @GetMapping
    public List<AuthorResponse> getAll(@RequestParam(required = false) String country) {
        return authorService.getAll(country);
    }

    @Operation(summary = "Kitabı olmayan müəlliflər",
            description = "Boş siyahı da qayıda bilər")
    @GetMapping("/without-books")
    public List<AuthorResponse> getAllWithoutBooks() {
        return authorService.getAllWithoutBooks();
    }

    @Operation(summary = "Müəllifin kitabları",
            description = "404 (ERR-2400): müəllif tapılmadı")
    @GetMapping("/{id}/books")
    public List<BookResponse> getBooks(@PathVariable Long id) {
        return authorService.getBooks(id);
    }

    @Operation(summary = "Müəllifi yenilə",
            description = "400 (ERR-1000): məlumatlar yanlışdır; 404 (ERR-2400): müəllif tapılmadı; 409 (ERR-2401): bu müəllif artıq var")
    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
        return authorService.update(id, request);
    }

    @Operation(summary = "Müəllifi sil",
            description = "Kitablar qalır. 404 (ERR-2400): müəllif tapılmadı")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        authorService.delete(id);
    }
}
