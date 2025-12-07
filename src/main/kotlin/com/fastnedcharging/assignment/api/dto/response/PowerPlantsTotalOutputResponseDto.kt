package com.fastnedcharging.assignment.api.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import com.fastnedcharging.assignment.service.model.PowerPlantWithOutput

class PowerPlantsTotalOutputResponseDto(
    @JsonProperty("total-output-in-kwh")
    val totalOutput: Double
) {
    companion object {
        fun fromModel(powerPlantsWithOutput: Collection<PowerPlantWithOutput>): PowerPlantsTotalOutputResponseDto =
            PowerPlantsTotalOutputResponseDto(totalOutput = powerPlantsWithOutput.sumOf { it.output })
    }
}