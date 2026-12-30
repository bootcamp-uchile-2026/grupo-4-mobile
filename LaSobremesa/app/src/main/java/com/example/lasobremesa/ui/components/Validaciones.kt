//LaSpbremesa
// valida rut y password de usuario
//
package com.example.lasobremesa.ui.components

import kotlin.text.iterator

// validacion prefijjos celular
val prefijosTelefono = listOf("+569", "+562")
fun extraerPrefijoTelefono(telefono: String): String =
    prefijosTelefono.firstOrNull { telefono.startsWith(it)} ?: "+569"
fun extraerDigitosTelefono(telefono: String): String {
    val prefijo = prefijosTelefono.firstOrNull { telefono.startsWith(it) }
    val sinPrefijo = if (prefijo != null) telefono.removePrefix(prefijo) else telefono
    return sinPrefijo.filter { it.isDigit() }.take(8)
}
fun limpiarRut(rut: String): String {
    return rut
        .replace(".", "")
        .replace("-", "")
        .replace(" ", "")
        .uppercase()
}

fun formatearRutApi(rut: String): String {
    val limpio = limpiarRut(rut)
    if (limpio.length < 2) return limpio
    val cuerpo = limpio.dropLast(1)
    val dv = limpio.last()
    return "$cuerpo-$dv"
}

fun validarRut(rut: String): String? {
    val limpio = limpiarRut(rut)
    if (limpio.isEmpty()) return "Debes ingresar el RUT"
    if (limpio.length < 2) return "El RUT está incompleto"

    val cuerpo = limpio.dropLast(1)
    val dvIngresado = limpio.last()

    if (!cuerpo.all { it.isDigit() }) {
        return "El cuerpo del RUT solo debe contener números"
    }
    if (!dvIngresado.isDigit() && dvIngresado != 'K') {
        return "El dígito verificador debe ser un número o K"
    }

    var suma = 0
    var multiplicador = 2
    for (c in cuerpo.reversed()) {
        suma += c.digitToInt() * multiplicador
        multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
    }

    val resto = 11 - (suma % 11)
    val dvEsperado = when (resto) {
        11 -> '0'
        10 -> 'K'
        else -> resto.digitToChar()
    }

    return if (dvIngresado == dvEsperado) null else "El RUT no es válido"
}

fun validarPassword(password: String): String? {
   return when {
       password.length != 8 -> "La contraseña debe tener 8 caracteres"
       !password.any { it.isLetter() } -> "Debe incluir al menos una letra"
       !password.any { it.isDigit() } -> "Debe incluir al menos un número"
       !password.any { !it.isLetterOrDigit() } -> "Debe incluir al menos un carácter especial"
       else -> null
   }
}