package com.skillbox.fibonacci.domain.model;

import com.skillbox.fibonacci.domain.model.exception.InvalidFibonacciIndexException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FibonacciIndexTest {

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -5, -10})
    void shouldThrowWhenIndexLessThanOne(int n) {
        assertThrows(InvalidFibonacciIndexException.class, () -> new FibonacciIndex(n));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 10, 47})
    void shouldCreateAndStorePassedIndex(int n) {
        FibonacciIndex index = new FibonacciIndex(n);
        assertEquals(n, index.n());
    }
}
