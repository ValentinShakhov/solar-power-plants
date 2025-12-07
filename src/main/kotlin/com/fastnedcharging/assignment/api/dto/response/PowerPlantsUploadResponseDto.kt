package com.fastnedcharging.assignment.api.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import com.fastnedcharging.assignment.service.model.PowerPlantWithOutput

class PowerPlantsUploadResponseDto(
    @JsonProperty("produced-kwh")
    val output: Double,
    @JsonProperty("network")
    val powerPlants: Collection<PowerPlantResponseDto>
) {
    companion object {
        fun fromModel(powerPlantsWithOutput: Collection<PowerPlantWithOutput>): PowerPlantsUploadResponseDto =
            PowerPlantsUploadResponseDto(
                output = powerPlantsWithOutput.sumOf { it.output },
                powerPlants = powerPlantsWithOutput.map { PowerPlantResponseDto(it.name, it.ageInDays) })
    }
}

class PowerPlantResponseDto(
    val name: String,
    @JsonProperty("age")
    val ageInDays: Int
)