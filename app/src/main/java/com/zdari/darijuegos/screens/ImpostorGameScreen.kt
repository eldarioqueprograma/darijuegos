package com.zdari.darijuegos.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImpostorGameScreen(navController: NavController) {
    var numPlayers by remember { mutableFloatStateOf(3f) }
    var numImpostors by remember { mutableFloatStateOf(1f) }
    var impostorHasClue by remember { mutableStateOf(true) }
    var gameStarted by remember { mutableStateOf(false) }
    var currentPlayerIndex by remember { mutableIntStateOf(0) }
    var showSecret by remember { mutableStateOf(false) }
    var rolesList by remember { mutableStateOf(listOf<String>()) }

    // Colores de la marca "darjuegos"
    val primaryColor = Color(0xFF673AB7) // Morado profundo
    val accentColor = Color(0xFF00B0FF)  // Azul brillante
    val gradientBackground = Brush.verticalGradient(listOf(Color(0xFF1A1A2E), Color(0xFF16213E)))

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("EL IMPOSTOR", fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color(0xFFF8F9FA) // Fondo claro y limpio
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!gameStarted) {
                // --- PANTALLA DE CONFIGURACIÓN MODERNA ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = primaryColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ajustes de Partida", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp))

                        Text("Jugadores: ${numPlayers.toInt()}", fontWeight = FontWeight.Medium)
                        Slider(
                            value = numPlayers,
                            onValueChange = { numPlayers = it },
                            valueRange = 3f..12f,
                            colors = SliderDefaults.colors(thumbColor = primaryColor, activeTrackColor = primaryColor)
                        )

                        Text("Impostores: ${numImpostors.toInt()}", fontWeight = FontWeight.Medium)
                        Slider(
                            value = numImpostors,
                            onValueChange = { if (it < numPlayers - 1) numImpostors = it },
                            valueRange = 1f..3f,
                            colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red)
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            color = Color.LightGray.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = impostorHasClue, onCheckedChange = { impostorHasClue = it })
                                Column {
                                    Text("Modo Pista", fontWeight = FontWeight.Bold)
                                    Text("El impostor recibe una palabra similar.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        val list = mutableListOf<String>()
                        repeat(numImpostors.toInt()) { list.add("Impostor") }
                        repeat(numPlayers.toInt() - numImpostors.toInt()) { list.add("Civil") }
                        rolesList = list.shuffled()
                        gameStarted = true
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("¡REPARTIR ROLES!", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

            } else if (currentPlayerIndex < rolesList.size) {
                // --- PANTALLA DE REVELACIÓN ---
                Text("Turno del Jugador", color = Color.Gray)
                Text("${currentPlayerIndex + 1}", fontSize = 64.sp, fontWeight = FontWeight.Black, color = primaryColor)

                Spacer(modifier = Modifier.height(30.dp))

                if (!showSecret) {
                    Card(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(containerColor = primaryColor)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text("Toca para revelar", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(onClick = { showSecret = true }, modifier = Modifier.padding(top = 20.dp)) {
                        Text("REVELAR")
                    }
                } else {
                    val isImpostor = rolesList[currentPlayerIndex] == "Impostor"
                    Card(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isImpostor) Color(0xFFFF5252) else Color(0xFF4CAF50)
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(if (isImpostor) "ERES EL IMPOSTOR" else "ERES CIVIL", color = Color.White, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = if (isImpostor && !impostorHasClue) "???" else if (isImpostor) "Helicóptero" else "Avión",
                                fontSize = 32.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Button(
                        onClick = { showSecret = false; currentPlayerIndex++ },
                        modifier = Modifier.padding(top = 20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                    ) {
                        Text("ENTENDIDO")
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}



