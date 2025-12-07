package com.fastnedcharging.assignment

import org.flywaydb.core.Flyway
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtensionContext
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.utility.DockerImageName

private val dbContainer = PostgreSQLContainer(DockerImageName.parse("postgres").withTag("17"))
    .withDatabaseName("solar")
    .withUsername("postgres")
    .withPassword("postgres")

class DBTestContainerExtension : BeforeEachCallback {

    companion object {
        lateinit var flyway: Flyway
    }

    init {
        if (!dbContainer.isRunning) {
            dbContainer.start()
            System.setProperty("spring.datasource.url", dbContainer.jdbcUrl)
            System.setProperty("spring.datasource.username", dbContainer.username)
            System.setProperty("spring.datasource.password", dbContainer.password)
        }
    }

    override fun beforeEach(context: ExtensionContext) {
        flyway = Flyway.configure().apply {
            locations("classpath:db/migration", "classpath:db/test-migration")
            cleanDisabled(false)
            dataSource(
                dbContainer.jdbcUrl,
                dbContainer.username,
                dbContainer.password
            )
        }.load()
        flyway.clean()
        flyway.migrate()
    }
}
