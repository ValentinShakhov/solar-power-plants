package com.fastnedcharging.assignment.repository

import com.fastnedcharging.assignment.domain.PowerPlant
import jakarta.transaction.Transactional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.util.*


interface PowerPlantRepository : JpaRepository<PowerPlant, UUID> {

    @Modifying
    @Transactional
    @Query(value = "TRUNCATE TABLE power_plant", nativeQuery = true)
    fun truncate()
}
