package com.btg.pactual.funds.config;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.btg.pactual.funds.domain.Fund;
import com.btg.pactual.funds.repository.FundRepository;

@Component
public class FundCatalogInitializer implements ApplicationRunner {

    private final FundRepository fundRepository;

    public FundCatalogInitializer(FundRepository fundRepository) {
        this.fundRepository = fundRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (fundRepository.count() > 0) {
            return;
        }
        List<Fund> seeds = List.of(
                fund(1, "FPV_BTG_PACTUAL_RECAUDADORA", 75_000L, "FPV"),
                fund(2, "FPV_BTG_PACTUAL_ECOPETROL", 125_000L, "FPV"),
                fund(3, "DEUDAPRIVADA", 50_000L, "FIC"),
                fund(4, "FDO-ACCIONES", 250_000L, "FIC"),
                fund(5, "FPV_BTG_PACTUAL_DINAMICA", 100_000L, "FPV"));
        fundRepository.saveAll(seeds);
    }

    private static Fund fund(int number, String name, long minCop, String category) {
        Fund f = new Fund();
        f.setFundNumber(number);
        f.setName(name);
        f.setMinimumAmountCop(minCop);
        f.setCategory(category);
        return f;
    }
}
