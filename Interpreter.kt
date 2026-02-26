package com.compiladores.practica1.compiler.compiler

import com.compiladores.practica1.compiler.ast.*
import com.compiladores.practica1.compiler.model.CompilerError
import com.compiladores.practica1.compiler.symbols.SymbolTable
import kotlin.math.floor
import kotlin.math.ceil

class Interpreter(
    private val symbolTable: SymbolTable
) : ASTVisitor {

    val output = StringBuilder()
    val errors = mutableListOf<CompilerError>()

    private var lastValue: Double = 0.0
    private var lastString: String = ""
    private var lastIsString: Boolean = false

    fun execute(program: ProgramNode) {
        program.algorithm.accept(this)
    }

    override fun visit(node: ProgramNode)      { node.algorithm.accept(this) }
    override fun visit(node: AlgorithmNode)    { node.statements.forEach { it.accept(this) } }
    override fun visit(node: ConfigSectionNode){ /* not executed */ }
    override fun visit(node: ConfigNode)       { /* not executed */ }

    override fun visit(node: VarDeclNode) {
        if (node.expr != null) {
            node.expr.accept(this)
            symbolTable.assign(node.name, lastValue)
        }
    }

    override fun visit(node: AssignNode) {
        node.expr.accept(this)
        if (!symbolTable.assign(node.name, lastValue)) {
            errors.add(CompilerError("Ejecución",
                "Variable '${node.name}' no declarada", node.line, node.column, node.name))
        }
    }

    override fun visit(node: MostrarNode) {
        node.expr.accept(this)
        val text = if (lastIsString) lastString else formatNumber(lastValue)
        output.appendLine(text)
    }

    override fun visit(node: LeerNode) {
        symbolTable.assign(node.name, 0.0)
        output.appendLine("[LEER] ${node.name} = 0 (valor por defecto)")
    }

    override fun visit(node: SiNode) {
        node.condition.accept(this)
        if (lastValue != 0.0) {
            node.body.forEach { it.accept(this) }
        }
    }

    override fun visit(node: MientrasNode) {
        var iterations = 0
        while (true) {
            node.condition.accept(this)
            if (lastValue == 0.0) break
            if (++iterations > 10_000) {
                errors.add(CompilerError("Ejecución",
                    "Posible ciclo infinito (>10,000 iteraciones)",
                    node.line, node.column, "MIENTRAS"))
                break
            }
            node.body.forEach { it.accept(this) }
        }
    }

    override fun visit(node: BinaryOpNode) {
        node.left.accept(this)
        val lv = lastValue
        node.right.accept(this)
        val rv = lastValue
        lastIsString = false
        lastValue = when (node.op) {
            "+"  -> lv + rv
            "-"  -> lv - rv
            "*"  -> lv * rv
            "/"  -> if (rv == 0.0) {
                errors.add(CompilerError("Ejecución", "División por cero",
                    node.line, node.column, "/"))
                0.0
            } else lv / rv
            "==" -> if (lv == rv) 1.0 else 0.0
            "!=" -> if (lv != rv) 1.0 else 0.0
            ">"  -> if (lv > rv) 1.0 else 0.0
            "<"  -> if (lv < rv) 1.0 else 0.0
            ">=" -> if (lv >= rv) 1.0 else 0.0
            "<=" -> if (lv <= rv) 1.0 else 0.0
            "&&" -> if (lv != 0.0 && rv != 0.0) 1.0 else 0.0
            "||" -> if (lv != 0.0 || rv != 0.0) 1.0 else 0.0
            else -> 0.0
        }
    }

    override fun visit(node: UnaryOpNode) {
        node.operand.accept(this)
        lastIsString = false
        lastValue = when (node.op) {
            "-"  -> -lastValue
            "!"  -> if (lastValue == 0.0) 1.0 else 0.0
            else -> lastValue
        }
    }

    override fun visit(node: NumberNode) {
        lastValue = node.value
        lastIsString = false
    }

    override fun visit(node: StringNode) {
        lastString = node.value
        lastIsString = true
    }

    override fun visit(node: IdentifierNode) {
        try {
            lastValue = symbolTable.getValue(node.name)
            lastIsString = false
        } catch (e: Exception) {
            errors.add(CompilerError("Ejecución",
                e.message ?: "Error al obtener variable",
                node.line, node.column, node.name))
            lastValue = 0.0
        }
    }

    override fun visit(node: ColorRGBNode) {
        node.r.accept(this); val r = truncate(lastValue).toInt()
        node.g.accept(this); val g = truncate(lastValue).toInt()
        node.b.accept(this); val b = truncate(lastValue).toInt()
        lastValue = 0.0; lastIsString = false
    }

    override fun visit(node: ColorHexNode) {
        lastValue = 0.0; lastIsString = false
    }

    private fun formatNumber(d: Double): String {
        val t = truncate(d)
        return if (t == d) t.toLong().toString() else d.toString()
    }

    private fun truncate(d: Double): Double =
        if (d >= 0) floor(d) else ceil(d)
}
