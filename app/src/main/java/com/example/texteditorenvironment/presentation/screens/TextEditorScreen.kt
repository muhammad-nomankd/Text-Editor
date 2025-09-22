package com.example.texteditorenvironment.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.texteditorenvironment.R
import com.example.texteditorenvironment.model.EditorState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorScreen(paddingValues: PaddingValues) {
    var editText by rememberSaveable { mutableStateOf("Noman") }
    var offsetX by remember { mutableFloatStateOf(50f) }
    var offsetY by remember { mutableFloatStateOf(50f) }
    var fontSize by remember { mutableFloatStateOf(24f) }
    var selectedFontFamily by remember { mutableStateOf(FontFamily.Default) }
    var fontWeight by remember { mutableStateOf(FontWeight.Normal) }
    var fontStyle by remember { mutableStateOf(FontStyle.Normal) }
    var textDecoration by remember { mutableStateOf<TextDecoration?>(null) }
    var isBold by remember { mutableStateOf(false) }
    var isItalic by remember { mutableStateOf(false) }
    var isUnderlined by remember { mutableStateOf(false) }
    var isStrikethrough by remember { mutableStateOf(false) }
    var undoStack by remember { mutableStateOf(listOf<EditorState>()) }
    var redoStack by remember { mutableStateOf(listOf<EditorState>()) }
    var showAddTextButton by remember { mutableStateOf(editText.isEmpty()) }

    val cardSize = 400.dp
    val cardSizePx = with(LocalDensity.current) { cardSize.toPx() }
    var textWidth by remember { mutableIntStateOf(0) }
    var textHeight by remember { mutableIntStateOf(0) }

    val fontOptions = listOf(
        "Default" to FontFamily.Default,
        "Serif" to FontFamily.Serif,
        "Sans Serif" to FontFamily.SansSerif,
        "Monospace" to FontFamily.Monospace,
        "Cursive" to FontFamily.Cursive,
    )

    var showFontDropdown by remember { mutableStateOf(false) }

    fun saveCurrentState() {
        val currentState = EditorState(
            editText,
            offsetX,
            offsetY,
            fontSize,
            selectedFontFamily,
            fontWeight,
            fontStyle,
            textDecoration
        )
        undoStack = undoStack + currentState
        redoStack = emptyList()
        if (undoStack.size > 20) {
            undoStack = undoStack.drop(1)
        }
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val currentState = EditorState(
                editText,
                offsetX,
                offsetY,
                fontSize,
                selectedFontFamily,
                fontWeight,
                fontStyle,
                textDecoration
            )
            redoStack = listOf(currentState) + redoStack

            val previousState = undoStack.last()
            undoStack = undoStack.dropLast(1)

            editText = previousState.text
            offsetX = previousState.offsetX
            offsetY = previousState.offsetY
            fontSize = previousState.fontSize
            fontWeight = previousState.fontWeight
            fontStyle = previousState.fontStyle
            textDecoration = previousState.textDecoration

            isBold = fontWeight == FontWeight.Bold
            isItalic = fontStyle == FontStyle.Italic
            isUnderlined = textDecoration == TextDecoration.Underline
            isStrikethrough = textDecoration == TextDecoration.LineThrough
            showAddTextButton = editText.isEmpty()
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val currentState = EditorState(
                editText,
                offsetX,
                offsetY,
                fontSize,
                selectedFontFamily,
                fontWeight,
                fontStyle,
                textDecoration
            )
            undoStack = undoStack + currentState

            val nextState = redoStack.first()
            redoStack = redoStack.drop(1)

            editText = nextState.text
            offsetX = nextState.offsetX
            offsetY = nextState.offsetY
            fontSize = nextState.fontSize
            fontWeight = nextState.fontWeight
            fontStyle = nextState.fontStyle
            textDecoration = nextState.textDecoration

            isBold = fontWeight == FontWeight.Bold
            isItalic = fontStyle == FontStyle.Italic
            isUnderlined = textDecoration == TextDecoration.Underline
            isStrikethrough = textDecoration == TextDecoration.LineThrough
            showAddTextButton = editText.isEmpty()
        }
    }

    fun toggleBold() {
        saveCurrentState()
        isBold = !isBold
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
    }

    fun toggleItalic() {
        saveCurrentState()
        isItalic = !isItalic
        fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal
    }

    fun toggleUnderline() {
        saveCurrentState()
        isUnderlined = !isUnderlined
        textDecoration = when {
            isUnderlined && isStrikethrough -> TextDecoration.combine(
                listOf(
                    TextDecoration.Underline, TextDecoration.LineThrough
                )
            )

            isUnderlined -> TextDecoration.Underline
            isStrikethrough -> TextDecoration.LineThrough
            else -> null
        }
    }

    fun toggleStrikethrough() {
        saveCurrentState()
        isStrikethrough = !isStrikethrough
        textDecoration = when {
            isUnderlined && isStrikethrough -> TextDecoration.combine(
                listOf(
                    TextDecoration.Underline, TextDecoration.LineThrough
                )
            )

            isStrikethrough -> TextDecoration.LineThrough
            isUnderlined -> TextDecoration.Underline
            else -> null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(enabled = undoStack.isNotEmpty()) { undo() }
                    .padding(8.dp)) {
                Image(
                    painterResource(R.drawable.undo),
                    contentDescription = "undo",
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(if (undoStack.isNotEmpty()) Color.Blue else Color.Gray)
                )
                Text(
                    "undo",
                    color = if (undoStack.isNotEmpty()) Color.Black else Color.Gray,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.width(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(enabled = redoStack.isNotEmpty()) { redo() }
                    .padding(8.dp)) {
                Image(
                    painterResource(R.drawable.redu),
                    contentDescription = "redo",
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(if (redoStack.isNotEmpty()) Color.Blue else Color.Gray)
                )
                Text(
                    "redo",
                    color = if (redoStack.isNotEmpty()) Color.Black else Color.Gray,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp
                )
            }
        }

        Card(
            modifier = Modifier
                .size(cardSize)
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRect(
                        color = Color.Transparent,
                        size = size,
                        topLeft = Offset.Zero     // here i want to show the surface color of the card
                    )
                }

                BasicTextField(
                    value = editText, onValueChange = { newText ->
                    if (newText != editText) {
                        saveCurrentState()
                        editText = newText
                        showAddTextButton = newText.isEmpty()
                    }
                }, singleLine = false, textStyle = TextStyle(
                    color = Color.Black,
                    fontSize = fontSize.sp,
                    fontFamily = selectedFontFamily,
                    fontWeight = fontWeight,
                    fontStyle = fontStyle,
                    textDecoration = textDecoration,
                    textAlign = TextAlign.Start
                ), modifier = Modifier
                        .onSizeChanged { size ->
                            textWidth = size.width
                            textHeight = size.height
                        }
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { saveCurrentState() }) { change, dragAmount ->
                                change.consume()
                                val newX = offsetX + dragAmount.x
                                val newY = offsetY + dragAmount.y
                                val maxX = cardSizePx - textWidth - 16f
                                val maxY = cardSizePx - textHeight - 16f
                                offsetX = newX.coerceIn(8f, maxX.coerceAtLeast(8f))
                                offsetY = newY.coerceIn(8f, maxY.coerceAtLeast(8f))
                            }
                        })

            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    color = Color.LightGray.copy(0.5f), shape = RoundedCornerShape(8.dp)
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,

            ) {

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 8.dp,
                    focusedElevation = 8.dp
                ),
                modifier = Modifier.padding(4.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = showFontDropdown,
                    onExpandedChange = { showFontDropdown = !showFontDropdown },
                    modifier = Modifier.width(110.dp)
                ) {
                    TextField(
                        value = fontOptions.find { it.second == selectedFontFamily }?.first ?: "Font",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showFontDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .heightIn(min = 36.dp, max = 48.dp), // 👈 reduce min height
                        textStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        singleLine = true // 👈 prevents vertical stretching
                    )

                    ExposedDropdownMenu(
                        expanded = showFontDropdown,
                        onDismissRequest = { showFontDropdown = false }
                    ) {
                        fontOptions.forEach { (name, family) ->
                            DropdownMenuItem(
                                text = { Text(name, fontFamily = family, fontSize = 12.sp) },
                                onClick = {
                                    saveCurrentState()
                                    selectedFontFamily = family
                                    showFontDropdown = false
                                }
                            )
                        }
                    }
                }
            }


            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp, pressedElevation = 8.dp, focusedElevation = 8.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (fontSize > 8f) {
                                saveCurrentState()
                                fontSize -= 2f
                            }
                        }, modifier = Modifier.size(32.dp)
                    ) {
                        Image(painterResource(R.drawable.minus), contentDescription = "Decrease")
                    }
                    Text("${fontSize.toInt()}", style = MaterialTheme.typography.labelMedium)
                    IconButton(
                        onClick = {
                            if (fontSize < 48f) {
                                saveCurrentState()
                                fontSize += 2f
                            }
                        }, modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Add,
                            contentDescription = "Increase",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp, pressedElevation = 8.dp, focusedElevation = 8.dp
                ),
                modifier = Modifier.padding(start = 0.dp, end = 8.dp)
            ) {

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(4.dp)
                ) {
                    FormatButton(R.drawable.bold, "Bold", isBold) { toggleBold() }
                    FormatButton(R.drawable.italic, "Italic", isItalic) { toggleItalic() }
                    FormatButton(
                        R.drawable.underline, "Underline", isUnderlined
                    ) { toggleUnderline() }
                    FormatButton(
                        R.drawable.strikethrough, "Strikethrough", isStrikethrough
                    ) { toggleStrikethrough() }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (showAddTextButton) {
            Button(
                onClick = {
                    saveCurrentState()
                    editText = "New Text"
                    showAddTextButton = false
                }, colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent, contentColor = Color.Gray
                ), modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Icon(
                    Icons.Outlined.Add, contentDescription = "Add", modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("Add text", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun FormatButton(
    icon: Int, contentDescription: String, isSelected: Boolean, onClick: () -> Unit
) {
    IconButton(
        onClick = onClick, modifier = Modifier.size(32.dp)
    ) {
        Image(
            painterResource(icon),
            contentDescription,
            modifier = Modifier.size(16.dp),
            colorFilter = ColorFilter.tint(if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray)
        )
    }
}