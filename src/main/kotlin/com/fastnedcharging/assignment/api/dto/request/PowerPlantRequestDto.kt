package com.fastnedcharging.assignment.api.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import com.fastnedcharging.assignment.domain.PowerPlant
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import java.time.LocalDate

class PowerPlantRequestDto(
    @field:Size(max = 150, message = "Name must be at most 150 characters")
    private val name: String,
    @JsonProperty("age")
    @field:Min(value = 0, message = "Age must be at least 0")
    private val ageInDays: Int
) {
    fun toDomain(): PowerPlant =
        PowerPlant(
            name = name,
            ageInDays = ageInDays,
            createdOn = LocalDate.now()
        )
}
