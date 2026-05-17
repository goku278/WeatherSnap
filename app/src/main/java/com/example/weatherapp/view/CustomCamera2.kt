package com.example.weatherapp.view

import android.Manifest
import android.R
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CustomCameraScreen2(
    onImageCaptured: (String) -> Unit,
    onClose: () -> Unit
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val systemUiController = rememberSystemUiController()

    SideEffect {
        systemUiController.setStatusBarColor(
            color = Color(0XFF21BCFF),
            darkIcons = false
        )
    }

    val cameraPermissionState =
        rememberPermissionState(
            Manifest.permission.CAMERA
        )

    var imageCapture by remember {
        mutableStateOf<ImageCapture?>(null)
    }

    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    var permissionRequested by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(cameraPermissionState.status) {
        if (
            !cameraPermissionState.status.isGranted &&
            !permissionRequested
        ) {
            permissionRequested = true
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0XFF0C0A09))
    ) {

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 20.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "Custom Camera",
                fontSize = 22.sp,
                color = Color.White
            )

            Button(
                onClick = {
                    onClose()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                border = BorderStroke(
                    1.dp,
                    Color.Gray
                )
            ) {
                Text("Close")
            }
        }

        if (cameraPermissionState.status.isGranted) {

            val previewView = remember {
                PreviewView(context)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clip(
                        RoundedCornerShape(7.dp)
                    )
            ) {

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = {
                        previewView
                    },
                    update = { view ->

                        val cameraProviderFuture =
                            ProcessCameraProvider.getInstance(
                                context
                            )

                        cameraProviderFuture.addListener({

                            val cameraProvider =
                                cameraProviderFuture.get()

                            val preview =
                                androidx.camera.core.Preview.Builder()
                                    .build()
                                    .also { cameraPreview ->
                                        cameraPreview.setSurfaceProvider(
                                            view.surfaceProvider
                                        )
                                    }

                            imageCapture =
                                ImageCapture.Builder()
                                    .setCaptureMode(
                                        ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                                    )
                                    .build()

                            try {

                                cameraProvider.unbindAll()

                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageCapture
                                )

                            } catch (e: Exception) {
                                e.printStackTrace()
                            }

                        }, ContextCompat.getMainExecutor(context))
                    }
                )

                Button(
                    onClick = {

                        val imageCaptureInstance = imageCapture
                            ?: return@Button

                        val timestamp =
                            SimpleDateFormat(
                                "yyyyMMdd_HHmmss",
                                Locale.US
                            ).format(Date())

                        val file = File(
                            context.cacheDir,
                            "IMG_$timestamp.jpg"
                        )

                        val outputOptions =
                            ImageCapture.OutputFileOptions
                                .Builder(file)
                                .build()

                        imageCaptureInstance.takePicture(

                            outputOptions,

                            ContextCompat.getMainExecutor(context),

                            object : ImageCapture.OnImageSavedCallback {

                                override fun onImageSaved(
                                    output: ImageCapture.OutputFileResults
                                ) {

                                    if (file.exists() &&
                                        file.length() > 0
                                    ) {

                                        onImageCaptured(
                                            file.absolutePath
                                        )
                                    }
                                }

                                override fun onError(
                                    exception: ImageCaptureException
                                ) {

                                    exception.printStackTrace()
                                }
                            }
                        )
                    },
                    modifier = Modifier
                        .align(
                            Alignment.BottomCenter
                        )
                        .padding(bottom = 24.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            Color(0x5ECDDC39)
                    )
                ) {

                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = "Capture",
                        textAlign = TextAlign.Center,
                        color = Color.Black
                    )
                }
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement =
                    Arrangement.Center,
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    "Camera permission required",
                    color = Color.White
                )

                Spacer(
                    Modifier.height(16.dp)
                )

                Button(
                    onClick = {
                        cameraPermissionState.launchPermissionRequest()
                    }
                ) {
                    Text("Grant Permission")
                }
            }
        }
    }
}