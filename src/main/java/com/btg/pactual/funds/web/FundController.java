package com.btg.pactual.funds.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.btg.pactual.funds.domain.Fund;
import com.btg.pactual.funds.repository.FundRepository;
import com.btg.pactual.funds.web.dto.FundResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/funds")
@Tag(name = "Fondos", description = "Catálogo público de fondos")
public class FundController {

    private final FundRepository fundRepository;

    public FundController(FundRepository fundRepository) {
        this.fundRepository = fundRepository;
    }

    @GetMapping
    @Operation(summary = "Listar fondos", description = "Montos mínimos y categorías según reglas de negocio del enunciado.")
    public List<FundResponse> list() {
        return fundRepository.findAll().stream()
                .sorted((a, b) -> Integer.compare(a.getFundNumber(), b.getFundNumber()))
                .map(FundController::toDto)
                .toList();
    }

    private static FundResponse toDto(Fund f) {
        return new FundResponse(f.getFundNumber(), f.getName(), f.getMinimumAmountCop(), f.getCategory());
    }
}
