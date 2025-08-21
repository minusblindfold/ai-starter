package com.pcc.tools;

import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

/**
 * Calculator tools that can be used by the AI assistant
 */
@Slf4j
@Service
public class CalculatorTools {
    
    @Tool(description = "Add two numbers together")
    public double add(int a, int b) {
        log.info("Adding {} + {}", a, b);
        return a + b;
    }
    
    @Tool(description = "Subtract the second number from the first")
    public double subtract(int a, int b) {
        log.info("Subtracting {} - {}", a, b);
        return a - b;
    }
    
    @Tool(description = "Multiply two numbers")
    public double multiply(int a, int b) {
        log.info("Multiplying {} * {}", a, b);
        return a * b;
    }
    
    @Tool(description = "Divide the first number by the second")
    public String divide(int a, int b) {
        log.info("Dividing {} / {}", a, b);
        if (b == 0) {
            return "Error: Cannot divide by zero";
        }
        return String.valueOf(a / b);
    }
    
    @Tool(description = "Calculate the power of a number (a raised to the power of b)")
    public double power(int a, int b) {
        log.info("Calculating {} ^ {}", a, b);
        return Math.pow(a, b);
    }
    
    @Tool(description = "Calculate the square root of a number")
    public String sqrt(int number) {
        log.info("Calculating square root of {}", number);
        if (number < 0) {
            return "Error: Cannot calculate square root of negative number";
        }
        return String.valueOf(Math.sqrt(number));
    }
}