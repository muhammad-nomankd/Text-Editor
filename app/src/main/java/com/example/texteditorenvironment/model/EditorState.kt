package com.example.texteditorenvironment.model

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration

data class EditorState(
    val text: String,
    val offsetX: Float,
    val offsetY: Float,
    val fontSize: Float,
    val fontFamily: FontFamily,
    val fontWeight: FontWeight,
    val fontStyle: FontStyle,
    val textDecoration: TextDecoration?
)
