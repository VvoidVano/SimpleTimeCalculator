package com.yjy.simpletimecal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yjy.simpletimecal.ui.theme.SimpleTimeCalTheme

data class CalcTheme(
    val name: String,
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color,
    val error: Color,
    val onPrimary: Color = Color.White,
    val onSecondary: Color = Color.Black,
    val onSurface: Color = Color.Black
)

val Themes = listOf(
    CalcTheme(
        name = "Blue",
        primary = Color(0xFF2196F3),
        secondary = Color(0xFFBBDEFB),
        background = Color(0xFFF5F5F5),
        surface = Color.White,
        error = Color(0xFFF44336)
    ),
    CalcTheme(
        name = "Forest",
        primary = Color(0xFF4CAF50),
        secondary = Color(0xFFC8E6C9),
        background = Color(0xFFF1F8E9),
        surface = Color.White,
        error = Color(0xFFFF9800)
    ),
    CalcTheme(
        name = "Midnight",
        primary = Color(0xFF673AB7),
        secondary = Color(0xFFD1C4E9),
        background = Color(0xFF121212),
        surface = Color(0xFF1E1E1E),
        error = Color(0xFFCF6679),
        onPrimary = Color.White,
        onSecondary = Color.Black,
        onSurface = Color.White
    ),
    CalcTheme(
        name = "Sunset",
        primary = Color(0xFFFF5722),
        secondary = Color(0xFFFFCCBC),
        background = Color(0xFFFFF3E0),
        surface = Color.White,
        error = Color(0xFFD32F2F)
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimpleTimeCalTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TimeCalculatorApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun TimeCalculatorApp(modifier: Modifier = Modifier) {
    var currentTheme by remember { mutableStateOf(Themes[0]) }
    var storedMinutes by remember { mutableLongStateOf(0L) }
    var currentInput by remember { mutableStateOf("") }
    var expression by remember { mutableStateOf("") }
    var pendingOperation by remember { mutableStateOf<String?>(null) }
    var displayText by remember { mutableStateOf("0:00") }

    fun updateDisplay() {
        val inputMins = TimeCalculatorLogic.parseInputToMinutes(currentInput)
        val resultMins = if (pendingOperation != null) {
            TimeCalculatorLogic.calculate(storedMinutes, inputMins, pendingOperation)
        } else {
            inputMins
        }
        displayText = TimeCalculatorLogic.formatMinutes(resultMins)
    }

    fun handleInput(input: String) {
        when (input) {
            in "0".."9", "00" -> {
                if (currentInput.length < 6) {
                    currentInput += input
                    expression += input
                    updateDisplay()
                }
            }
            "+", "-" -> {
                if (currentInput.isNotEmpty()) {
                    storedMinutes = if (pendingOperation != null) {
                        TimeCalculatorLogic.calculate(storedMinutes, TimeCalculatorLogic.parseInputToMinutes(currentInput), pendingOperation)
                    } else {
                        TimeCalculatorLogic.parseInputToMinutes(currentInput)
                    }
                }
                expression += input
                pendingOperation = input
                currentInput = ""
                // When operator pressed, display stays as current result
                displayText = TimeCalculatorLogic.formatMinutes(storedMinutes)
            }
            "=" -> {
                if (currentInput.isNotEmpty()) {
                    storedMinutes = if (pendingOperation != null) {
                        TimeCalculatorLogic.calculate(storedMinutes, TimeCalculatorLogic.parseInputToMinutes(currentInput), pendingOperation)
                    } else {
                        TimeCalculatorLogic.parseInputToMinutes(currentInput)
                    }
                }
                displayText = TimeCalculatorLogic.formatMinutes(storedMinutes)
                expression = ""
                currentInput = ""
                pendingOperation = null
            }
            "AC" -> {
                storedMinutes = 0L
                currentInput = ""
                expression = ""
                pendingOperation = null
                displayText = "0:00"
            }
            "C" -> {
                if (currentInput.isNotEmpty()) {
                    expression = expression.dropLast(currentInput.length)
                    currentInput = ""
                    updateDisplay()
                }
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = currentTheme.background
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Theme Switcher
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(Themes) { theme ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(theme.primary, CircleShape)
                            .clickable { currentTheme = theme }
                            .padding(2.dp)
                    )
                }
            }

            Text(
                text = "Time Calculator",
                style = MaterialTheme.typography.titleMedium,
                color = currentTheme.primary,
                fontWeight = FontWeight.Bold
            )

            // Main Display
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                colors = CardDefaults.cardColors(containerColor = currentTheme.surface),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = expression.ifEmpty { " " },
                        style = MaterialTheme.typography.headlineSmall,
                        color = currentTheme.primary.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = displayText,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = currentTheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            // Keypad
            val buttons = listOf(
                "7", "8", "9", "AC",
                "4", "5", "6", "C",
                "1", "2", "3", "+",
                "-", "0", "00", "="
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(buttons) { button ->
                    if (button.isNotEmpty()) {
                        Button(
                            onClick = { handleInput(button) },
                            modifier = Modifier
                                .fillMaxSize()
                                .aspectRatio(1f),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when (button) {
                                    "AC", "C" -> currentTheme.error
                                    "+", "-", "=" -> currentTheme.primary
                                    else -> currentTheme.secondary
                                },
                                contentColor = when (button) {
                                    "AC", "C", "+", "-", "=" -> currentTheme.onPrimary
                                    else -> currentTheme.onSecondary
                                }
                            )
                        ) {
                            Text(
                                text = button,
                                fontSize = if (button.length > 1) 18.sp else 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
