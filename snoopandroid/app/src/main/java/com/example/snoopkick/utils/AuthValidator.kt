package com.example.snoopkick.utils

object AuthValidator {
    private val usernameSymbols = setOf('_', '.', '-')
    private val passwordSymbols = setOf('!', '.', '-', '_')

    fun validateUsername(username: String): List<String> = buildList {
        if (username.isEmpty() || username[0] !in 'A'..'Z') {
            add("Username harus diawali huruf kapital A-Z.")
        }
        if (username.none { it in usernameSymbols }) {
            add("Username harus mengandung minimal satu simbol: _, . atau -.")
        }
        if (username.any { !it.isAsciiLetterOrDigit() && it !in usernameSymbols }) {
            add("Username hanya boleh memakai huruf ASCII, angka, dan simbol _, . atau - tanpa spasi.")
        }
    }

    fun validatePassword(password: String): List<String> = buildList {
        if (password.length < 6) {
            add("Password harus memiliki panjang minimal 6 karakter.")
        }
        if (password.isEmpty() || password[0] !in 'A'..'Z') {
            add("Password harus diawali huruf kapital A-Z.")
        }
        if (password.length < 2 || password.takeLast(2).any { it !in '0'..'9' }) {
            add("Password harus diakhiri minimal 2 angka.")
        }
        if (password.none { it in passwordSymbols }) {
            add("Password harus mengandung minimal satu simbol: !, ., - atau _.")
        }
        if (password.any { !it.isAsciiLetterOrDigit() && it !in passwordSymbols }) {
            add("Password hanya boleh memakai huruf ASCII, angka, dan simbol !, ., - atau _.")
        }
    }

    private fun Char.isAsciiLetterOrDigit(): Boolean =
        this in 'A'..'Z' || this in 'a'..'z' || this in '0'..'9'
}
