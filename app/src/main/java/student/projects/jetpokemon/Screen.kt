package student.projects.jetpokemon

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonGuessScreen(viewModel: PokemonViewModel = viewModel()) {

    val pokemonImage by viewModel.currentPokemonImage.collectAsState()
    val feedback by viewModel.feedback.collectAsState()
    val showConfetti by viewModel.showConfetti.collectAsState()

    var guessText by remember { mutableStateOf("") }

    // Feedback color animation
    val feedbackColor by animateColorAsState(
        targetValue = when (feedback) {
            "Correct!" -> Color(0xFF4CAF50)
            "Try again!" -> Color(0xFFF44336)
            else -> Color.Unspecified
        },
        animationSpec = tween(durationMillis = 400)
    )

    // Shake animation for wrong guess
    val offsetX by animateFloatAsState(
        targetValue = if (feedback == "Try again!") 12f else 0f,
        animationSpec = tween(durationMillis = 300)
    )

    // Pokémon image pop animation
    val scale by animateFloatAsState(
        targetValue = if (feedback == "Correct!") 1.2f else 1f,
        animationSpec = tween(durationMillis = 300)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF0000), Color.White)
                )
            )
            .padding(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.align(Alignment.Center)
        ) {
            // Pokémon image card
            Surface(
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 12.dp,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .animateContentSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            ) {
                Image(
                    painter = rememberAsyncImagePainter(pokemonImage),
                    contentDescription = "Pokemon",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Guess input
            OutlinedTextField(
                value = guessText,
                onValueChange = { guessText = it },
                label = { Text("Guess the Pokémon") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Submit button
            ElevatedButton(
                onClick = {
                    viewModel.checkGuess(guessText)
                    guessText = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(offsetX.roundToInt(), 0) }
                    .animateContentSize()
            ) {
                Text("Submit")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Skip to next
            Text(
                text = "Skip to Next Pokémon",
                color = Color.White,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Red.copy(alpha = 0.8f))
                    .clickable {
                        viewModel.nextPokemon()
                        guessText = ""
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Feedback text
            AnimatedVisibility(
                visible = feedback.isNotEmpty(),
                enter = fadeIn(tween(300)) + slideInVertically(),
                exit = fadeOut(tween(300)) + slideOutVertically()
            ) {
                Text(
                    text = feedback,
                    color = feedbackColor,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.animateContentSize()
                )
            }
        }

        // Confetti animation
        if (showConfetti) {
            val composition by rememberLottieComposition(
                LottieCompositionSpec.Asset("confetti.json")
            )
            LottieAnimation(
                composition,
                iterations = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.TopCenter)
            )
        }
    }
}
