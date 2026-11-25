package com.nhd.portfolio.controllers;

import com.nhd.portfolio.dto.StrategyPortfolioPayload;
import com.nhd.portfolio.services.StrategyPortfolioService;

import org.springframework.format.annotation.DateTimeFormat;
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
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/strategy-portfolios")
@RequiredArgsConstructor
@Slf4j
public class StrategyPortfolioController {

    private final StrategyPortfolioService strategyPortfolioService;

    @GetMapping
    public List<StrategyPortfolioPayload> getAll(@RequestParam(required = false) Long strategyRunnerId) {
        List<StrategyPortfolioPayload> strategyPOrfolioPayloads = strategyPortfolioService.getAll(strategyRunnerId);
        return strategyPOrfolioPayloads;
    }

    @GetMapping(params = "executionDate")
    public List<StrategyPortfolioPayload> getByStrategyRunnerIdAndExecutionDate(
            @RequestParam Long strategyRunnerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate executionDate) {
        return strategyPortfolioService.getByStrategyRunnerIdAndExecutionDate(strategyRunnerId, executionDate);
    }
    @GetMapping("/{id}")
    public StrategyPortfolioPayload getById(@PathVariable Long id) {
        StrategyPortfolioPayload strategyPortfolioPayload = strategyPortfolioService.getById(id);
        log.info("strategyPortfolioPayload = {} ", strategyPortfolioPayload);
        return strategyPortfolioPayload;
    }

    @PostMapping
    public ResponseEntity<StrategyPortfolioPayload> create(@RequestBody StrategyPortfolioPayload request) {
        StrategyPortfolioPayload created = strategyPortfolioService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/bulk")
    public List<StrategyPortfolioPayload> saveAll(@RequestBody List<StrategyPortfolioPayload> requests) {
        return strategyPortfolioService.saveAll(requests);
    }

    @PutMapping("/{id}")
    public StrategyPortfolioPayload update(@PathVariable Long id, @RequestBody StrategyPortfolioPayload request) {
        return strategyPortfolioService.update(id, request);
    }
}
