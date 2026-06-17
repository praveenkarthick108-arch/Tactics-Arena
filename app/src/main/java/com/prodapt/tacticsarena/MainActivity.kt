package com.prodapt.tacticsarena

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prodapt.tacticsarena.game.GameViewModel
import com.prodapt.tacticsarena.game.Phase
import com.prodapt.tacticsarena.ui.AchievementsScreen
import com.prodapt.tacticsarena.ui.AugmentSelectScreen
import com.prodapt.tacticsarena.ui.CarouselScreen
import com.prodapt.tacticsarena.ui.CombatScreen
import com.prodapt.tacticsarena.ui.GameOverScreen
import com.prodapt.tacticsarena.ui.GemShopScreen
import com.prodapt.tacticsarena.ui.MainMenuScreen
import com.prodapt.tacticsarena.ui.PlanningScreen
import com.prodapt.tacticsarena.ui.ProfileScreen
import com.prodapt.tacticsarena.ui.ResultScreen
import com.prodapt.tacticsarena.ui.SeasonPassScreen
import com.prodapt.tacticsarena.ui.VictoryScreen
import com.prodapt.tacticsarena.ui.theme.Palette
import com.prodapt.tacticsarena.ui.theme.TacticsArenaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TacticsArenaTheme {
                Surface(Modifier.fillMaxSize(), color = Palette.Background) {
                    AppRoot()
                }
            }
        }
    }
}

@Composable
fun AppRoot() {
    val vm: GameViewModel = viewModel()
    val content = @Composable {
        when (vm.phase) {
            Phase.MENU -> MainMenuScreen(vm)
            Phase.GEM_SHOP -> GemShopScreen(vm)
            Phase.ACHIEVEMENTS -> AchievementsScreen(vm)
            Phase.PROFILE -> ProfileScreen(vm)
            Phase.SEASON -> SeasonPassScreen(vm)
            Phase.PLANNING -> PlanningScreen(vm)
            Phase.AUGMENT_SELECT -> AugmentSelectScreen(vm)
            Phase.CAROUSEL -> CarouselScreen(vm)
            Phase.COMBAT -> CombatScreen(vm)
            Phase.RESULT -> ResultScreen(vm)
            Phase.GAME_OVER -> GameOverScreen(vm)
            Phase.VICTORY -> VictoryScreen(vm)
        }
    }
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().background(Palette.Background).systemBarsPadding()
    ) { content() }
}
