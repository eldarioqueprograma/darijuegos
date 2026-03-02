package com.zdari.darijuegos.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.zdari.darijuegos.navigation.AppScript
import com.zdari.darijuegos.utils.UpdateManager
import kotlinx.coroutines.launch

private data class MenuGame(
    val title: String,
    val description: String,
    val buttonText: String,
    val color: Color,
    val route: String,
)

@Composable
fun MainMenuScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val updateManager = remember { UpdateManager(context) }
    val scope = rememberCoroutineScope()

    val currentVersion = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"
        }.getOrDefault("0")
    }

    var updateInfo by remember { mutableStateOf<UpdateManager.UpdateInfo?>(null) }
    var isCheckingUpdates by remember { mutableStateOf(true) }
    var isUpdating by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val games = remember {
        listOf(
            MenuGame("Juego del Dado", "Lanza los dados y compite con un amigo.", "Jugar Dados", Color(0xFF6200EE), AppScript.DiceGame.route),
            MenuGame("Juego de Memoria", "Encuentra las parejas de cartas.", "Entrenar", Color(0xFF4B7200), AppScript.MemoryGame.route),
            MenuGame("Adivina el Numero", "Adivina el numero secreto del 1 al 100.", "Adivinar", Color(0xFF7B1FA2), AppScript.GuessNumberGame.route),
            MenuGame("Piedra Papel Tijeras", "Gana al telefono en piedra, papel o tijeras.", "A jugar", Color(0xFFFFAF9E), AppScript.RockPaperScissorsGame.route),
            MenuGame("Tres en Raya", "Juega al clasico tres en raya.", "Listo", Color(0xFF9920F5), AppScript.TicTacToeGame.route),
            MenuGame("Reflejos", "Pulsa en el momento justo.", "Probar", Color(0xFFF520BC), AppScript.ReflexGame.route),
            MenuGame("Matematicas", "Resuelve operaciones rapidas.", "Resolver", Color(0xFFFF0000), AppScript.MathGame.route),
            MenuGame("Impostor", "Averigua quien es el impostor.", "Comenzar", Color(0xFF37A46C), AppScript.ImpostorGame.route),
            MenuGame("Cara o Cruz", "Lanza una moneda virtual.", "Lanzar", Color(0xFF00897B), AppScript.CoinFlipGame.route),
            MenuGame("Palabra Mezclada", "Ordena las letras para descubrir la palabra.", "Jugar", Color(0xFF1E88E5), AppScript.WordScrambleGame.route),
            MenuGame("Tap Rapido", "Consigue la mayor cantidad de toques.", "Tocar", Color(0xFFF57C00), AppScript.FastTapGame.route),
            MenuGame("Mayor o Menor", "Adivina si el siguiente numero sube o baja.", "Apostar", Color(0xFF7B1FA2), AppScript.HigherLowerGame.route)
        )
    }

    val filteredGames = remember(searchQuery, games) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            games
        } else {
            games.filter {
                it.title.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(currentVersion) {
        updateInfo = updateManager.checkForUpdates(currentVersion)
        isCheckingUpdates = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(Color(0xFF6200EE), Color(0xFF3700B3))))
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Juegos de Dario",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Buscar juegos") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color(0xFF6200EE),
                unfocusedLabelColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (isCheckingUpdates) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color(0xFF6200EE))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Comprobando actualizaciones...")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        } else if (updateInfo != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Hay una actualizacion disponible (${updateInfo?.tagName})",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B4F00)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val info = updateInfo ?: return@Button
                            isUpdating = true
                            scope.launch {
                                updateManager.downloadAndInstall(info.downloadUrl)
                                isUpdating = false
                            }
                        },
                        enabled = !isUpdating,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                    ) {
                        Text(if (isUpdating) "Descargando..." else "Actualizar ahora")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (filteredGames.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "No se encontraron juegos",
                    modifier = Modifier.padding(16.dp),
                    color = Color.Gray
                )
            }
        } else {
            filteredGames.forEach { game ->
                GameCard(
                    title = game.title,
                    description = game.description,
                    buttonText = game.buttonText,
                    color = game.color,
                    onClick = { navController.navigate(game.route) }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun GameCard(
    title: String,
    description: String,
    buttonText: String,
    color: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = description,
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = color)
            ) {
                Text(buttonText, color = Color.White)
            }
        }
    }
}
