package no.nordicsemi.android.scanner.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
// import no.nordicsemi.android.common.scanner.ScannerView
import no.nordicsemi.android.common.scanner.data.OnlyNearby
import no.nordicsemi.android.common.scanner.data.OnlyWithNames
import no.nordicsemi.android.common.scanner.data.WithServiceUuid
import no.nordicsemi.android.common.scanner.rememberFilterState
import androidx.compose.material3.TopAppBar
import no.nordicsemi.android.common.scanner.view.ScannerView
import no.nordicsemi.android.scanner.R
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun BlinkyScanner(
    onDeviceSelected: (identifier: String, name: String?, myData8bit: Int) -> Unit,
    onShowLicenses: () -> Unit = {}, // ★ ライセンス画面を開くコールバックを追加
) {
    val filterState = rememberFilterState(
        dynamicFilters = listOf(
            OnlyNearby(),
            OnlyWithNames(
                isInitiallySelected = true
            ),
            WithServiceUuid(
                uuid = Uuid.parse("00001523-1212-efde-1523-785feabcd123"),
                isInitiallySelected = true
            )
        )
    )

    Scaffold(
        topBar = {
//            NordicAppBar(
            TopAppBar(
                title = {
                    Text(stringResource(id = R.string.scanner_title))
                },
                actions = {
                    // ★ 元の逆三角形（フィルタ）ボタンの代わりに配置
                    IconButton(onClick = onShowLicenses) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "オープンソースライセンス"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        ScannerView(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            state = filterState,
            onScanResultSelected = { scanResult ->
                with(scanResult) {
                    val companyId = 0xFFFF
                    val mfgData = advertisingData.manufacturerData[companyId]
                    val myData8bit = if (mfgData != null && mfgData.isNotEmpty()) {
                        mfgData[0].toInt() and 0xFF
                    } else {
                        0
                    }

                    onDeviceSelected(
                        peripheral.identifier,
                        advertisingData.name ?: peripheral.name,
                        myData8bit
                    )
                }
            },
        )
    }
}