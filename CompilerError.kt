package com.compiladores.practica1.compiler.model


data class CompilerError(
    val type: String,
    val message: String,
    val line: Int,
    val column: Int,
    val lexeme: String = ""
) {
    override fun toString(): String =
        "[$type] '$lexeme' Línea $line, Columna $column: $message"
}
