package br.com.fiap.fluxo.frontend

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import br.com.fiap.fluxo.frontend.ui.FluxoApp
import br.com.fiap.fluxo.frontend.ui.FluxoViewModel

private const val LocalNetworkPermission = "android.permission.ACCESS_LOCAL_NETWORK"

class MainActivity : ComponentActivity() {
    private val viewModel: FluxoViewModel by viewModels()
    private var hasLocalNetworkPermission by mutableStateOf(false)
    private var localNetworkPermissionDenied by mutableStateOf(false)
    private var permissionPromptLaunched = false

    private val permissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocalNetworkPermission = granted
        localNetworkPermissionDenied = !granted
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateLocalNetworkPermission()

        setContent {
            br.com.fiap.fluxo.frontend.ui.theme.FrontendTheme {
                FluxoApp(
                    viewModel = viewModel,
                    hasLocalNetworkPermission = hasLocalNetworkPermission,
                    localNetworkPermissionDenied = localNetworkPermissionDenied,
                    onRequestLocalNetworkPermission = ::requestLocalNetworkPermission
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateLocalNetworkPermission()
    }

    override fun onPostResume() {
        super.onPostResume()
        if (
            Build.VERSION.SDK_INT >= 37 &&
            !hasLocalNetworkPermission &&
            !permissionPromptLaunched
        ) {
            requestLocalNetworkPermission()
        }
    }

    private fun requestLocalNetworkPermission() {
        if (Build.VERSION.SDK_INT < 37 || hasLocalNetworkPermission) return
        permissionPromptLaunched = true
        permissionRequest.launch(LocalNetworkPermission)
    }

    private fun updateLocalNetworkPermission() {
        hasLocalNetworkPermission =
            Build.VERSION.SDK_INT < 37 ||
                checkSelfPermission(LocalNetworkPermission) == PackageManager.PERMISSION_GRANTED
    }
}
