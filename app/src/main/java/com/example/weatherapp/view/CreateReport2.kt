package com.example.weatherapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.weatherapp.util.FileSizeFormatter
import com.example.weatherapp.viewmodel.CreateReportViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.launch

@Composable
//@Preview(showBackground = true)
fun CreateReport2(
    cityName: String,
    latitude: Double,
    longitude: Double,
    onNavigateToCamera: () -> Unit,
    onNavigateBack: () -> Unit,
    onReportSaved: () -> Unit,
    navController: NavController,
    viewModel: CreateReportViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val systemUiController = rememberSystemUiController()


    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

    LaunchedEffect(Unit) {

        savedStateHandle
            ?.getStateFlow<String?>("captured_image", null)
            ?.collect { imagePath ->

                imagePath?.let {

                    // Process captured image
                    viewModel.processCapturedImage(it)

                    // Clear result after consuming
                    savedStateHandle["captured_image"] = null
                }
            }
    }

    // Show loading state while data is being fetched
    if (uiState.isLoading && uiState.cityName.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text("Loading weather data...")
            }
        }
        return
    }

    // Show error state if there's an error
    if (uiState.error.isNotBlank()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Error,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onNavigateBack) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0XFF192E03),
                        Color(0XFF192E03),
                        Color(0XFF0C0A09),
                        Color(0XFF0C0A09),
                        Color(0XFF0C0A09)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Box (
            modifier = Modifier.fillMaxWidth()
                .clip(shape = RoundedCornerShape(7.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0XFFD8F999),
                            Color(0XFFA2F4FD),
                        )
                    )
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 5.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                        .padding(horizontal = 5.dp,
                            vertical = 5.dp
                        ),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Saved Reports",
                        color = Color(0XFF0C0A09),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "1 report stored locally",
                        color = Color(0XFF44403B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }

                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0XFF192E03),
                        contentColor = Color(0XFFF8FAFC)
                    ),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Text(
                        text = "Back",
                        style = TextStyle(
                            color = Color(0XFF5EE9B5)
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(15.dp))


        var city by remember { mutableStateOf("") }

        val context = LocalContext.current

        Spacer(Modifier.height(25.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(
                    color = Color(0xFF44403B)
                )
                .padding(
                    vertical = 2.dp,
                    horizontal = 10.dp
                )
        ) {
            Column(
                modifier = Modifier.wrapContentWidth(),
                verticalArrangement = Arrangement.Center
            ) {

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (uiState.cityName.isNotEmpty()) uiState.cityName else cityName,
                            style = TextStyle(
                                color = Color(0XFFF8FAFC),
                                fontWeight = FontWeight.Bold
                            )
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            text = "${uiState.condition}",
                            style = TextStyle(
                                color = Color(0XFFF8FAFC),
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.sp
                            )
                        )

                        Spacer(Modifier.height(5.dp))

                    }

                    Text(
                        text = "${uiState.temperature}",
                        style = TextStyle(
                            color = Color(0XFF3C6301),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                }

                Spacer(Modifier.height(15.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box (
                        modifier = Modifier.weight(1f)
                            .clip(shape = RoundedCornerShape(12.dp))
                            .background(color = Color(0x2A2A9689))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Column(modifier = Modifier.wrapContentWidth()) {
                            Text(
                                text = "Humidity",
                                textAlign = TextAlign.Start,
                                style = TextStyle(
                                    color = Color(0x9FF9FAFB)
                                )
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "${uiState.humidity}",
                                textAlign = TextAlign.Start,
                                style = TextStyle(
                                    color = Color(0xBE01100D)
                                )
                            )
                        }
                    }

                    Box (
                        modifier = Modifier.weight(1f)
                            .clip(shape = RoundedCornerShape(12.dp))
                            .background(color = Color(0x2A2196F3))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Column(modifier = Modifier.wrapContentWidth()) {
                            Text(
                                text = "Wind",
                                textAlign = TextAlign.Start,
                                style = TextStyle(
                                    color = Color(0x9FF9FAFB)
                                )
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "${uiState.windSpeed}",
                                textAlign = TextAlign.Start,
                                style = TextStyle(
                                    color = Color(0x9E010D17)
                                )
                            )
                        }
                    }

                    Box (
                        modifier = Modifier.weight(1f)
                            .clip(shape = RoundedCornerShape(12.dp))
                            .background(color = Color(0x7CFF9800))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Column(modifier = Modifier.wrapContentWidth()) {
                            Text(
                                text = "Pressure",
                                textAlign = TextAlign.Start,
                                style = TextStyle(
                                    color = Color(0x9FF9FAFB)
                                )
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "${uiState.pressure}",
                                textAlign = TextAlign.Start,
                                style = TextStyle(
                                    color = Color(0xFF3A1B02)
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

            }
        }

        Spacer(Modifier.height(15.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(7.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF44403B)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(color = Color(0x6B2C490B))
                ) {
                    // Captured Image
                    Image(
                        painter = rememberAsyncImagePainter(
                            ImageRequest.Builder(context)
                                            .data(uiState.compressedImagePath)
                                .crossfade(true)
                                .build()
                        ),
                        contentDescription = "Captured photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .height(280.dp)
                            .clip(RoundedCornerShape(1)),
                        contentAlignment = Alignment.Center
                    ) {
                         Text(
                             modifier = Modifier.fillMaxWidth(),
                             text = if (uiState.compressedImagePath.isNullOrEmpty()) "Photo Preview" else "",
                             fontSize = 16.sp,
                             fontWeight = FontWeight.Medium,
                             textAlign = TextAlign.Center,
                             color = Color(0XFFF8FAFC)
                         )
                    }


                    // Size Info Overlay
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Black.copy(alpha = 0.75f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Original: ${uiState.originalSize}",
                                fontSize = 11.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Compressed: ${uiState.compressedSize}",
                                fontSize = 11.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Capture Photo Button
                Button(
                    onClick = onNavigateToCamera,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x5ECDDC39)
                    )
                ) {

                    Text(
                        text = "Capture Photo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        var notes by remember { mutableStateOf("") }

        // Field Notes Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(7.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0XFF0FF44403B)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Field Notes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0XFFF8FAFC)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = { viewModel.updateNotes(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Notes",
                            fontSize = 14.sp,
                            color = Color(0XFFF8FAFC)
                        )
                    },
                    textStyle = TextStyle(
                        color = Color.White
                    ),
                    minLines = 4,
                    maxLines = 10,
                    shape = RoundedCornerShape(7.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Capture Photo Button
        Button(
            onClick = {
                coroutineScope.launch {
                    viewModel.saveReport {
                        onReportSaved()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x5ECDDC39)
            ),


        ) {
            if (uiState.isSaving) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Saving...",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    text = "Save Report",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(Modifier.height(25.dp))
    }
}