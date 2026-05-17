package com.example.weatherapp.util

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraPermissionRequest(
    onGranted: @Composable () -> Unit,
    onDenied: @Composable () -> Unit
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    
    when (cameraPermissionState.status) {
        PermissionStatus.Granted -> {
            onGranted()
        }
        is PermissionStatus.Denied -> {
            onDenied()
        }
    }
    
    LaunchedEffect(Unit) {
        cameraPermissionState.launchPermissionRequest()
    }
}