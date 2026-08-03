package com.quickbox.ui.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

object SyntaxHighlighter {
    private val keywords = listOf(
        "val", "var", "fun", "class", "interface", "object", "return", "if", "else", "for", "while", "when", 
        "true", "false", "null", "is", "as", "in", "import", "package", "public", "private", "protected", "internal",
        "override", "suspend", "data", "sealed", "enum", "typealias", "const", "lateinit", "inline", "reified"
    )

    fun highlight(code: String, isDark: Boolean): AnnotatedString {
        val kwColor = if (isDark) Color(0xFFCC7832) else Color(0xFF0033B3)
        val strColor = if (isDark) Color(0xFF6A8759) else Color(0xFF067D17)
        val comColor = if (isDark) Color(0xFF808080) else Color(0xFF8C8C8C)
        
        return buildAnnotatedString {
            append(code)
            
            Regex("\"[^\"]*\"").findAll(code).forEach { match ->
                addStyle(SpanStyle(color = strColor), match.range.first, match.range.last + 1)
            }
            
            Regex("//.*").findAll(code).forEach { match ->
                addStyle(SpanStyle(color = comColor), match.range.first, match.range.last + 1)
            }
            
            val kwRegex = Regex("\\b(${keywords.joinToString("|")})\\b")
            kwRegex.findAll(code).forEach { match ->
                addStyle(SpanStyle(color = kwColor, fontWeight = FontWeight.Bold), match.range.first, match.range.last + 1)
            }
        }
    }
}

class SyntaxVisualTransformation(private val isDark: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(
            SyntaxHighlighter.highlight(text.text, isDark),
            OffsetMapping.Identity
        )
    }
}
