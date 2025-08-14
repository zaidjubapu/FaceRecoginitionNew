package org.zairotech.facerecognition

import android.content.Context
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavController
import androidx.navigation.compose.composable
import coil.compose.rememberAsyncImagePainter
import org.zairotech.facerecognition.StudentViewModel
import org.zairotech.facerecognition.CaptureResultHolder
import org.zairotech.facerecognition.LocalCaptureResult
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.core.content.ContextCompat
import androidx.camera.core.CameraSelector
import androidx.compose.runtime.saveable.rememberSaveable
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@Composable
fun AppNavHost(navController: androidx.navigation.NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = "list") {
        composable("list") { StudentListScreen(navController) }
        composable("register") { RegisterStudentScreen(navController) }
        composable("camera") { CameraCaptureScreen(navController) }
    }
}
@Composable
fun StudentListScreen(navController: NavController, vm: StudentViewModel = viewModel()) {
    val students by vm.students.collectAsState()
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("register") }) {
                Text("+")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Registered Students", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            if (students.isEmpty()) {
                Text("No students yet. Tap + to add one.")
            } else {
                students.forEach { s -> StudentRow(s) }
            }
        }
    }
}

@Composable
private fun StudentRow(s: StudentEntity) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = rememberAsyncImagePainter(s.faceImagePath),
            contentDescription = null,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(s.studentName, style = MaterialTheme.typography.titleMedium)
            Text("ID: ${s.studentId}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun RegisterStudentScreen(navController: NavController, vm: StudentViewModel = viewModel()) {
    var name by rememberSaveable  { mutableStateOf("") }
    var sid by rememberSaveable { mutableStateOf("") }
    var facePath by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text("Register Student", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Student Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = sid, onValueChange = { sid = it },
                label = { Text("Student ID") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            if (facePath == null) {
                Button(onClick = { navController.navigate("camera") }) {
                    Text("Capture Face")
                }
            } else {
                Image(
                    painter = rememberAsyncImagePainter(facePath),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (name.isNotBlank() && sid.isNotBlank() && facePath != null) {
                        vm.saveStudent(name, sid, facePath!!)
                        navController.popBackStack() // back to list
                    }
                },
                enabled = name.isNotBlank() && sid.isNotBlank() && facePath != null
            ) {
                Text("Save")
            }
        }
    }

    val result = LocalCaptureResult.current
    LaunchedEffect(result.value) {
        result.value?.let { facePath = it; result.value = null }
    }
}

class CaptureResultHolder(var value: String? = null)
val LocalCaptureResult = staticCompositionLocalOf { CaptureResultHolder() }

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraCaptureScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Camera permission state
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    // State to hold captured image path
    val capturedPath = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    if (cameraPermissionState.status.isGranted) { // <-- change here
        // Camera preview + capture
        val preview = remember { Preview.Builder().build() }
        val imageCapture = remember { ImageCapture.Builder().build() }

        Scaffold(
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = { navController.popBackStack() }) {
                        Text("Back")
                    }
                    Button(onClick = {
                        val file = context.createImageFile()
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
                        imageCapture.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onError(exc: ImageCaptureException) {}
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    capturedPath.value = file.absolutePath
                                }
                            }
                        )
                    }) {
                        Text("Capture")
                    }
                }
            }
        ) { paddingValues ->
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FIT_CENTER
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) { previewView ->
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                        preview.setSurfaceProvider(previewView.surfaceProvider)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(context))
            }

            capturedPath.value?.let { path ->
                LocalCaptureResult.current.value = path
                navController.popBackStack()
            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Camera permission is required to capture face.")
        }
    }
}


// Helper to create image file in app storage
fun Context.createImageFile(): File {
    val dir = File(this.filesDir, "faces").apply { if (!exists()) mkdirs() }
    val time = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(System.currentTimeMillis())
    return File(dir, "face_$time.jpg")
}