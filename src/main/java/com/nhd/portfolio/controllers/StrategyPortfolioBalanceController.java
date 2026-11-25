package com.nhd.portfolio.controllers;

import com.nhd.portfolio.dto.StrategyPortfolioBalancePayload;
import com.nhd.portfolio.services.StrategyPortfolioBalanceService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import lombok.RequiredArgsConstructor;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/strategy-portfolio-balances")
@RequiredArgsConstructor
public class StrategyPortfolioBalanceController {    
    
    private final StrategyPortfolioBalanceService strategyPortfolioBalanceService;

    @GetMapping
    public List<StrategyPortfolioBalancePayload> getAll(@RequestParam(required = false) Long strategyRunnerId) {
        return strategyPortfolioBalanceService.getAll(strategyRunnerId);
    }

    @GetMapping("/{id}")
    public StrategyPortfolioBalancePayload getById(@PathVariable Long id) {
        return strategyPortfolioBalanceService.getById(id);
    }

    @PostMapping
    public ResponseEntity<StrategyPortfolioBalancePayload> create(@RequestBody StrategyPortfolioBalancePayload request) {
        StrategyPortfolioBalancePayload created = strategyPortfolioBalanceService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }


    @PostMapping("/bulk")
    public List<StrategyPortfolioBalancePayload> saveAll(@RequestBody List<StrategyPortfolioBalancePayload> requests) {
        return strategyPortfolioBalanceService.saveAll(requests);
    }

    @PutMapping("/{id}")
    public StrategyPortfolioBalancePayload update(@PathVariable Long id, @RequestBody StrategyPortfolioBalancePayload request) {
        return strategyPortfolioBalanceService.update(id, request);
    }
}
