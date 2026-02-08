package com.example

import com.example.models.ApiResponse
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import io.ktor.server.testing.*
import org.koin.java.KoinJavaComponent.inject
import kotlin.test.Test
import kotlin.test.assertEquals
import com.example.repository.HeroRepository
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString


class ApplicationTest {
    private val heroRepository:HeroRepository by inject(HeroRepository::class.java)

    @Test
    fun accessRootEndpoint_AssertCorrectInformation() = testApplication {
        application {
            module()
        }
        client.get("/").apply {
            val response = client.get("/")

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("Welcome to Buruto API", response.bodyAsText())
        }
    }

    @Test
    fun accessAllHeroesEndpoint_AssertCorrectInformation() = testApplication {
        application {
            module()
        }
        val response = client.get("/boruto/heroes")

        assertEquals(HttpStatusCode.OK, response.status)

        val expected = ApiResponse(
            success = true,
            message = "ok",
            prevPage = null,
            nextPage = 2,
            heroes = heroRepository.page1,
        )

        val actual = Json.decodeFromString<ApiResponse>(
            response.bodyAsText()
        )

        assertEquals(expected, actual)

    }
}
