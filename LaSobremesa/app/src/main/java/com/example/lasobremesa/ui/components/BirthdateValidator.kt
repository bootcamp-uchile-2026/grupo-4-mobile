//LaSobremesa
// valida fecha nacimiento
//
package com.example.lasobremesa.ui.components

import java.time.DateTimeException
import java.time.LocalDate
import java.time.YearMonth

data class BirthDateValidationResult(
    val formattedDate: String? = null,
    val errorMessage: String? = null
)

fun validateBirthDateDigits(
    rawInput: String,
    minYear: Int = 1900
): BirthDateValidationResult {
    val digits = rawInput.filter { it.isDigit() }

    if (digits.isEmpty()) {
        return BirthDateValidationResult(
            errorMessage = "Ingresa tu fecha de nacimiento (AAAA-MM-DD)"
        )
    }
    if (digits.length < 8) {
        return BirthDateValidationResult(
            errorMessage = "Completa la fecha en formato AAAA-MM-DD (ej. 1995-04-18)"
        )
    }
    if (digits.length > 8) {
        return BirthDateValidationResult(
            errorMessage = "La fecha debe tener 8 dígitos (AAAA-MM-DD)"
        )
    }

    val yearStr = digits.substring(0, 4)
    val monthStr = digits.substring(4, 6)
    val dayStr = digits.substring(6, 8)

    val year = yearStr.toInt()
    val month = monthStr.toInt()
    val day = dayStr.toInt()
    val today = LocalDate.now()

    if (year < minYear) {
        return BirthDateValidationResult(
            errorMessage = "El año debe ser igual o mayor a $minYear"
        )
    }
    if (year > today.year) {
        return BirthDateValidationResult(
            errorMessage = "El año no puede ser mayor a ${today.year}"
        )
    }
    if (month !in 1..12) {
        return BirthDateValidationResult(
            errorMessage = "El mes debe estar entre 01 y 12"
        )
    }

    val maxDayInMonth = YearMonth.of(year, month).lengthOfMonth()
    if (day !in 1..maxDayInMonth) {
        return BirthDateValidationResult(
            errorMessage = "El día debe estar entre 01 y $maxDayInMonth para $monthStr-$yearStr"
        )
    }

    val date = try {
        LocalDate.of(year, month, day)
    } catch (_: DateTimeException) {
        return BirthDateValidationResult(
            errorMessage = "Fecha de nacimiento inválida"
        )
    }

    if (date.isAfter(today)) {
        return BirthDateValidationResult(
            errorMessage = "La fecha de nacimiento no puede ser futura"
        )
    }

    return BirthDateValidationResult(
        formattedDate = "$yearStr-$monthStr-$dayStr",
        errorMessage = null
    )
}