package com.fastnedcharging.assignment.api

import com.fasterxml.jackson.databind.JsonNode
import com.fastnedcharging.assignment.DBTestContainerExtension
import com.fastnedcharging.assignment.repository.PowerPlantRepository
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.core.io.ClassPathResource
import org.springframework.http.*
import org.springframework.test.context.ActiveProfiles
import java.nio.file.Files
import kotlin.test.assertEquals

@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(DBTestContainerExtension::class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerITest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var powerPlantRepository: PowerPlantRepository

    @Test
    fun `when load power plants should replace state`() {
        //GIVEN
        val requestJsonBody = requestBody("/request/power-plants-load.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/load",
            HttpMethod.POST,
            HttpEntity(
                requestJsonBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON.toString()
                    )
                })
            ),
            String::class.java
        )

        //THEN
        Assertions.assertEquals(HttpStatus.RESET_CONTENT, result.statusCode)

        val powerPlants = powerPlantRepository.findAll()
        assertEquals(2, powerPlants.size)
        assertEquals("Power plant 1", powerPlants[0].name)
        assertEquals(854, powerPlants[0].ageInDays)
        assertEquals("Power plant 2", powerPlants[1].name)
        assertEquals(473, powerPlants[1].ageInDays)
    }

    @Test
    fun `when load power plants should fail - incorrect age`() {
        //GIVEN
        val requestJsonBody = requestBody("/request/power-plants-load-incorrect-age.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/load",
            HttpMethod.POST,
            HttpEntity(
                requestJsonBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON.toString()
                    )
                })
            ),
            String::class.java
        )

        //THEN
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.statusCode)
    }

    @Test
    fun `when load power plants should fail - incorrect name`() {
        //GIVEN
        val requestJsonBody = requestBody("/request/power-plants-load-incorrect-name.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/load",
            HttpMethod.POST,
            HttpEntity(
                requestJsonBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON.toString()
                    )
                })
            ),
            String::class.java
        )

        //THEN
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.statusCode)
    }

    @Test
    fun `when load power plants should fail - incorrect param name`() {
        //GIVEN
        val requestJsonBody = requestBody("/request/power-plants-load-incorrect-param-name.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/load",
            HttpMethod.POST,
            HttpEntity(
                requestJsonBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON.toString()
                    )
                })
            ),
            String::class.java
        )

        //THEN
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.statusCode)
    }

    @Test
    fun `when load power plants should fail - incorrect param type`() {
        //GIVEN
        val requestJsonBody = requestBody("/request/power-plants-load-incorrect-param-type.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/load",
            HttpMethod.POST,
            HttpEntity(
                requestJsonBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON.toString()
                    )
                })
            ),
            String::class.java
        )

        //THEN
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.statusCode)
    }

    @Test
    fun `get total power plants output`() {
        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/output/100",
            HttpMethod.GET,
            HttpEntity(
                null,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON.toString()
                    )
                })
            ),
            JsonNode::class.java
        )

        //THEN
        Assertions.assertEquals(16413.698630136987, result.body!!.path("total-output-in-kwh").asDouble())
    }

    @Test
    fun `get power plants with outputs`() {
        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/network/100",
            HttpMethod.GET,
            HttpEntity(
                null,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON.toString()
                    )
                })
            ),
            JsonNode::class.java
        )

        //THEN
        val bodyChildren = result.body!!.toList()
        bodyChildren.forEach {
            Assertions.assertEquals(160, it.path("age").asInt())
            Assertions.assertEquals(5471.232876712329, it.path("output-in-kwh").asDouble())
        }

        Assertions.assertTrue(bodyChildren.map { it.path("name").asText() }
            .containsAll(listOf("Power plant 1", "Power plant 2", "Power plant 3")))
    }

    private fun requestBody(path: String): String =
        Files.readString(ClassPathResource(path).file.toPath())
}
