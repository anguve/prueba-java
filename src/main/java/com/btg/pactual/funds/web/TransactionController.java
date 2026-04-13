package com.btg.pactual.funds.web;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.btg.pactual.funds.domain.TransactionRecord;
import com.btg.pactual.funds.security.AppUserDetails;
import com.btg.pactual.funds.service.SubscriptionService;
import com.btg.pactual.funds.config.OpenApiConfig;
import com.btg.pactual.funds.web.dto.TransactionResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transacciones", description = "Historial de aperturas y cancelaciones")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
public class TransactionController {

    private final SubscriptionService subscriptionService;

    public TransactionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    @Operation(summary = "Historial de transacciones", description = "Cada registro tiene identificador único.")
    public List<TransactionResponse> history(@AuthenticationPrincipal AppUserDetails principal) {
        return subscriptionService.listTransactions(principal.getUserId()).stream()
                .map(TransactionController::toDto)
                .toList();
    }

    private static TransactionResponse toDto(TransactionRecord t) {
        return new TransactionResponse(
                t.getId(),
                t.getType(),
                t.getFundNumber(),
                t.getFundName(),
                t.getAmountCop(),
                t.getBalanceAfterCop(),
                t.getCreatedAt());
    }
}
