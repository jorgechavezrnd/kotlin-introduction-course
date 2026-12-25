package com.codely.demo.cat

import org.http4k.core.HttpHandler
import org.http4k.core.Method
import org.http4k.core.Request
import org.http4k.core.Status
import org.json.JSONArray

class HttpBreedClient(
    private val client: HttpHandler,
    private val apiKey: String? = System.getenv("CAT_API_KEY"),
) : BreedRepository {
    override fun findAll(): List<String> {
        val request = Request(Method.GET, BREEDS_URL)
            .let { if (apiKey.isNullOrBlank()) it else it.header("x-api-key", apiKey) }

        val response = client(request)
        if (response.status != Status.OK) {
            throw BreedClientException()
        }

        return with(JSONArray(response.bodyString())) {
            (0 until length()).map { getJSONObject(it).getString("name").lowercase() }
        }
    }

    private companion object {
        const val BREEDS_URL = "https://api.thecatapi.com/v1/breeds"
    }
}
