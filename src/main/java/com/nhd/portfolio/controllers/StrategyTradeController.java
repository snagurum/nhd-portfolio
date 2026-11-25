package com.nhd.portfolio.controllers;

import com.nhd.portfolio.dto.StrategyTradePayload;
import com.nhd.portfolio.services.StrategyTradeService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@RequestMapping("/api/v1/strategy-trades")
@RequiredArgsConstructor
public class StrategyTradeController {
    private static final Logger log = LoggerFactory.getLogger(StrategyTradeController.class);

    private final StrategyTradeService strategyTradeService;

    @GetMapping
    public List<StrategyTradePayload> getAll(@RequestParam(required = false) Long strategyRunnerId) {
        return strategyTradeService.getAll(strategyRunnerId);
    }

    @GetMapping("/{id}")
    public StrategyTradePayload getById(@PathVariable Long id) {
        return strategyTradeService.getById(id);
    }

    @PostMapping
    public ResponseEntity<StrategyTradePayload> create(@RequestBody StrategyTradePayload request) {
        StrategyTradePayload created = strategyTradeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }


    @PostMapping("/bulk")
    public List<StrategyTradePayload> saveAll(@RequestBody List<StrategyTradePayload> requests) {
        return strategyTradeService.saveAll(requests);
    }

    @PutMapping("/{id}")
    public StrategyTradePayload update(@PathVariable Long id, @RequestBody StrategyTradePayload request) {
        return strategyTradeService.update(id, request);
    }
}
