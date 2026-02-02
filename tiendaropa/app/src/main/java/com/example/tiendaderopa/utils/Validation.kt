package com.example.tiendaderopa.utils

object Validation {
    
    fun isValidRut(rut: String): Boolean {
        // Basic RUT validation for Chilean RUT format (XXXXXXXX-X)
        val rutPattern = Regex("^[0-9]{7,8}-[0-9Kk]$")
        if (!rutPattern.matches(rut)) {
            return false
        }
        
        val parts = rut.split("-")
        val number = parts[0]
        val verifier = parts[1].uppercase()
        
        return calculateVerifier(number) == verifier
    }
    
    private fun calculateVerifier(rut: String): String {
        var sum = 0
        var multiplier = 2
        
        for (i in rut.length - 1 downTo 0) {
            sum += rut[i].toString().toInt() * multiplier
            multiplier = if (multiplier == 7) 2 else multiplier + 1
        }
        
        val remainder = 11 - (sum % 11)
        return when (remainder) {
            11 -> "0"
            10 -> "K"
            else -> remainder.toString()
        }
    }
}
