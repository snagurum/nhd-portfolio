package com.nhd.portfolio.controllers;

import com.nhd.portfolio.repository.StrategyPortfolioRepository;
import com.nhd.portfolio.repository.StrategyPortfolioBalanceRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;
import com.nhd.portfolio.repository.StrategyTradeRepository;
import com.nhd.portfolio.services.StrategyRunnerService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StrategyRunnerDeleteRecordsTest {

    private final StrategyRunnerRepository runners = mock(StrategyRunnerRepository.class);
    private final StrategyPortfolioRepository portfolios = mock(StrategyPortfolioRepository.class);
    private final StrategyPortfolioBalanceRepository portfolioBalances = mock(StrategyPortfolioBalanceRepository.class);
    private final StrategyTradeRepository trades = mock(StrategyTradeRepository.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var service = new StrategyRunnerService(runners, portfolios, portfolioBalances, trades);
        mvc = MockMvcBuilders.standaloneSetup(new StrategyRunnerController(service)).build();
    }

    @Test
    void deletesBothRecordTypesOnlyForRequestedRunner() throws Exception {
        when(runners.existsById(7L)).thenReturn(true);
        when(trades.deleteAllByStrategyRunnerId(7L)).thenReturn(3);
        when(portfolios.deleteAllByStrategyRunnerId(7L)).thenReturn(5);

        mvc.perform(delete("/api/v1/strategy-runner/7/records"))
                .andExpect(status().isNoContent());

        verify(trades).deleteAllByStrategyRunnerId(7L);
        verify(portfolios).deleteAllByStrategyRunnerId(7L);
        verify(runners, never()).deleteById(any());
    }

    @Test
    void returnsNotFoundWithoutDeletingForUnknownRunner() throws Exception {
        when(runners.existsById(99L)).thenReturn(false);

        mvc.perform(delete("/api/v1/strategy-runner/99/records"))
                .andExpect(status().isNotFound());

        verify(trades, never()).deleteAllByStrategyRunnerId(any());
        verify(portfolios, never()).deleteAllByStrategyRunnerId(any());
    }

    @Test
    void succeedsWhenThereAreNoChildRecords() throws Exception {
        when(runners.existsById(7L)).thenReturn(true);

        mvc.perform(delete("/api/v1/strategy-runner/7/records"))
                .andExpect(status().isNoContent());
    }

    @Test
    void reportsDeleteFailureWithoutReturningSuccess() throws Exception {
        when(runners.existsById(7L)).thenReturn(true);
        when(trades.deleteAllByStrategyRunnerId(7L)).thenThrow(new DataIntegrityViolationException("blocked"));

        mvc.perform(delete("/api/v1/strategy-runner/7/records"))
                .andExpect(status().isConflict());

        verify(portfolios, never()).deleteAllByStrategyRunnerId(any());
    }
}
