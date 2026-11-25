package com.nhd.portfolio.controllers;

import com.nhd.portfolio.models.StrategyTrade;
import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.repository.StrategyTradeRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;
import com.nhd.portfolio.services.StrategyTradeService;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StrategyTradeBulkTest {

    private final StrategyTradeRepository repository = mock(StrategyTradeRepository.class);
    private final StrategyRunnerRepository runners = mock(StrategyRunnerRepository.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var service = new StrategyTradeService(repository, runners);
        mvc = MockMvcBuilders.standaloneSetup(new StrategyTradeController(service))
                .setControllerAdvice(new StrategyRecordExceptionHandler())
                .build();
    }

    @Test
    void createsAndUpdatesRecordsInOneBulkRequest() throws Exception {
        var runner = StrategyRunner.builder().id(7L).build();
        var existing = StrategyTrade.builder().id(9L).strategyRunner(runner).ticker("OLD").build();
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.findById(9L)).thenReturn(Optional.of(existing));
        when(repository.saveAll(anyList())).thenAnswer(invocation -> {
            List<StrategyTrade> entities = invocation.getArgument(0);
            var nextId = new AtomicLong(20L);
            entities.forEach(entity -> {
                if (entity.getId() == null) {
                    entity.setId(nextId.getAndIncrement());
                }
            });
            return entities;
        });

        mvc.perform(post("/api/v1/strategy-trades/bulk").contentType(MediaType.APPLICATION_JSON).content("""
                [
                  {"ticker":"ABC","quantity":10,"averagePrice":123.45,"date":"2026-11-20","type":"BUY","strategyRunnerId":7},
                  {"id":9,"ticker":"XYZ","quantity":5,"averagePrice":234.56,"date":"2026-11-20","type":"BUY","strategyRunnerId":7}
                ]
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(20))
                .andExpect(jsonPath("$[1].id").value(9))
                .andExpect(jsonPath("$[0].date").value("2026-11-20"))
                .andExpect(jsonPath("$[1].ticker").value("XYZ"))
                .andExpect(jsonPath("$[1].type").value("BUY"));
        assertEquals(LocalDate.of(2026, 11, 20), existing.getExecutionDate());
        verify(repository).saveAll(anyList());
    }

    @Test
    void rejectsMissingRunnerWithoutSavingAnyRows() throws Exception {
        when(runners.findById(7L)).thenReturn(Optional.of(StrategyRunner.builder().id(7L).build()));
        when(runners.findById(99L)).thenReturn(Optional.empty());

        mvc.perform(post("/api/v1/strategy-trades/bulk").contentType(MediaType.APPLICATION_JSON).content("""
                [{"strategyRunnerId":7},{"strategyRunnerId":99}]
                """))
                .andExpect(status().isNotFound());
        verify(repository, never()).saveAll(any());
    }

    @Test
    void rejectsNullItemsWithBadRequest() throws Exception {
        mvc.perform(post("/api/v1/strategy-trades/bulk").contentType(MediaType.APPLICATION_JSON).content("[null]"))
                .andExpect(status().isBadRequest());
        verify(repository, never()).saveAll(any());
    }

    @Test
    void rejectsUnknownUpdateIdWithoutSaving() throws Exception {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        mvc.perform(post("/api/v1/strategy-trades/bulk").contentType(MediaType.APPLICATION_JSON).content("""
                [{"id":999,"strategyRunnerId":7}]
                """))
                .andExpect(status().isNotFound());
        verify(repository, never()).saveAll(any());
    }
}