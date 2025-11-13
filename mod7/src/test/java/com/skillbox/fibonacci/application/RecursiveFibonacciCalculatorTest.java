package com.skillbox.fibonacci.application;

import com.skillbox.fibonacci.domain.model.FibonacciIndex;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecursiveFibonacciCalculatorTest {

    private final RecursiveFibonacciCalculator calculator = new RecursiveFibonacciCalculator();

    @ParameterizedTest
    @CsvSource({
            "1,1",
            "2,1",
            "3,2",
            "4,3",
            "5,5",
            "6,8",
            "9,34",
            "12,144",
            "15,610",
            "30,832040"
    })
    void returnsCorrectFibonacciValue(int n, long expected) {
        BigInteger result = calculator.getFibonacciNumber(new FibonacciIndex(n));
        assertEquals(BigInteger.valueOf(expected), result);
    }
}
