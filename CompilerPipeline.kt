package com.compiladores.practica1.compiler.compiler

import com.compiladores.practica1.compiler.ast.ProgramNode
import com.compiladores.practica1.compiler.lexer.LexerException
import com.compiladores.practica1.compiler.lexer.Lexer
import com.compiladores.practica1.compiler.model.CompilerError
import com.compiladores.practica1.compiler.model.CompilerResult
import com.compiladores.practica1.compiler.parser.Parser
import java.io.StringReader

class CompilerPipeline {

    fun compile(sourceCode: String): CompilerResult {
        val allErrors = mutableListOf<CompilerError>()

        val lexer  = Lexer(StringReader(sourceCode))
        val parser = Parser(lexer)

        val ast: ProgramNode? = try {
            parser.parse().value as? ProgramNode
        } catch (e: LexerException) {
            allErrors.add(CompilerError("Léxico", e.message ?: "Error léxico",
                e.line, e.column, e.lexeme))
            null
        } catch (e: Exception) {
            null
        }

        allErrors += parser.errors

        if (ast == null || allErrors.isNotEmpty()) {
            return CompilerResult(
                errors = allErrors,
                operatorReports = emptyList(),
                controlStructureReports = emptyList()
            )
        }

        val semantic = SemanticAnalyzer()
        ast.accept(semantic)
        allErrors += semantic.errors

        if (allErrors.isNotEmpty()) {
            return CompilerResult(
                errors = allErrors,
                operatorReports = semantic.operatorReports,
                controlStructureReports = semantic.controlStructureReports
            )
        }

        val interpreter = Interpreter(semantic.symbolTable)
        interpreter.execute(ast)
        allErrors += interpreter.errors

        return CompilerResult(
            errors = allErrors,
            operatorReports = semantic.operatorReports,
            controlStructureReports = semantic.controlStructureReports,
            output = interpreter.output
        )
    }
}
