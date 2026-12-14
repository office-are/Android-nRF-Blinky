package no.nordicsemi.android.blinky

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import no.nordicsemi.android.blinky.ui.control.BlinkyDevice
import no.nordicsemi.android.blinky.ui.control.BlinkyKey
import no.nordicsemi.android.blinky.ui.control.blinkyEntry
import no.nordicsemi.android.blinky.view.Overlay
import no.nordicsemi.android.common.theme.NordicActivity
import no.nordicsemi.android.common.theme.NordicTheme
import no.nordicsemi.android.scanner.ScannerKey
import no.nordicsemi.android.scanner.scannerEntry
import no.nordicsemi.kotlin.ble.core.android.AndroidEnvironment
import no.nordicsemi.kotlin.ble.environment.android.compose.LocalEnvironmentOwner
import javax.inject.Inject
import androidx.compose.ui.Alignment
@AndroidEntryPoint
class MainActivity : NordicActivity() {
    @Inject
    lateinit var environment: AndroidEnvironment

    companion object {
        private const val EXTRA_DEVICE = "no.nordicsemi.android.blinky.EXTRA_DEVICE"
        private const val EXTRA_NAME = "no.nordicsemi.android.blinky.EXTRA_NAME"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val identifier = intent.getStringExtra(EXTRA_DEVICE)
        val name = intent.getStringExtra(EXTRA_NAME)
        intent.removeExtra(EXTRA_DEVICE)
        intent.removeExtra(EXTRA_NAME)

        setContent {
            CompositionLocalProvider(values = LocalEnvironmentOwner provides environment) {
                NordicTheme {
                    var showImage by rememberSaveable { mutableStateOf(true) }

                    LaunchedEffect(Unit) {
                        if (showImage) {
                            delay(2000) // 表示時間（2秒）
                            showImage = false
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Overlay {
                            App(identifier, name)
                        }

                        if (showImage) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.startup_image),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.FillWidth
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun App(identifier: String?, name: String?) {
    val backStack = rememberNavBackStack(ScannerKey)
    if (identifier != null) {
        backStack.add(BlinkyKey(BlinkyDevice(identifier, name)))
    }

    NavDisplay(
        backStack = backStack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            scannerEntry(
                onDeviceSelected = { identifier, name, myData8bit ->
                    backStack.add(BlinkyKey(BlinkyDevice(identifier, name, myData8bit)))
                }
            )
            blinkyEntry(
                onNavigateUp = {
                    backStack.removeLastOrNull()
                }
            )
        }
    )
}