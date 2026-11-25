package com.nhd.portfolio.controllers;

import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.services.StrategyRunnerService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/strategy-runner")
@RequiredArgsConstructor
public class StrategyRunnerController {

    private final StrategyRunnerService strategyRunnerService;

    @PostMapping("/bulk")
    public List<StrategyRunner> saveAll(@RequestBody List<StrategyRunner> requests) {
        return strategyRunnerService.saveAll(requests);
    }

    @GetMapping
    public List<StrategyRunner> getAllStrategyRunners() {
        return strategyRunnerService.getAllStrategyRunners();
    }

    @GetMapping("/{id}")
    public StrategyRunner getStrategyRunnerById(@PathVariable Long id) {
        return strategyRunnerService.getStrategyRunnerById(id);
    }

    @PostMapping
    public ResponseEntity<StrategyRunner> createStrategyRunner(@RequestBody StrategyRunner strategyRunner) {
        StrategyRunner created = strategyRunnerService.createStrategyRunner(strategyRunner);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public StrategyRunner updateStrategyRunner(@PathVariable Long id,
                                          @RequestBody StrategyRunner strategyRunner) {
        if (strategyRunner.getId() != null && !id.equals(strategyRunner.getId())) {
            throw new IllegalArgumentException("Strategy id must match the URL id");
        }
        strategyRunner.setId(id);
        return strategyRunnerService.updateStrategyRunner(strategyRunner);
    }

    @DeleteMapping("/{id}/records")
    public ResponseEntity<Void> deleteStrategyRecords(@PathVariable Long id) {
        strategyRunnerService.deleteStrategyRecords(id);
        return ResponseEntity.noContent().build();
    }
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(EntityNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleConflict(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Strategy data violates a database constraint; strategy names must be unique per username"));
    }
}
