package com.nhd.portfolio.controllers;

import com.nhd.portfolio.dto.StrategyPortfolioPayload;
import com.nhd.portfolio.services.StrategyPortfolioService;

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
@RequestMapping("/strategy-portfolios")
@RequiredArgsConstructor
public class StrategyPortfolioController {

    private final StrategyPortfolioService service;

    @GetMapping
    public List<StrategyPortfolioPayload> getAll(@RequestParam(required = false) Long strategyRunnerId) {
        return service.getAll(strategyRunnerId);
    }

    @GetMapping("/{id}")
    public StrategyPortfolioPayload getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<StrategyPortfolioPayload> create(@RequestBody StrategyPortfolioPayload request) {
        StrategyPortfolioPayload created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public StrategyPortfolioPayload update(@PathVariable Long id, @RequestBody StrategyPortfolioPayload request) {
        return service.update(id, request);
    }
}
