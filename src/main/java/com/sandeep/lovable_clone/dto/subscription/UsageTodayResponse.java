package com.sandeep.lovable_clone.dto.subscription;

public record UsageTodayResponse(
        Integer tokenUsed,
        Integer tokensLimit,
        Integer previewRunning,
        Integer previewsLimit
) {
}
