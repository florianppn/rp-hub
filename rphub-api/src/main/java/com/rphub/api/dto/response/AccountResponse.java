package com.rphub.api.dto.response;

import com.rphub.api.enums.StatusAccount;
import com.rphub.api.enums.TypeAccount;

import java.math.BigDecimal;

public record AccountResponse(
    String accountNumber,
    BigDecimal balance,
    StatusAccount status,
    TypeAccount type
) {}
