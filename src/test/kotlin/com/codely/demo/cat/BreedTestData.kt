package com.codely.demo.cat

import io.mockk.every
import io.mockk.mockk
import org.http4k.core.HttpHandler
import org.http4k.core.Response
import org.http4k.core.Status

internal const val EMPTY_BREEDS = "[]"

internal val BREEDS_RESPONSE = """
    [{
        "alt_names": "",
        "experimental": 0,
        "hairless": 0,
        "hypoallergenic": 0,
        "id": "abys",
        "life_span": "14 - 15",
        "name": "Abyssinian",
        "natural": 1,
        "origin": "Egypt",
        "rare": 0,
        "reference_image_id": null,
        "rex": 0,
        "short_legs": 0,
        "suppressed_tail": 0,
        "temperament": "Active, Energetic, Independent, Intelligent, Gentle",
        "weight_imperial": "7  -  10",
        "wikipedia_url": "https://en.wikipedia.org/wiki/Abyssinian_(cat)"
    }]
""".trimIndent()

internal fun searcherReturning(body: String, status: Status = Status.OK): BreedSearcher {
    val client = mockk<HttpHandler>()
    every { client(any()) } returns Response(status).body(body)
    return BreedSearcher(HttpBreedClient(client, apiKey = null))
}
