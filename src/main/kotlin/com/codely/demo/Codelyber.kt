package com.codely.demo

import java.time.LocalDate
import java.time.Period

fun main() {
    println("Please enter your birthday with the format <yyyy-MM-dd>")
    supportNullableString(readln()).takeUnless {
        it.isNullOrEmpty() || it.isBlank()
    }?.let { line ->
        val input = LocalDate.parse(line).also {
            println("You wrote $it")
        }
        with(Period.between(input, LocalDate.now())) {
            println("The difference between the date you wrote and today is ${this.years}")
        }
    }
}

fun supportNullableString(line: String?) = line
