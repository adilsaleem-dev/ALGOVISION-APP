package com.algovision.app.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.algovision.app.presentation.theme.AccentCyan
import com.algovision.app.presentation.theme.AccentPurple
import com.algovision.app.presentation.theme.BgPrimary
import com.algovision.app.presentation.theme.BgSecondary
import com.algovision.app.presentation.theme.BorderSubtle
import com.algovision.app.presentation.theme.CodeActiveLineBg
import com.algovision.app.presentation.theme.CodeTextStyle
import com.algovision.app.presentation.theme.SurfaceCard
import com.algovision.app.presentation.theme.SyntaxComment
import com.algovision.app.presentation.theme.SyntaxKeyword
import com.algovision.app.presentation.theme.SyntaxNumber
import com.algovision.app.presentation.theme.SyntaxString
import com.algovision.app.presentation.theme.SyntaxType
import com.algovision.app.presentation.theme.TextMuted
import com.algovision.app.presentation.theme.TextPrimary
import com.algovision.app.presentation.theme.TextSecondary

@Composable
fun CodePanel(
    codeLines: List<String>,
    activeLine: Int,
    showLineNumbers: Boolean = true,
    modifier: Modifier = Modifier
) {
    var showEngineInfo by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = BgSecondary,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceCard)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "C++ Source",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Instrumented",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentCyan
                    )
                }
                IconButton(
                    onClick = { showEngineInfo = true },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "About C++ Execution",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgPrimary)
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                codeLines.forEachIndexed { index, rawLine ->
                    val lineNumber = index + 1
                    val isActive = lineNumber == activeLine
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isActive) CodeActiveLineBg else BgPrimary)
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showLineNumbers) {
                            Text(
                                text = lineNumber.toString().padStart(2, ' '),
                                style = CodeTextStyle,
                                color = if (isActive) AccentPurple else TextMuted,
                                modifier = Modifier.width(28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = highlightCpp(rawLine),
                            style = CodeTextStyle.copy(
                                fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
                            )
                        )
                    }
                }
            }
        }
    }

    if (showEngineInfo) {
        AlertDialog(
            onDismissRequest = { showEngineInfo = false },
            containerColor = SurfaceCard,
            title = { Text("C++ Code & Execution Engine", color = TextPrimary) },
            text = {
                Text(
                    "AlgoVision displays predefined C++ implementations whose line markers are synchronized with the offline Kotlin execution engine.\n\n" +
                        "Arbitrary user-written C++ compilation is not performed on-device; supporting custom C++ code would require integrating a C++ parser/compiler.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showEngineInfo = false }) {
                    Text("Got it", color = AccentPurple)
                }
            }
        )
    }
}

private val cppKeywords = setOf(
    "void", "int", "bool", "return", "if", "else", "for", "while",
    "new", "delete", "nullptr", "true", "false", "const", "auto", "break"
)

private val cppTypes = setOf(
    "Node", "vector", "queue", "stack", "AVLNode", "TreeNode"
)

private fun highlightCpp(line: String): AnnotatedString {
    val commentIdx = line.indexOf("//")
    val codePart = if (commentIdx >= 0) line.substring(0, commentIdx) else line
    val commentPart = if (commentIdx >= 0) line.substring(commentIdx) else ""

    return buildAnnotatedString {
        var i = 0
        while (i < codePart.length) {
            val ch = codePart[i]
            when {
                ch == '"' -> {
                    val end = codePart.indexOf('"', i + 1).let { if (it == -1) codePart.length else it + 1 }
                    withStyle(SpanStyle(color = SyntaxString)) { append(codePart.substring(i, end)) }
                    i = end
                }
                ch.isLetter() || ch == '_' -> {
                    var end = i
                    while (end < codePart.length && (codePart[end].isLetterOrDigit() || codePart[end] == '_')) end++
                    val token = codePart.substring(i, end)
                    val color = when {
                        token in cppKeywords -> SyntaxKeyword
                        token in cppTypes -> SyntaxType
                        else -> TextPrimary
                    }
                    withStyle(SpanStyle(color = color)) { append(token) }
                    i = end
                }
                ch.isDigit() -> {
                    var end = i
                    while (end < codePart.length && codePart[end].isDigit()) end++
                    withStyle(SpanStyle(color = SyntaxNumber)) { append(codePart.substring(i, end)) }
                    i = end
                }
                else -> {
                    withStyle(SpanStyle(color = TextSecondary)) { append(ch) }
                    i++
                }
            }
        }
        if (commentPart.isNotEmpty()) {
            withStyle(SpanStyle(color = SyntaxComment)) { append(commentPart) }
        }
    }
}
