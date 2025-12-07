package com.fastnedcharging.assignment.service

import com.fastnedcharging.assignment.api.exception.ValidationException
import com.fastnedcharging.assignment.domain.PowerPlant
import com.fastnedcharging.assignment.repository.PowerPlantRepository
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.junit.jupiter.MockitoExtension
import java.time.LocalDate

@ExtendWith(MockitoExtension::class)
class PowerPlantServiceTest {

    @Mock
    lateinit var powerPlantRepository: PowerPlantRepository

    @Mock
    lateinit var powerOutputCalculator: PowerOutputCalculator

    @InjectMocks
    lateinit var powerPlantService: PowerPlantService

    @Test
    fun `when replace power plants network state should clean table`() {
        //GIVEN
        val powerPlant = PowerPlant("name", 1, LocalDate.now())

        //WHEN
        powerPlantService.replaceNetworkState(listOf(powerPlant))

        //THEN
        verify(powerPlantRepository).truncate()
        verify(powerPlantRepository).saveAll(listOf(powerPlant))
    }

    @Test
    fun `when replace power plants network state fail - duplicate entries`() {
        //GIVEN
        val sameName = "name"

        //WHEN
        assertThrows<ValidationException> {
            powerPlantService.replaceNetworkState(
                listOf(
                    PowerPlant(sameName, 1, LocalDate.now()),
                    PowerPlant(sameName, 1, LocalDate.now())
                )
            )
        }
    }

    @Test
    fun `when uploaded power plants should calculate output`() {
        //GIVEN
        val name = "name"
        val age = 80
        val output = 100.0
        val daysSpan = 100

        `when`(powerOutputCalculator.calculateSpanOutput(age, daysSpan)).thenReturn(output)

        //WHEN
        val result = runBlocking {
            powerPlantService.calculateOutput(listOf(PowerPlant(name, age, LocalDate.now())), daysSpan)
        }

        //THEN
        Assertions.assertEquals(name, result.first().name)
        Assertions.assertEquals(output, result.first().output)
        Assertions.assertEquals(age + daysSpan, result.first().ageInDays)
    }

    @Test
    fun `when loaded power plants in past should calculate output`() {
        //GIVEN
        val name = "name"
        val age = 80
        val output = 100.0
        val daysSinceLoad = 50
        val daysSpan = 100

        `when`(powerOutputCalculator.calculateSpanOutput(age + daysSinceLoad, daysSpan)).thenReturn(output)

        //WHEN
        val result = runBlocking {
            powerPlantService.calculateOutput(
                listOf(
                    PowerPlant(
                        name,
                        age,
                        LocalDate.now().minusDays(daysSinceLoad.toLong())
                    )
                ), daysSpan
            )
        }

        //THEN
        Assertions.assertEquals(name, result.first().name)
        Assertions.assertEquals(output, result.first().output)
        Assertions.assertEquals(age + daysSinceLoad + daysSpan, result.first().ageInDays)
    }
}