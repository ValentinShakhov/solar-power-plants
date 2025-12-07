package com.fastnedcharging.assignment.service

import com.fastnedcharging.assignment.config.PowerOutputCalculationProperties
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(classes = [PowerOutputCalculator::class])
@EnableConfigurationProperties(PowerOutputCalculationProperties::class)
class PowerOutputCalculatorTest {

    @Autowired
    lateinit var powerOutputCalculator: PowerOutputCalculator

    @Test
    fun `should return 0 - plant setup period`() {
        Assertions.assertEquals(0.0, powerOutputCalculator.calculateSpanOutput(0, 1))
    }

    @Test
    fun `should return 0 - last day of plant setup period`() {
        Assertions.assertEquals(0.0, powerOutputCalculator.calculateSpanOutput(0, 60))
    }

    @Test
    fun `should return 0 when days span is zero`() {
        Assertions.assertEquals(0.0, powerOutputCalculator.calculateSpanOutput(100, 0))
    }

    @Test
    fun `should return 1 day output`() {
        Assertions.assertEquals(54.74948395571403, powerOutputCalculator.calculateSpanOutput(0, 61))
    }

    @Test
    fun `should return max lifespan output`() {
        Assertions.assertEquals(
            468342.46575342456,
            powerOutputCalculator.calculateSpanOutput(0, 25 * 365 + 60)
        )
    }

    @Test
    fun `should return max lifespan output after lifespan period`() {
        Assertions.assertEquals(
            468342.46575342456,
            powerOutputCalculator.calculateSpanOutput(0, 25 * 365 + 61)
        )
    }

    @Test
    fun `should return max lifespan minus 1 day output`() {
        Assertions.assertEquals(
            468294.5648339275,
            powerOutputCalculator.calculateSpanOutput(0, 25 * 365 + 59)
        )
    }

    @Test
    fun `should return power output`() {
        Assertions.assertEquals(
            5471.232876712329,
            powerOutputCalculator.calculateSpanOutput(60, 100)
        )
    }
}