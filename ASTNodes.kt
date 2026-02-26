package com.compiladores.practica1.compiler.ast


abstract class ASTNode(val line: Int, val column: Int) {
    abstract fun accept(visitor: ASTVisitor)
}

abstract class ExprNode(line: Int, column: Int) : ASTNode(line, column)
abstract class StatementNode(line: Int, column: Int) : ASTNode(line, column)


class ProgramNode(
    val algorithm: AlgorithmNode,
    val config: ConfigSectionNode
) : ASTNode(0, 0) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class AlgorithmNode(
    val statements: List<StatementNode>
) : ASTNode(0, 0) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class ConfigSectionNode(
    val configs: List<ConfigNode>
) : ASTNode(0, 0) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class ConfigNode(
    val key: String,
    val value: ASTNode,
    line: Int,
    column: Int
) : ASTNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class VarDeclNode(
    val name: String,
    val expr: ExprNode?,   // null when no initializer
    line: Int,
    column: Int
) : StatementNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class AssignNode(
    val name: String,
    val expr: ExprNode,
    line: Int,
    column: Int
) : StatementNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class MostrarNode(
    val expr: ExprNode,
    line: Int,
    column: Int
) : StatementNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class LeerNode(
    val name: String,
    line: Int,
    column: Int
) : StatementNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class SiNode(
    val condition: ExprNode,
    val body: List<StatementNode>,
    line: Int,
    column: Int
) : StatementNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class MientrasNode(
    val condition: ExprNode,
    val body: List<StatementNode>,
    line: Int,
    column: Int
) : StatementNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class BinaryOpNode(
    val op: String,
    val left: ExprNode,
    val right: ExprNode,
    line: Int,
    column: Int
) : ExprNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class UnaryOpNode(
    val op: String,
    val operand: ExprNode,
    line: Int,
    column: Int
) : ExprNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class NumberNode(
    val value: Double,
    line: Int,
    column: Int
) : ExprNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class StringNode(
    val value: String,
    line: Int,
    column: Int
) : ExprNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class IdentifierNode(
    val name: String,
    line: Int,
    column: Int
) : ExprNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class ColorRGBNode(
    val r: ExprNode,
    val g: ExprNode,
    val b: ExprNode,
    line: Int,
    column: Int
) : ExprNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}

class ColorHexNode(
    val hex: String,   // includes leading H, e.g. "HFF0012"
    line: Int,
    column: Int
) : ExprNode(line, column) {
    override fun accept(visitor: ASTVisitor) = visitor.visit(this)
}
