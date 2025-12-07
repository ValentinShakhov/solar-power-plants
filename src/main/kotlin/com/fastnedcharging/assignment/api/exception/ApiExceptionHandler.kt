package com.fastnedcharging.assignment.api.exception

import com.fasterxml.jackson.databind.exc.InvalidFormatException
import com.fasterxml.jackson.module.kotlin.MissingKotlinParameterException
import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus

@ControllerAdvice
class ApiExceptionHandler {

    private val logger = KotlinLogging.logger {}

    @ExceptionHandler(ValidationException::class)
    fun handleValidationException(e: ValidationException): ResponseEntity<String> {
        logger.debug { e.message }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request: ${e.message}")
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolationException(e: ConstraintViolationException): ResponseEntity<String> {
        logger.debug { e.message }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("Invalid request: ${e.constraintViolations.map { it.message }}")
    }

    //TODO migrate to newer jackson-module-kotlin library version
    @ExceptionHandler(MissingKotlinParameterException::class)
    fun handleMissingParameterException(e: MissingKotlinParameterException): ResponseEntity<String> {
        logger.debug { e.message }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body("Invalid request: ${e.parameter.name} is missing")
    }

    @ExceptionHandler(InvalidFormatException::class)
    fun handleInvalidFormatException(e: InvalidFormatException): ResponseEntity<String> {
        logger.debug { e.message }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid value: ${e.value}")
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadableRequestException(e: HttpMessageNotReadableException): ResponseEntity<String> {
        val cause = e.cause

        when (cause) {
            is MissingKotlinParameterException -> {
                return handleMissingParameterException(cause)
            }

            is InvalidFormatException -> {
                return handleInvalidFormatException(cause)
            }

            else -> {
                logger.warn(e) { "Unhandled exception" }
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid request")
            }
        }
    }

    /*
        Log every non-caught exception for further error handling improvements
     */
    @ExceptionHandler(Exception::class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    fun handleAnyException(e: Exception) {
        logger.error { e.message }
    }
}
