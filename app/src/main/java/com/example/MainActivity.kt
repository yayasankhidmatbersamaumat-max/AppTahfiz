package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.home.HomeScreen
import com.example.ui.parent.ParentScreen
import com.example.ui.surahdetail.SurahDetailScreen
import com.example.ui.surahdetail.SurahDetailTab
import com.example.ui.surahlist.SurahListScreen
import com.example.ui.theme.TahfizCilikTheme
import kotlinx.coroutines.delay

object Routes {
  const val HOME = "home"
  const val SURAH_LIST = "surah_list"
  const val PARENT = "parent"
  const val SURAH_DETAIL = "surah_detail/{nomor}?ayat={ayat}&tab={tab}&murajaah={murajaah}"

  fun surahDetail(
    nomor: Int,
    ayat: Int = 1,
    tab: SurahDetailTab = SurahDetailTab.DENGAR_TIRU,
    isMurajaah: Boolean = false,
  ): String = "surah_detail/$nomor?ayat=$ayat&tab=${tab.name}&murajaah=$isMurajaah"
}

private enum class TopDestination(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  HOME(Routes.HOME, "Beranda", Icons.Rounded.Home, Icons.Outlined.Home),
  SURAH(
    Routes.SURAH_LIST,
    "Surah",
    Icons.AutoMirrored.Rounded.MenuBook,
    Icons.AutoMirrored.Outlined.MenuBook,
  ),
  PARENT(Routes.PARENT, "Orang Tua", Icons.Rounded.VerifiedUser, Icons.Outlined.VerifiedUser),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      TahfizCilikTheme {
        TahfizCilikApp()
      }
    }
  }
}

@Composable
fun TahfizCilikApp() {
  var showSplash by rememberSaveable { mutableStateOf(true) }
  LaunchedEffect(Unit) {
    if (showSplash) {
      delay(1800L)
      showSplash = false
    }
  }

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route

  val showBottomBar =
    currentRoute == Routes.HOME || currentRoute == Routes.SURAH_LIST || currentRoute == Routes.PARENT

  Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      if (showBottomBar) {
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
          TopDestination.entries.forEach { dest ->
            val selected = currentRoute == dest.route
            NavigationBarItem(
              selected = selected,
              onClick = {
                navController.navigate(dest.route) {
                  popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                  launchSingleTop = true
                  restoreState = true
                }
              },
              icon = {
                Icon(
                  imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                  contentDescription = dest.label,
                )
              },
              label = { Text(text = dest.label, style = MaterialTheme.typography.labelMedium) },
              colors =
                NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
              modifier = Modifier.testTag("nav_${dest.route}"),
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize().then(if (showBottomBar) Modifier.padding(innerPadding) else Modifier)
    ) {
      NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(route = Routes.HOME) {
          HomeScreen(
            onOpenSurahAyat = { surahNomor, ayatNomor, tab, isMurajaah ->
              navController.navigate(
                Routes.surahDetail(
                  nomor = surahNomor,
                  ayat = ayatNomor,
                  tab = tab,
                  isMurajaah = isMurajaah,
                )
              )
            },
            onOpenAllSurahs = {
              navController.navigate(Routes.SURAH_LIST) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
              }
            },
          )
        }

        composable(route = Routes.SURAH_LIST) {
          SurahListScreen(
            onSurahClick = { nomor ->
              navController.navigate(Routes.surahDetail(nomor = nomor))
            }
          )
        }

        composable(route = Routes.PARENT) { ParentScreen() }

        composable(
          route = Routes.SURAH_DETAIL,
          arguments =
            listOf(
              navArgument("nomor") { type = NavType.IntType },
              navArgument("ayat") {
                type = NavType.IntType
                defaultValue = 1
              },
              navArgument("tab") {
                type = NavType.StringType
                defaultValue = SurahDetailTab.DENGAR_TIRU.name
              },
              navArgument("murajaah") {
                type = NavType.BoolType
                defaultValue = false
              },
            ),
        ) {
          SurahDetailScreen(onBackClick = { navController.popBackStack() })
        }
      }
    }
    }

    AnimatedVisibility(
      visible = showSplash,
      exit = fadeOut(),
    ) {
      SplashScreenOverlay()
    }
  }
}

@Composable
private fun SplashScreenOverlay() {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 24.dp, vertical = 24.dp)
        .testTag("splash_screen_overlay"),
  ) {
    Column(
      modifier = Modifier.align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineLarge,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "Hafalan Al-Qur'an Juz 30",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(8.dp))
      CircularProgressIndicator(
        color = MaterialTheme.colorScheme.primary,
        strokeWidth = 3.dp,
        modifier = Modifier.size(32.dp),
      )
    }

    Column(
      modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_alfatih_logo),
        contentDescription = "Logo Al-Fatih Institute",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .testTag("splash_alfatih_logo"),
      )
      Text(
        text = stringResource(R.string.supported_by_caption),
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().testTag("splash_supported_caption"),
      )
    }
  }
}
