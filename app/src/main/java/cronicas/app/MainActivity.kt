package cronicas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import cronicas.app.ui.*

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CronicasTheme {
                Surface(Modifier.fillMaxSize().systemBarsPadding().imePadding(), color = MaterialTheme.colorScheme.background) {
                    AppRoot(vm)
                }
            }
        }
    }

    override fun onStart() { super.onStart(); vm.audio.setForeground(true) }
    override fun onStop() { vm.audio.setForeground(false); super.onStop() }
}

@Composable
fun AppRoot(vm: GameViewModel) {
    val snackbar = remember { SnackbarHostState() }
    // a aventura de terror muda a paleta do app inteiro e o jeito do narrador falar
    val horror = vm.content.mood == "terror"
    SideEffect { Palette.terror = horror; vm.narrator.horror = horror }
    LaunchedEffect(vm.message) {
        vm.message?.let { snackbar.showSnackbar(it, withDismissAction = true, duration = SnackbarDuration.Long); vm.message = null }
    }
    // música da tela atual: tema principal fora do jogo; no jogo, a do local, da cena, do combate ou do final
    val track = if (vm.screen == Screen.Game) vm.view?.let { vm.content.musicFor(it) } else "final"
    LaunchedEffect(track) { vm.audio.music(track) }
    // abaixa a música enquanto o narrador fala
    LaunchedEffect(Unit) { snapshotFlow { vm.narrator.speaking }.collect { vm.audio.duck(it) } }
    BackHandler(enabled = vm.screen != Screen.Home) {
        when (vm.screen) {
            Screen.Game -> vm.closeCampaign()
            else -> vm.screen = Screen.Home
        }
    }
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }, containerColor = MaterialTheme.colorScheme.background) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when (vm.screen) {
                Screen.Home -> HomeScreen(vm)
                Screen.Model -> ModelScreen(vm)
                Screen.NewCampaign -> NewCampaignScreen(vm)
                Screen.Game -> GameScreen(vm)
            }
            if (vm.screen == Screen.Game) DiceOverlay(vm)
        }
    }
}
