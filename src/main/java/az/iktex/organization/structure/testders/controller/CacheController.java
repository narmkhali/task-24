package az.iktex.organization.structure.testders.controller;

import az.iktex.organization.structure.testders.response.CacheStatsResponse;
import az.iktex.organization.structure.testders.service.CacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Cache", description = "Second-level cache statistikası")
@RestController
@RequestMapping("/api/cache")
@RequiredArgsConstructor
public class CacheController {

    private final CacheService cacheService;

    @Operation(summary = "Cache statistikası",
            description = "Hit, miss və put sayları")
    @GetMapping("/stats")
    public CacheStatsResponse getStats() {
        return cacheService.getStats();
    }

    @Operation(summary = "Bütün cache-i təmizlə",
            description = "Entity, collection və query cache")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearAll() {
        cacheService.clearAll();
    }

    @Operation(summary = "Bir region-u təmizlə",
            description = "404 (ERR-1011): belə cache region-u yoxdur")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{region}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearRegion(@PathVariable String region) {
        cacheService.clearRegion(region);
    }

    @Operation(summary = "Statistikanı sıfırla",
            description = "Cache-in özü qalır")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/stats")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearStats() {
        cacheService.clearStats();
    }
}
