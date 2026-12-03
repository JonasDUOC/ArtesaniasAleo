package com.example.artesaniasaleo

import com.example.artesaniasaleo.ui.utils.esCorreoValido
import com.example.artesaniasaleo.ui.utils.esRutValido
import com.example.artesaniasaleo.ui.utils.esStockValido
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

// Guía 15: prueba unitaria con Kotest (estilo StringSpec: cada prueba es un texto + un bloque).
// Validaciones.kt son funciones puras: no necesitan Android, base de datos ni red,
// así que se prueban directo, sin simular nada. Se ejecutan en el computador (src/test).
class ValidacionesTest : StringSpec({

    "un correo con formato correcto es válido" {
        esCorreoValido("ana@mail.com") shouldBe true
        esCorreoValido("  ana@mail.com  ") shouldBe true // se ignoran los espacios de los extremos
    }

    "un correo sin arroba o sin dominio no es válido" {
        esCorreoValido("anamail.com") shouldBe false
        esCorreoValido("ana@mail") shouldBe false
        esCorreoValido("") shouldBe false
    }

    "un RUT con dígito verificador correcto es válido" {
        esRutValido("12.345.678-5") shouldBe true
        esRutValido("18.765.432-7") shouldBe true
    }

    "un RUT con dígito verificador incorrecto no es válido" {
        esRutValido("12.345.678-9") shouldBe false
    }

    "un RUT sin puntos ni guion no es válido" {
        esRutValido("123456785") shouldBe false
    }

    "el stock acepta enteros desde cero" {
        esStockValido("0") shouldBe true
        esStockValido("15") shouldBe true
    }

    "el stock rechaza negativos, decimales y texto" {
        esStockValido("-1") shouldBe false
        esStockValido("2.5") shouldBe false
        esStockValido("abc") shouldBe false
    }
})
