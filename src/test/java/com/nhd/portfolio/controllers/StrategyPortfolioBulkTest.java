package com.nhd.portfolio.controllers;

import com.nhd.portfolio.models.StrategyPortfolio;
import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.repository.StrategyPortfolioRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;
import com.nhd.portfolio.services.StrategyPortfolioService;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StrategyPortfolioBulkTest {

    private final StrategyPortfolioRepository repository = mock(StrategyPortfolioRepository.class);
    private final StrategyRunnerRepository runners = mock(StrategyRunnerRepository.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var service = new StrategyPortfolioService(repository, runners);
        mvc = MockMvcBuilders.standaloneSetup(new StrategyPortfolioController(service))
                .setControllerAdvice(new StrategyRecordExceptionHandler())
                .build();
    }

    @Test
    void getsPortfoliosMatchingRunnerAndExecutionDate() throws Exception {
        var date = LocalDate.of(2026, 11, 23);
        var runner = StrategyRunner.builder().id(7L).build();
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.findByStrategyRunnerIdAndExecutionDate(7L, date)).thenReturn(List.of(
                StrategyPortfolio.builder().id(12L).ticker("TCS").strategyRunner(runner)
                        .executionDate(date).build()));

        mvc.perform(get("/api/v1/strategy-portfolios").param("strategyRunnerId", "7")
                .param("executionDate", "2026-11-23"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].strategyRunnerId").value(7))
                .andExpect(jsonPath("$[0].date").value("2026-11-23"));
        verify(repository).findByStrategyRunnerIdAndExecutionDate(7L, date);
        verify(repository, never()).findByStrategyRunnerId(any());
    }

    @Test
    void returnsEmptyArrayWhenNoPortfoliosMatchDate() throws Exception {
        var date = LocalDate.of(2026, 11, 23);
        when(runners.findById(7L)).thenReturn(Optional.of(StrategyRunner.builder().id(7L).build()));
        when(repository.findByStrategyRunnerIdAndExecutionDate(7L, date)).thenReturn(List.of());

        mvc.perform(get("/api/v1/strategy-portfolios").param("strategyRunnerId", "7")
                .param("executionDate", "2026-11-23"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsInvalidDateOrMissingRunnerId() throws Exception {
        mvc.perform(get("/api/v1/strategy-portfolios").param("executionDate", "2026-11-23"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/strategy-portfolios").param("strategyRunnerId", "7")
                .param("executionDate", "invalid"))
                .andExpect(status().isBadRequest());
        verify(repository, never()).findByStrategyRunnerIdAndExecutionDate(any(), any());
    }

    @Test
    void returnsNotFoundWhenRunnerDoesNotExistForDateQuery() throws Exception {
        when(runners.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(get("/api/v1/strategy-portfolios").param("strategyRunnerId", "99")
                .param("executionDate", "2026-11-23"))
                .andExpect(status().isNotFound());
        verify(repository, never()).findByStrategyRunnerIdAndExecutionDate(any(), any());
    }
    @Test
    void createsPortfolioWithInactiveDate() throws Exception {
        when(runners.findById(7L)).thenReturn(Optional.of(StrategyRunner.builder().id(7L).build()));
        when(repository.save(any(StrategyPortfolio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(post("/api/v1/strategy-portfolios").contentType(MediaType.APPLICATION_JSON).content("""
                {"strategyRunnerId":7,"rebalanceDate":"2026-11-20","inActiveDate":"2026-11-21"}
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rebalanceDate").value("2026-11-20"))
                .andExpect(jsonPath("$.inActiveDate").value("2026-11-21"));
    }

    @Test
    void updatesAndClearsInactiveDate() throws Exception {
        var runner = StrategyRunner.builder().id(7L).build();
        var portfolio = StrategyPortfolio.builder().id(9L).strategyRunner(runner).build();
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.findById(9L)).thenReturn(Optional.of(portfolio));
        when(repository.save(any(StrategyPortfolio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(put("/api/v1/strategy-portfolios/9").contentType(MediaType.APPLICATION_JSON).content("""
                {"strategyRunnerId":7,"rebalanceDate":"2026-11-20","inActiveDate":"2026-11-21"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rebalanceDate").value("2026-11-20"))
                .andExpect(jsonPath("$.inActiveDate").value("2026-11-21"));
        assertEquals(LocalDate.of(2026, 11, 21), portfolio.getInActiveDate());

        mvc.perform(put("/api/v1/strategy-portfolios/9").contentType(MediaType.APPLICATION_JSON).content("""
                {"strategyRunnerId":7,"inActiveDate":null}
                """))
                .andExpect(status().isOk());
        assertEquals(null, portfolio.getInActiveDate());
    }
    @Test
    void createsAndUpdatesRecordsInOneBulkRequest() throws Exception {
        var runner = StrategyRunner.builder().id(7L).build();
        var existing = StrategyPortfolio.builder().id(9L).strategyRunner(runner).ticker("OLD").build();
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.findById(9L)).thenReturn(Optional.of(existing));
        when(repository.saveAll(anyList())).thenAnswer(invocation -> {
            List<StrategyPortfolio> entities = invocation.getArgument(0);
            var nextId = new AtomicLong(20L);
            entities.forEach(entity -> {
                if (entity.getId() == null) {
                    entity.setId(nextId.getAndIncrement());
                }
            });
            return entities;
        });

        mvc.perform(post("/api/v1/strategy-portfolios/bulk").contentType(MediaType.APPLICATION_JSON).content("""
                [
                  {"ticker":"ABC","quantity":10,"averagePrice":123.45,"date":"2026-11-20","rebalanceDate":"2026-11-20","inActiveDate":"2026-11-21","strategyRunnerId":7},
                  {"id":9,"ticker":"XYZ","quantity":5,"averagePrice":234.56,"date":"2026-11-20","rebalanceDate":"2026-11-20","inActiveDate":"2026-11-21","strategyRunnerId":7}
                ]
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(20))
                .andExpect(jsonPath("$[1].id").value(9))
                .andExpect(jsonPath("$[0].date").value("2026-11-20"))
                .andExpect(jsonPath("$[1].ticker").value("XYZ"))
                .andExpect(jsonPath("$[1].inActiveDate").value("2026-11-21"))
                .andExpect(jsonPath("$[1].active").doesNotExist());
        assertEquals(LocalDate.of(2026, 11, 20), existing.getExecutionDate());
        assertEquals(LocalDate.of(2026, 11, 21), existing.getInActiveDate());
        assertEquals(LocalDate.of(2026, 11, 20), existing.getRebalanceDate());
        verify(repository).saveAll(anyList());
    }

    @Test
    void rejectsMissingRunnerWithoutSavingAnyRows() throws Exception {
        when(runners.findById(7L)).thenReturn(Optional.of(StrategyRunner.builder().id(7L).build()));
        when(runners.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(post("/api/v1/strategy-portfolios/bulk").contentType(MediaType.APPLICATION_JSON).content("""
                [{"strategyRunnerId":7},{"strategyRunnerId":99}]
                """))
                .andExpect(status().isNotFound());
        verify(repository, never()).saveAll(any());
    }

    @Test
    void rejectsNullItemsWithBadRequest() throws Exception {
        mvc.perform(post("/api/v1/strategy-portfolios/bulk").contentType(MediaType.APPLICATION_JSON).content("[null]"))
                .andExpect(status().isBadRequest());
        verify(repository, never()).saveAll(any());
    }

    @Test
    void rejectsUnknownUpdateIdWithoutSaving() throws Exception {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        mvc.perform(post("/api/v1/strategy-portfolios/bulk").contentType(MediaType.APPLICATION_JSON).content("""
                [{"id":999,"strategyRunnerId":7}]
                """))
                .andExpect(status().isNotFound());
        verify(repository, never()).saveAll(any());
    }
}