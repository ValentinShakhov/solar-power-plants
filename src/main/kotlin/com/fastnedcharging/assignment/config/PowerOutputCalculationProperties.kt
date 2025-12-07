package com.fastnedcharging.assignment.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.ConstructorBinding

@ConfigurationProperties("power-output-calculation")
class PowerOutputCalculationProperties
@ConstructorBinding constructor(
    val ageVariableName: String,
    val formula: String,
    val plantSetupDays: Int,
    val yearsLifeSpan: Int,
    val yearlySunHours: Int
)