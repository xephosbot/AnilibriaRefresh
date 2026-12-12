import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.application
import androidx.compose.ui.window.v2.Window
import androidx.compose.ui.window.v2.WindowBoundsProvider
import androidx.compose.ui.window.v2.WindowPositionProvider
import androidx.compose.ui.window.v2.WindowSizeProvider
import androidx.compose.ui.window.v2.rememberWindowState
import com.xbot.navigation.ExternalUriHandler
import com.xbot.sharedapp.di.initKoin
import java.awt.Desktop
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import window.ProvidePlatformWindowInsets
import window.enableEdgeToEdge

@OptIn(ExperimentalComposeUiApi::class)
fun main(args: Array<String>) {
    if (System.getProperty("os.name").contains("Mac")) {
        Desktop.getDesktop().setOpenURIHandler { event ->
            ExternalUriHandler.onNewUri(event.uri.toString())
        }
    } else {
        ExternalUriHandler.onNewUri(args.getOrNull(0).toString())
    }

    application {
        initKoin()

        // AOT training run of the release build: exit once startup has loaded its classes.
        if (System.getProperty("compose.aot.training-run") == "true") {
            LaunchedEffect(Unit) {
                delay(AotTrainingRunDuration)
                exitApplication()
            }
        }

        Window(
            onCloseRequest = ::exitApplication,
            state = rememberWindowState(
                initialBoundsProvider = WindowBoundsProvider(
                    sizeProvider = WindowSizeProvider.Fixed(InitialWindowSize),
                    positionProvider = WindowPositionProvider.CenteredInScreenBounds
                )
            ),
            title = "Aniliberty JVM",
            minSize = MinimumWindowSize
        ) {
            SideEffect {
                enableEdgeToEdge()
            }

            ProvidePlatformWindowInsets {
                MainView()
            }
        }
    }
}

private val InitialWindowSize = DpSize(1200.dp, 800.dp)
private val MinimumWindowSize = DpSize(360.dp, 480.dp)
private val AotTrainingRunDuration = 10.seconds
