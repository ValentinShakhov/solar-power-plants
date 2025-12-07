package com.fastnedcharging.assignment.domain

import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.time.LocalDate

@Entity
class PowerPlant(
    @Id
    val name: String,
    val ageInDays: Int,
    val createdOn: LocalDate
)
