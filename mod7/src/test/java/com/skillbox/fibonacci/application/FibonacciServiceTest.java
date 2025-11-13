package com.skillbox.fibonacci.application;

import com.skillbox.fibonacci.adapter.persistence.FibonacciRepository;
import com.skillbox.fibonacci.adapter.persistence.entity.FibonacciNumberEntity;
import com.skillbox.fibonacci.domain.model.FibonacciIndex;
import com.skillbox.fibonacci.domain.model.FibonacciNumber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigInteger;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FibonacciServiceTest {

    @Mock
    private FibonacciRepository repository;
    
    @Mock
    private RecursiveFibonacciCalculator calculator;

    private FibonacciService service;

    @Captor
    private ArgumentCaptor<FibonacciNumberEntity> entityCaptor;

    @BeforeEach
    void setUp() {
        service = new FibonacciService(repository, calculator);
    }

    @Test
    void returnsNumberFromDbWhenExists() {
        // given
        int n = 9;
        long v = 34L;
        when(repository.findByIndex(n)).thenReturn(Optional.of(new FibonacciNumberEntity(n, v)));

        // when
        FibonacciNumber result = service.fibonacciNumber(new FibonacciIndex(n));

        // then
        assertEquals(n, result.n().n());
        assertEquals(BigInteger.valueOf(v), result.value());
        verify(repository).findByIndex(n);
        verify(calculator, never()).getFibonacciNumber(any());
        verify(repository, never()).save(any());
    }

    @Test
    void calculatesAndSavesWhenNotInDb() {
        // given
        int n = 9;
        long v = 34L;
        when(repository.findByIndex(n)).thenReturn(Optional.empty());
        when(calculator.getFibonacciNumber(new FibonacciIndex(n))).thenReturn(BigInteger.valueOf(v));

        // when
        FibonacciNumber result = service.fibonacciNumber(new FibonacciIndex(n));

        // then
        assertEquals(n, result.n().n());
        assertEquals(BigInteger.valueOf(v), result.value());

        verify(repository).findByIndex(n);
        verify(calculator).getFibonacciNumber(new FibonacciIndex(n));
        verify(repository).save(entityCaptor.capture());

        FibonacciNumberEntity saved = entityCaptor.getValue();
        assertEquals(n, saved.getIndex());
        assertEquals(v, saved.getValue());
    }
}
