package com.codely.demo.shared

import java.time.LocalDate
import java.time.Period

object AgeCalculator {
    fun calculate(birthdate: LocalDate, now: LocalDate): Period = Period.between(birthdate, now)
}
