package com.codely.demo.cat

import com.codely.demo.shared.Clock
import com.codely.demo.shared.Reader
import com.codely.demo.shared.Writer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking

class CatCreatorAsync(
    private val reader: Reader,
    private val writer: Writer,
    private val clock: Clock,
    private val repository: CatRepository,
    private val breedSearcher: BreedSearcher,
) {
    fun create(): Cat = runBlocking {
        val breedList = loadBreedsAsync()

        val id = Cat.Id.from(obtainInput("Please enter an id for your cat"))
        val name = Cat.Name.from(obtainInput("Please enter the name of your cat"))
        val origin = Cat.Origin.from(obtainInput("Please enter where your cat came from"))
        val vaccinated = Cat.Vaccinated.from(obtainInput("Is your cat vaccinated? (yes/no)"))
        val color = Cat.Color.from(obtainInput("What is the color of your cat?"))
        val birthDate = Cat.BirthDate.from(obtainInput("When did your cat birth <yyyy-MM-dd>?"))
        val breed = obtainBreed(breedList.await())

        Cat.from(
            id = id,
            name = name,
            origin = origin,
            birthDate = birthDate,
            color = color,
            vaccinated = vaccinated,
            createdAt = clock.now(),
            breed = breed,
        ).apply {
            repository.save(this)
        }.also {
            writer.write("Your cat has been successfully created $it")
        }
    }

    private fun CoroutineScope.loadBreedsAsync(): Deferred<List<String>> {
        writer.write("Loading breeds, we'll let you know when it's done")
        return async(Dispatchers.IO) {
            breedSearcher.search().map { it.value }
                .also { writer.write(">>>>>>All breeds loaded!<<<<<<") }
        }
    }

    private fun obtainBreed(breedList: List<String>): Cat.Breed {
        val breed = obtainInput("What is your cat breed? The supported options are: $breedList")
        if (breed.isNullOrBlank() || !breedList.contains(breed.lowercase())) {
            throw InvalidBreed(breed)
        }
        return Cat.Breed(breed)
    }

    private fun obtainInput(message: String) = writer.write(message).run { reader.read() }
}
