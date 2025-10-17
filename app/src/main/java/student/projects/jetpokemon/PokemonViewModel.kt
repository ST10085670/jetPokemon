package student.projects.jetpokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class Pokemon(val name: String, val imageUrl: String)

class PokemonViewModel : ViewModel() {

    // Predefined Pokémon list
    private val pokemonList = listOf(
        Pokemon("bulbasaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png"),
        Pokemon("ivysaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/2.png"),
        Pokemon("venusaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/3.png"),
        Pokemon("charmander", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/4.png"),
        Pokemon("charmeleon", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/5.png"),
        Pokemon("charizard", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/6.png"),
        Pokemon("squirtle", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/7.png"),
        Pokemon("wartortle", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/8.png"),
        Pokemon("blastoise", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/9.png")
    )

    // Current Pokémon state
    private val _currentPokemon = MutableStateFlow(randomPokemon())
    val currentPokemonImage: StateFlow<String> get() = _currentPokemonImage
    private val _currentPokemonImage = MutableStateFlow(_currentPokemon.value.imageUrl)
    private val _currentPokemonName = MutableStateFlow(_currentPokemon.value.name)

    // Feedback and confetti
    private val _feedback = MutableStateFlow("")
    val feedback: StateFlow<String> = _feedback
    private val _showConfetti = MutableStateFlow(false)
    val showConfetti: StateFlow<Boolean> = _showConfetti

    // Pick a random Pokémon
    private fun randomPokemon(): Pokemon = pokemonList[Random.nextInt(pokemonList.size)]

    // Check user's guess
    fun checkGuess(guess: String) {
        if (guess.lowercase() == _currentPokemonName.value.lowercase()) {
            _feedback.value = "Correct!"
            _showConfetti.value = true
            viewModelScope.launch {
                delay(1500)
                _showConfetti.value = false
                nextPokemon() // automatically go to next
            }
        } else {
            _feedback.value = "Try again!"
        }
    }

    // Move to next Pokémon manually
    fun nextPokemon() {
        val next = randomPokemon()
        _currentPokemon.value = next
        _currentPokemonName.value = next.name
        _currentPokemonImage.value = next.imageUrl
        _feedback.value = ""
    }
}
