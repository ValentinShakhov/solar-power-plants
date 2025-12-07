package com.fastnedcharging.assignment.api

import com.fastnedcharging.assignment.api.dto.request.PowerPlantRequestDto
import com.fastnedcharging.assignment.api.dto.response.PowerPlantWithOutputResponseDto
import com.fastnedcharging.assignment.api.dto.response.PowerPlantsTotalOutputResponseDto
import com.fastnedcharging.assignment.service.PowerPlantService
import jakarta.validation.Valid
import kotlinx.coroutines.runBlocking
import org.springframework.http.HttpStatus
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*

//TODO Should be accessible only by a User
@Validated
@RestController
@RequestMapping("/solar-simulator")
class UserController(private val service: PowerPlantService) {

    @PostMapping("/load")
    @ResponseStatus(HttpStatus.RESET_CONTENT)
    fun loadPowerPlants(@RequestBody @Valid powerPlantsRequestDto: Collection<@Valid PowerPlantRequestDto>) =
        service.replaceNetworkState(powerPlantsRequestDto.map { it.toDomain() })

    @GetMapping("/output/{days}")
    fun getPowerPlantsOutput(@PathVariable days: Int): PowerPlantsTotalOutputResponseDto =
        runBlocking {
            val powerPlantsWithOutput = service.calculateOutput(days)
            PowerPlantsTotalOutputResponseDto.fromModel(powerPlantsWithOutput)
        }

    @GetMapping("/network/{days}")
    fun getNetworkOutput(@PathVariable days: Int): Collection<PowerPlantWithOutputResponseDto> =
        runBlocking {
            service.calculateOutput(days)
                .map { PowerPlantWithOutputResponseDto.fromModel(it) }
        }
}
