package com.compiladores.practica1.compiler.lexer;

import com.compiladores.practica1.compiler.parser.sym;
import java_cup.runtime.Symbol;

%%

%class Lexer
%unicode
%cup
%line
%column
%public

%{
    private Symbol sym(int type) {
        return new Symbol(type, yyline + 1, yycolumn + 1);
    }
    private Symbol sym(int type, Object value) {
        return new Symbol(type, yyline + 1, yycolumn + 1, value);
    }
    public String getLexeme() { return yytext(); }
    public int getLine()      { return yyline + 1; }
    public int getColumn()    { return yycolumn + 1; }
%}

LineTerminator  = \r|\n|\r\n
WhiteSpace      = {LineTerminator} | [ \t\f]
Comment         = "#" [^\r\n]*
Digit           = [0-9]
Integer         = {Digit}+
Decimal         = {Digit}+ "." {Digit}+
Number          = {Decimal} | {Integer}
Letter          = [a-zA-Z_]
Identifier      = {Letter} ({Letter} | {Digit})*
StringLiteral   = \" [^\"\n\r]* \"
HexColor        = "H"[0-9A-Fa-f]{6}

%%

"INICIO"                { return sym(sym.INICIO); }
"VAR"                   { return sym(sym.VAR); }
"MOSTRAR"               { return sym(sym.MOSTRAR); }
"LEER"                  { return sym(sym.LEER); }
"ENTONCES"              { return sym(sym.ENTONCES); }
"HACER"                 { return sym(sym.HACER); }
"SI"                    { return sym(sym.SI); }
"MIENTRAS"              { return sym(sym.MIENTRAS); }
"FINSI"                 { return sym(sym.FIN_SI); }
"FINMIENTRAS"           { return sym(sym.FIN_MIENTRAS); }
"FIN"[ \t]+"SI"         { return sym(sym.FIN_SI); }
"FIN"[ \t]+"MIENTRAS"   { return sym(sym.FIN_MIENTRAS); }
"FIN"                   { return sym(sym.FIN); }

"%%%%"                  { return sym(sym.SEPARATOR); }

"%DEFAULT"              { return sym(sym.CONFIG_DEFAULT); }
"%COLOR_TEXTO_SI"       { return sym(sym.CONFIG_COLOR_TEXTO_SI); }
"%COLOR_SI"             { return sym(sym.CONFIG_COLOR_SI); }
"%FIGURA_SI"            { return sym(sym.CONFIG_FIGURA_SI); }
"%LETRA_SIZE_SI"        { return sym(sym.CONFIG_LETRA_SIZE_SI); }
"%LETRA_SI"             { return sym(sym.CONFIG_LETRA_SI); }
"%COLOR_TEXTO_MIENTRAS" { return sym(sym.CONFIG_COLOR_TEXTO_MIENTRAS); }
"%COLOR_MIENTRAS"       { return sym(sym.CONFIG_COLOR_MIENTRAS); }
"%FIGURA_MIENTRAS"      { return sym(sym.CONFIG_FIGURA_MIENTRAS); }
"%LETRA_SIZE_MIENTRAS"  { return sym(sym.CONFIG_LETRA_SIZE_MIENTRAS); }
"%LETRA_MIENTRAS"       { return sym(sym.CONFIG_LETRA_MIENTRAS); }
"%COLOR_TEXTO_BLOQUE"   { return sym(sym.CONFIG_COLOR_TEXTO_BLOQUE); }
"%COLOR_BLOQUE"         { return sym(sym.CONFIG_COLOR_BLOQUE); }
"%FIGURA_BLOQUE"        { return sym(sym.CONFIG_FIGURA_BLOQUE); }
"%LETRA_SIZE_BLOQUE"    { return sym(sym.CONFIG_LETRA_SIZE_BLOQUE); }
"%LETRA_BLOQUE"         { return sym(sym.CONFIG_LETRA_BLOQUE); }

"RECTANGULO_REDONDEADO" { return sym(sym.FIGURA, "RECTANGULO_REDONDEADO"); }
"PARALELOGRAMO"         { return sym(sym.FIGURA, "PARALELOGRAMO"); }
"RECTANGULO"            { return sym(sym.FIGURA, "RECTANGULO"); }
"ELIPSE"                { return sym(sym.FIGURA, "ELIPSE"); }
"CIRCULO"               { return sym(sym.FIGURA, "CIRCULO"); }
"ROMBO"                 { return sym(sym.FIGURA, "ROMBO"); }
"TIMES_NEW_ROMAN"       { return sym(sym.FUENTE, "TIMES_NEW_ROMAN"); }
"COMIC_SANS"            { return sym(sym.FUENTE, "COMIC_SANS"); }
"VERDANA"               { return sym(sym.FUENTE, "VERDANA"); }
"ARIAL"                 { return sym(sym.FUENTE, "ARIAL"); }

"+"     { return sym(sym.PLUS); }
"-"     { return sym(sym.MINUS); }
"*"     { return sym(sym.TIMES); }
"/"     { return sym(sym.DIVIDE); }
"=="    { return sym(sym.EQ); }
"!="    { return sym(sym.NEQ); }
">="    { return sym(sym.GEQ); }
"<="    { return sym(sym.LEQ); }
">"     { return sym(sym.GT); }
"<"     { return sym(sym.LT); }
"&&"    { return sym(sym.AND); }
"||"    { return sym(sym.OR); }
"!"     { return sym(sym.NOT); }
"="     { return sym(sym.ASSIGN); }
"("     { return sym(sym.LPAREN); }
")"     { return sym(sym.RPAREN); }
"|"     { return sym(sym.PIPE); }
","     { return sym(sym.COMMA); }

{Number}        { return sym(sym.NUMBER, Double.parseDouble(yytext())); }
{StringLiteral} { return sym(sym.STRING, yytext().substring(1, yytext().length()-1)); }
{HexColor}      { return sym(sym.HEX_COLOR, yytext()); }
{Identifier}    { return sym(sym.IDENTIFIER, yytext()); }

{Comment}       { /* ignore */ }
{WhiteSpace}+   { /* ignore */ }

[^]             {
    throw new LexerException(
        "Caracter no reconocido: '" + yytext() + "'",
        yyline + 1, yycolumn + 1, yytext()
    );
}
