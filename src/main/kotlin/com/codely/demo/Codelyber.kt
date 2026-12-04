package com.codely.demo

import java.time.LocalDate
import java.time.Period
import kotlin.system.exitProcess

fun main() {
    println("Please enter your birthday with the format <yyyy-MM-dd>")
    supportNullableString(readln()).takeIf {
        !it.isNullOrEmpty() && it.isNotBlank()
    }?.let {
        LocalDate.parse(it)
    }.apply {
        if (this == null) {
            println("The date is not valid")
            exitProcess(1)
        }
    }?.also {
        println("You wrote $it")
    }?.run {
        calculateDifference()
    }
}

fun supportNullableString(line: String?) = line

private fun LocalDate.calculateDifference() = with(Period.between(this, LocalDate.now())) {
    when {
        years > 0 -> println("The difference between the date you wrote and today is $years years")
        months > 0 -> println("The difference between the date you wrote and today is $months months")
        days > 0 -> println("The difference between the date you wrote and today is $days days")
    }
}
