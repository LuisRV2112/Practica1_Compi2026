package com.compiladores.practica1.compiler.reports

import com.compiladores.practica1.compiler.model.CompilerError
import com.compiladores.practica1.compiler.model.CompilerResult
import com.compiladores.practica1.compiler.model.ControlStructureReport
import com.compiladores.practica1.compiler.model.OperatorReport

object ReportGenerator {


    fun generateErrorReport(errors: List<CompilerError>): String = buildString {
        appendHeader("Reporte de Errores")
        append("""<h2 class="title-error">⚠ Errores (${errors.size})</h2>""")
        append("""<table><thead><tr>
            <th>Lexema</th><th>Línea</th><th>Columna</th><th>Tipo</th><th>Descripción</th>
            </tr></thead><tbody>""")
        errors.forEach { e ->
            val badge = when (e.type) {
                "Léxico"     -> "badge-lexico"
                "Sintáctico" -> "badge-sintactico"
                else         -> "badge-semantico"
            }
            append("""<tr>
                <td><code>${e.lexeme.ifEmpty { "-" }}</code></td>
                <td>${e.line}</td>
                <td>${e.column}</td>
                <td><span class="badge $badge">${e.type}</span></td>
                <td>${e.message}</td>
                </tr>""")
        }
        append("</tbody></table>")
        appendFooter()
    }

    fun generateOperatorReport(reports: List<OperatorReport>): String = buildString {
        appendHeader("Reporte de Operadores Matemáticos")
        append("""<h2 class="title-op">📊 Operadores Matemáticos (${reports.size})</h2>""")
        append("""<table><thead><tr>
            <th>Operador</th><th>Línea</th><th>Columna</th><th>Ocurrencia</th>
            </tr></thead><tbody>""")
        reports.forEach { r ->
            append("""<tr>
                <td>${r.operator}</td>
                <td>${r.line}</td>
                <td>${r.column}</td>
                <td><code>${r.occurrence}</code></td>
                </tr>""")
        }
        append("</tbody></table>")
        appendFooter()
    }


    fun generateControlReport(reports: List<ControlStructureReport>): String = buildString {
        appendHeader("Reporte de Estructuras de Control")
        append("""<h2 class="title-ctrl">🔁 Estructuras de Control (${reports.size})</h2>""")
        append("""<table><thead><tr>
            <th>Objeto</th><th>Línea</th><th>Condición</th>
            </tr></thead><tbody>""")
        reports.forEach { r ->
            val cls = if (r.type == "SI") "badge-si" else "badge-mientras"
            append("""<tr>
                <td><span class="badge $cls">${r.type}</span></td>
                <td>${r.line}</td>
                <td><code>${r.condition}</code></td>
                </tr>""")
        }
        append("</tbody></table>")
        appendFooter()
    }

    private fun StringBuilder.appendHeader(title: String) {
        append("""<!DOCTYPE html><html><head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <title>$title</title>
            <style>
              body{font-family:Arial,sans-serif;margin:12px;background:#fafafa;color:#212121}
              h1{font-size:1.1em;color:#333;margin-bottom:4px}
              h2{border-bottom:2px solid #1565c0;padding-bottom:4px;font-size:1em}
              .title-error{border-color:#d32f2f}
              .title-op{border-color:#2e7d32}
              .title-ctrl{border-color:#e65100}
              table{width:100%;border-collapse:collapse;margin-top:10px;font-size:0.88em}
              th{background:#1565c0;color:#fff;padding:7px 10px;text-align:left}
              td{padding:6px 10px;border-bottom:1px solid #e0e0e0;vertical-align:top}
              tr:nth-child(even) td{background:#f5f5f5}
              code{background:#eee;padding:1px 4px;border-radius:3px;font-size:0.9em}
              .badge{display:inline-block;padding:2px 7px;border-radius:10px;
                     font-size:0.8em;font-weight:600}
              .badge-lexico    {background:#fce4ec;color:#880e4f}
              .badge-sintactico{background:#fff9c4;color:#f57f17}
              .badge-semantico {background:#fbe9e7;color:#bf360c}
              .badge-si        {background:#e8f5e9;color:#2e7d32}
              .badge-mientras  {background:#e3f2fd;color:#1565c0}
            </style></head><body>
            <h1>OLC1 — $title</h1>""")
    }

    private fun StringBuilder.appendFooter() {
        append("</body></html>")
    }
}
