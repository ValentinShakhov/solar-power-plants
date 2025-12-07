package com.fastnedcharging.assignment.api

import com.fasterxml.jackson.databind.JsonNode
import com.fastnedcharging.assignment.DBTestContainerExtension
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
import org.springframework.util.LinkedMultiValueMap

@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(DBTestContainerExtension::class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConstructionManagerControllerITest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `when upload power plants should return power output`() {
        //GIVEN
        val requestBody = fromFile("/request/power-plants-upload.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/upload?days=100",
            HttpMethod.POST,
            HttpEntity(
                requestBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.MULTIPART_FORM_DATA.toString()
                    )
                })
            ),
            JsonNode::class.java
        )

        //THEN
        Assertions.assertEquals(10851.867142052917, result.body!!.path("produced-kwh").asDouble())

        with(result.body!!.path("network")) {
            Assertions.assertTrue(map { it.path("name").asText() }
                .containsAll(listOf("Power plant 1", "Power plant 2")))
            Assertions.assertTrue(map { it.path("age").asInt() }
                .containsAll(listOf(954, 573)))
        }
    }

    @Test
    fun `when upload power plants should fail - cannot parse`() {
        //GIVEN
        val requestBody = fromFile("/request/power-plants-upload-missing-property.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/upload?days=100",
            HttpMethod.POST,
            HttpEntity(
                requestBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.MULTIPART_FORM_DATA.toString()
                    )
                })
            ),
            String::class.java
        )

        //THEN
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.statusCode)
        Assertions.assertEquals("Invalid request: name is missing", result.body)
    }

    @Test
    fun `when upload power plants should fail - failed validations`() {
        //GIVEN
        val requestBody = fromFile("/request/power-plants-upload-incorrect-param-values.json")

        //WHEN
        val result = restTemplate.exchange(
            "http://localhost:$port/solar-simulator/upload?days=100",
            HttpMethod.POST,
            HttpEntity(
                requestBody,
                HttpHeaders(HttpHeaders().apply {
                    set(
                        HttpHeaders.CONTENT_TYPE,
                        MediaType.MULTIPART_FORM_DATA.toString()
                    )
                })
            ),
            String::class.java
        )

        //THEN
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, result.statusCode)
        Assertions.assertEquals("Invalid request: [Age must be at least 0, Age must be at least 0]", result.body)
    }

    private fun fromFile(path: String): LinkedMultiValueMap<String, Any> =
        LinkedMultiValueMap<String, Any>()
            .apply {
                add("file", ClassPathResource(path))
            }
}
