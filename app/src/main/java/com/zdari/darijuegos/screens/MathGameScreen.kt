package com.zdari.darijuegos.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlin.random.Random
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.Icons

@Composable
@OptIn(ExperimentalMaterial3Api::class)

fun MathGameScreen(navController: NavController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar( // O TopAppBar normal
                title = { Text("Nombre del Juego") },
                navigationIcon = {
                    // Tu código personalizado
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->


            var num1 by remember { mutableIntStateOf(Random.nextInt(1, 15)) }
            var num2 by remember { mutableIntStateOf(Random.nextInt(1, 15)) }
            var score by remember { mutableIntStateOf(0) }
            var feedback by remember { mutableStateOf("") }

            // Generamos 3 opciones, una es la correcta
            val correctAnswer = num1 + num2
            val options = remember(num1, num2) {
                listOf(correctAnswer, correctAnswer + Random.nextInt(1, 5), correctAnswer - Random.nextInt(1, 5)).shuffled()
            }



            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Puntos: $score", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(40.dp))

                Text(text = "¿Cuánto es?", fontSize = 20.sp)
                Text(text = "$num1 + $num2", fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)

                Spacer(modifier = Modifier.height(40.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { option ->
                        Button(
                            onClick = {
                                if (option == correctAnswer) {
                                    score++
                                    feedback = "¡Correcto! 🎉"
                                    // Generar nueva pregunta
                                    num1 = Random.nextInt(1, 15)
                                    num2 = Random.nextInt(1, 15)
                                } else {
                                    feedback = "¡Oops! Intenta de nuevo ❌"
                                    if (score > 0) score--
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(text = option.toString(), fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(text = feedback, color = if (feedback.contains("¡Correcto!")) Color.Green else Color.Red)
            }


        Box(modifier = Modifier.padding(innerPadding)) {
            Text("¡A jugar!")
        }
    }
}


