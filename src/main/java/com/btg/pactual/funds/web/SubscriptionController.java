package com.btg.pactual.funds.web;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.btg.pactual.funds.domain.Subscription;
import com.btg.pactual.funds.security.AppUserDetails;
import com.btg.pactual.funds.service.SubscriptionService;
import com.btg.pactual.funds.web.dto.SubscribeRequest;
import com.btg.pactual.funds.config.OpenApiConfig;
import com.btg.pactual.funds.web.dto.SubscriptionResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Suscripciones", description = "Apertura y cancelación de vínculos a fondos")
@SecurityRequirement(name = OpenApiConfig.SECURITY_SCHEME_NAME)
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping
    @Operation(summary = "Listar suscripciones activas")
    public List<SubscriptionResponse> listActive(@AuthenticationPrincipal AppUserDetails principal) {
        return subscriptionService.listActiveSubscriptions(principal.getUserId()).stream()
                .map(SubscriptionController::toDto)
                .toList();
    }

    @PostMapping
    @Operation(summary = "Abrir suscripción", description = "Descuenta el monto mínimo del fondo y envía notificación según preferencia del usuario.")
    public SubscriptionResponse subscribe(
            @AuthenticationPrincipal AppUserDetails principal, @Valid @RequestBody SubscribeRequest body) {
        Subscription s = subscriptionService.subscribe(principal.getUserId(), body.fundNumber());
        return toDto(s);
    }

    @DeleteMapping("/{fundNumber}")
    @Operation(summary = "Cancelar suscripción", description = "Reintegra el monto vinculado al saldo disponible.")
    public void cancel(@AuthenticationPrincipal AppUserDetails principal, @PathVariable int fundNumber) {
        subscriptionService.cancel(principal.getUserId(), fundNumber);
    }

    private static SubscriptionResponse toDto(Subscription s) {
        return new SubscriptionResponse(
                s.getId(), s.getFundNumber(), s.getFundName(), s.getAmountCop(), s.getStatus(), s.getCreatedAt());
    }
}
