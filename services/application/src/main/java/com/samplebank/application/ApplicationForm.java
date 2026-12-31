package com.samplebank.application;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ApplicationForm(
    @NotBlank @Size(min=2,max=90) String fullName,
    @NotBlank @Email @Size(max=140) @Pattern(regexp="[^@ ]+@example[.]com") String email,
    @NotNull @Pattern(regexp="SALARIED|SELF_EMPLOYED|STUDENT|OTHER") String employmentType,
    @NotNull @PositiveOrZero @Digits(integer=12,fraction=2) BigDecimal annualSalaryUsd,
    @NotNull @Min(0) @Max(100) Integer existingCardCount,
    @NotNull @Pattern(regexp="PASSPORT|NATIONAL_ID") String documentType,
    @NotNull @Pattern(regexp="DEMO-[A-Z0-9-]{2,32}") String documentNumber
) {
    String customerKey() { return documentType + ":" + documentNumber; }
}
