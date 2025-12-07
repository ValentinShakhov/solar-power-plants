package com.fastnedcharging.assignment.service

import com.fastnedcharging.assignment.api.exception.ValidationException
import com.fastnedcharging.assignment.domain.PowerPlant
import com.fastnedcharging.assignment.repository.PowerPlantRepository
import com.fastnedcharging.assignment.service.model.PowerPlantWithOutput
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Service
class PowerPlantService(
    private val repository: PowerPlantRepository,
    private val calculator: PowerOutputCalculator
) {

    fun replaceNetworkState(powerPlants: Collection<PowerPlant>) {
        validate(powerPlants)

        repository.truncate()
        repository.saveAll(powerPlants)
    }

    suspend fun calculateOutput(days: Int) = calculateOutput(repository.findAll(), days)

    suspend fun calculateOutput(
        powerPlants: Collection<PowerPlant>,
        days: Int
    ): Collection<PowerPlantWithOutput> = coroutineScope {
        powerPlants.map {
            async(Dispatchers.Default) {
                val daysSinceLoad = ChronoUnit.DAYS.between(it.createdOn, LocalDate.now()).toInt()
                val actualAge = it.ageInDays + daysSinceLoad
                val output = calculator.calculateSpanOutput(actualAge, days)
                PowerPlantWithOutput(it.name, actualAge + days, output)
            }
        }.awaitAll()
    }

    private fun validate(powerPlants: Collection<PowerPlant>) {
        val containsDuplicates = powerPlants.map { it.name }.toSet().size != powerPlants.size

        if (containsDuplicates) {
            throw ValidationException("Duplicate plant entries")
        }
    }
}