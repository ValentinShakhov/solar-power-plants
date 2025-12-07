package com.fastnedcharging.assignment.api.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import com.fastnedcharging.assignment.service.model.PowerPlantWithOutput

class PowerPlantWithOutputResponseDto(
    val name: String,
    @JsonProperty("age")
    val ageInDays: Int,
    @JsonProperty("output-in-kwh")
    val output: Double
) {
    companion object {
        fun fromModel(powerPlantWithOutput: PowerPlantWithOutput) = PowerPlantWithOutputResponseDto(
            powerPlantWithOutput.name,
            powerPlantWithOutput.ageInDays,
            powerPlantWithOutput.output
        )
    }
}