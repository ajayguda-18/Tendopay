package com.samplebank.creditrating;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.*;

@RestController
class RatingController {
    private final RatingService ratings;
    RatingController(RatingService ratings) { this.ratings = ratings; }

    record Check(@NotNull @Pattern(regexp = "(PASSPORT|NATIONAL_ID):DEMO-[A-Z0-9-]{2,32}") String customerKey,
                 @NotNull @PositiveOrZero @Digits(integer=12, fraction=2) BigDecimal annualSalaryUsd,
                 @NotNull @Min(0) @Max(100) Integer existingCardCount) {}

    @PostMapping("/internal/ratings")
    RatingService.Decision check(@Valid @RequestBody Check check) {
        return ratings.assess(check.customerKey(), check.annualSalaryUsd(), check.existingCardCount());
    }
}
