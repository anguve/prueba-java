package com.btg.pactual.funds.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SubscribeRequest(@NotNull @Min(1) @Max(5) Integer fundNumber) {}
