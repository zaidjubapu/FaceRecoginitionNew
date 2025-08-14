package org.zairotech.facerecognition

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {

    private val permissions = buildList {
        add(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    private val requestPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* handled via UI state */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val need = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (need) requestPermissions.launch(permissions.toTypedArray())

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                CompositionLocalProvider(LocalCaptureResult provides CaptureResultHolder()) {
                    AppNavHost(navController = navController)
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewApp() {
    MaterialTheme {
        val navController = rememberNavController()
        CompositionLocalProvider(LocalCaptureResult provides CaptureResultHolder()) {
            AppNavHost(navController = navController)
        }
    }
}
