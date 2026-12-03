package com.rphub.api.dto.request;

import com.rphub.api.enums.TypeAccount;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateAccountRequest(
        @NotNull @Positive @Digits(integer=13, fraction=2) BigDecimal accountBalance,
        @NotNull TypeAccount type
) {}
