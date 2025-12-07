package com.fastnedcharging.assignment.api

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.fastnedcharging.assignment.api.dto.request.PowerPlantRequestDto
import com.fastnedcharging.assignment.api.dto.response.PowerPlantsUploadResponseDto
import com.fastnedcharging.assignment.api.exception.EmptyFileException
import com.fastnedcharging.assignment.domain.PowerPlant
import com.fastnedcharging.assignment.service.PowerPlantService
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import kotlinx.coroutines.runBlocking
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

//TODO Should be accessible only by a Construction Manager
@RestController
@RequestMapping("/solar-simulator")
class ConstructionManagerController(
    private val objectMapper: ObjectMapper,
    private val validator: Validator,
    private val service: PowerPlantService
) {

    @PostMapping("/upload", consumes = ["multipart/form-data"])
    fun uploadPowerPlantsFile(
        @RequestParam("file") file: MultipartFile,
        @RequestParam days: Int
    ): PowerPlantsUploadResponseDto =
        runBlocking {
            val powerPlantsWithOutput = service.calculateOutput(powerPlants = extractFromFile(file), days)
            PowerPlantsUploadResponseDto.fromModel(powerPlantsWithOutput)
        }

    private fun extractFromFile(file: MultipartFile): Collection<PowerPlant> {
        if (file.isEmpty) {
            throw EmptyFileException()
        }

        return objectMapper.readValue(file.inputStream, object : TypeReference<Collection<PowerPlantRequestDto>>() {})
            .also { validate(it) }
            .map { it.toDomain() }
    }

    private fun validate(requestObjects: Collection<PowerPlantRequestDto>) {
        val violations = requestObjects.flatMapTo(HashSet()) { validator.validate(it) }
        if (violations.isNotEmpty()) {
            throw ConstraintViolationException(violations)
        }
    }
}
