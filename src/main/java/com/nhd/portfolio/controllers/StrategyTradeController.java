package com.nhd.portfolio.controllers;

import com.nhd.portfolio.dto.StrategyTradePayload;
import com.nhd.portfolio.services.StrategyTradeService;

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
@RequestMapping("/strategy-trades")
@RequiredArgsConstructor
public class StrategyTradeController {

    private final StrategyTradeService service;

    @GetMapping
    public List<StrategyTradePayload> getAll(@RequestParam(required = false) Long strategyRunnerId) {
        return service.getAll(strategyRunnerId);
    }

    @GetMapping("/{id}")
    public StrategyTradePayload getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<StrategyTradePayload> create(@RequestBody StrategyTradePayload request) {
        StrategyTradePayload created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public StrategyTradePayload update(@PathVariable Long id, @RequestBody StrategyTradePayload request) {
        return service.update(id, request);
    }
}
