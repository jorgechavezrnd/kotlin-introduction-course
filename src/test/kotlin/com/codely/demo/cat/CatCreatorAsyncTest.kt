package com.codely.demo.cat

import com.codely.demo.shared.Clock
import com.codely.demo.shared.Reader
import com.codely.demo.shared.Writer
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import org.http4k.core.Status
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import kotlin.test.assertEquals

internal class CatCreatorAsyncTest {
    private val id = "92efe4c8-fab9-4cb0-82d9-5c75eeca2dc1"
    private val name = "Mandarina"
    private val origin = "Shelter"
    private val vaccinated = "yes"
    private val birthDate = "2019-01-01"
    private val color = "red"
    private val fixedDate = LocalDate.of(2021, 8, 31)
    private val breed = "Abyssinian"

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `should create a vaccinated cat loading breeds asynchronously`() {
        val reader = mockk<Reader>()
        val writer = mockk<Writer>(relaxed = true)
        val clock = mockk<Clock>()
        val repository = InMemoryCatRepository()
        every { clock.now() } returns fixedDate
        every { reader.read() } returns id andThen name andThen origin andThen vaccinated andThen color andThen birthDate andThen breed

        val creator = CatCreatorAsync(reader, writer, clock, repository, searcherReturning(BREEDS_RESPONSE))
        creator.create()

        val expectedCat = Cat.from(
            id = Cat.Id.from(id),
            name = Cat.Name.from(name),
            origin = Cat.Origin.from(origin),
            color = Cat.Color.from(color),
            birthDate = Cat.BirthDate.from(birthDate),
            vaccinated = Cat.Vaccinated(true),
            createdAt = fixedDate,
            breed = Cat.Breed(breed),
        )

        assertEquals(mapOf(expectedCat.id to expectedCat), repository.findAll())
        verify { writer.write(">>>>>>All breeds loaded!<<<<<<") }
    }

    @Test
    fun `should fail creating a cat with invalid breed`() {
        val reader = mockk<Reader>()
        val writer = mockk<Writer>(relaxed = true)
        val clock = mockk<Clock>()
        val repository = InMemoryCatRepository()
        every { clock.now() } returns fixedDate
        every { reader.read() } returns id andThen name andThen origin andThen vaccinated andThen color andThen birthDate andThen "Invalid Breed"

        val creator = CatCreatorAsync(reader, writer, clock, repository, searcherReturning(BREEDS_RESPONSE))
        assertThrows<InvalidBreed> { creator.create() }
    }

    @Test
    fun `should fail creating a cat with invalid name while breeds are loading`() {
        val reader = mockk<Reader>()
        val writer = mockk<Writer>(relaxed = true)
        val clock = mockk<Clock>()
        val repository = InMemoryCatRepository()
        every { reader.read() } returns id andThen ""

        val creator = CatCreatorAsync(reader, writer, clock, repository, searcherReturning(BREEDS_RESPONSE))
        assertThrows<InvalidName> { creator.create() }
    }

    @Test
    fun `should fail when breeds cannot be loaded`() {
        val reader = mockk<Reader>()
        val writer = mockk<Writer>(relaxed = true)
        val clock = mockk<Clock>()
        val repository = InMemoryCatRepository()
        every { clock.now() } returns fixedDate
        every { reader.read() } returns id andThen name andThen origin andThen vaccinated andThen color andThen birthDate andThen breed

        val creator = CatCreatorAsync(
            reader,
            writer,
            clock,
            repository,
            searcherReturning(EMPTY_BREEDS, Status.INTERNAL_SERVER_ERROR),
        )
        assertThrows<BreedClientException> { creator.create() }
    }
}
