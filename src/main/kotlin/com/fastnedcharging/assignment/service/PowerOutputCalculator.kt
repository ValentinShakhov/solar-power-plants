package com.fastnedcharging.assignment.service

import com.fastnedcharging.assignment.config.PowerOutputCalculationProperties
import net.objecthunter.exp4j.ExpressionBuilder
import org.springframework.stereotype.Service

@Service
class PowerOutputCalculator(private val calculationProperties: PowerOutputCalculationProperties) {

    private val daysInYear = 365

    fun calculateSpanOutput(age: Int, days: Int): Double {
        val expression = ExpressionBuilder(calculationProperties.formula)
            .variable(calculationProperties.ageVariableName)
            .build()

        var result = 0.0

        for (i in 0 until days) {
            val curAge = age + i

            with(calculationProperties) {
                if (curAge >= plantSetupDays && curAge < (plantSetupDays + yearsLifeSpan * daysInYear)) {
                    val curDayPower = expression.setVariable(ageVariableName, curAge.toDouble()).evaluate()
                    val curDayOutput = curDayPower * yearlySunHours / daysInYear

                    result += curDayOutput
                }
            }
        }

        return result
    }
}