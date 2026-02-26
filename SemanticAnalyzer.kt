package com.compiladores.practica1.compiler.compiler

import com.compiladores.practica1.compiler.ast.*
import com.compiladores.practica1.compiler.model.CompilerError
import com.compiladores.practica1.compiler.model.ControlStructureReport
import com.compiladores.practica1.compiler.model.OperatorReport
import com.compiladores.practica1.compiler.symbols.SymbolTable

class SemanticAnalyzer : ASTVisitor {

    val errors = mutableListOf<CompilerError>()
    val operatorReports = mutableListOf<OperatorReport>()
    val controlStructureReports = mutableListOf<ControlStructureReport>()
    val symbolTable = SymbolTable()

    private var nestingDepth = 0


    override fun visit(node: ProgramNode) {
        node.algorithm.accept(this)
        node.config.accept(this)
    }

    override fun visit(node: AlgorithmNode) {
        node.statements.forEach { it.accept(this) }
    }

    override fun visit(node: ConfigSectionNode) {
        if (node.configs.isEmpty()) {
            errors.add(CompilerError("Semántico",
                "La sección de configuración debe tener al menos una instrucción",
                0, 0, ""))
        }
        node.configs.forEach { it.accept(this) }
    }

    override fun visit(node: ConfigNode) {
        node.value.accept(this)
    }


    override fun visit(node: VarDeclNode) {
        if (!symbolTable.declare(node.name, node.line, node.column)) {
            errors.add(CompilerError("Semántico",
                "Variable '${node.name}' ya fue declarada",
                node.line, node.column, node.name))
        }
        node.expr?.accept(this)
    }

    override fun visit(node: AssignNode) {
        if (!symbolTable.isDeclared(node.name)) {
            errors.add(CompilerError("Semántico",
                "Variable '${node.name}' no ha sido declarada",
                node.line, node.column, node.name))
        }
        node.expr.accept(this)
    }

    override fun visit(node: MostrarNode) {
        node.expr.accept(this)
    }

    override fun visit(node: LeerNode) {
        if (!symbolTable.isDeclared(node.name)) {
            errors.add(CompilerError("Semántico",
                "Variable '${node.name}' no ha sido declarada",
                node.line, node.column, node.name))
        }
    }

    override fun visit(node: SiNode) {
        if (nestingDepth > 0) {
            errors.add(CompilerError("Semántico",
                "No se permite anidar estructuras de control (SI dentro de otra estructura)",
                node.line, node.column, "SI"))
            return
        }
        val condText = exprToString(node.condition)
        controlStructureReports.add(ControlStructureReport("SI", node.line, condText))
        nestingDepth++
        node.condition.accept(this)
        node.body.forEach { it.accept(this) }
        nestingDepth--
    }

    override fun visit(node: MientrasNode) {
        if (nestingDepth > 0) {
            errors.add(CompilerError("Semántico",
                "No se permite anidar estructuras de control (MIENTRAS dentro de otra estructura)",
                node.line, node.column, "MIENTRAS"))
            return
        }
        val condText = exprToString(node.condition)
        controlStructureReports.add(ControlStructureReport("MIENTRAS", node.line, condText))
        nestingDepth++
        node.condition.accept(this)
        node.body.forEach { it.accept(this) }
        nestingDepth--
    }


    override fun visit(node: BinaryOpNode) {
        val opName = when (node.op) {
            "+" -> "Suma"
            "-" -> "Resta"
            "*" -> "Multiplicación"
            "/" -> "División"
            else -> null
        }
        if (opName != null) {
            val leftStr  = exprToString(node.left)
            val rightStr = exprToString(node.right)
            operatorReports.add(
                OperatorReport(opName, node.line, node.column,
                    "$leftStr ${node.op} $rightStr")
            )
        }
        node.left.accept(this)
        node.right.accept(this)
    }

    override fun visit(node: UnaryOpNode) {
        if (node.op == "-") {
            operatorReports.add(
                OperatorReport("Resta (unario)", node.line, node.column,
                    "-${exprToString(node.operand)}")
            )
        }
        node.operand.accept(this)
    }

    override fun visit(node: NumberNode)    { /* leaf */ }
    override fun visit(node: StringNode)    { /* leaf */ }
    override fun visit(node: ColorRGBNode)  {
        node.r.accept(this); node.g.accept(this); node.b.accept(this)
    }
    override fun visit(node: ColorHexNode)  { /* leaf */ }

    override fun visit(node: IdentifierNode) {
        if (!symbolTable.isDeclared(node.name)) {
            errors.add(CompilerError("Semántico",
                "Variable '${node.name}' no ha sido declarada",
                node.line, node.column, node.name))
        }
    }

    fun exprToString(expr: ExprNode): String = when (expr) {
        is BinaryOpNode   -> "${exprToString(expr.left)} ${expr.op} ${exprToString(expr.right)}"
        is UnaryOpNode    -> "${expr.op}${exprToString(expr.operand)}"
        is NumberNode     -> if (expr.value == expr.value.toLong().toDouble())
                                expr.value.toLong().toString() else expr.value.toString()
        is IdentifierNode -> expr.name
        is StringNode     -> "\"${expr.value}\""
        else              -> "?"
    }
}
