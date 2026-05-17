package com.example.weatherapp.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Error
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.weatherapp.util.DateFormatter
import com.example.weatherapp.util.FileSizeFormatter
import com.example.weatherapp.viewmodel.SavedReportsViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
//@Preview(showBackground = true)
fun SaveReportScreen2(
    onNavigateBack: () -> Unit,
    viewModel: SavedReportsViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var totalWeatherReport by remember { mutableStateOf("") }

    val systemUiController = rememberSystemUiController()

    SideEffect {

        systemUiController.setStatusBarColor(
            color = Color(0XFF21BCFF),
            darkIcons = false
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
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

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = "$totalWeatherReport report stored locally",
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

        Spacer(Modifier.height(25.dp))



        when (uiState) {
            is SavedReportsUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is SavedReportsUiState.Reports -> {
                val reports = (uiState as SavedReportsUiState.Reports).reports

                totalWeatherReport = reports.size.toString()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(0.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(reports) { report ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(7.dp))
                                .background(
                                    color = Color(0xFF44403B)
                                )
                                .padding(
                                    vertical = 5.dp,
                                    horizontal = 10.dp
                                )
                        ) {
                            Column(
                                modifier = Modifier.wrapContentWidth(),
                                verticalArrangement = Arrangement.Center
                            ) {

                                Spacer(Modifier.height(12.dp))

                                val context = LocalContext.current

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                        .height(200.dp)
                                        .clip(shape = RoundedCornerShape(12.dp))
                                        .background(color = Color(0XFF0C0A09)),

                                    ) {
                                    Image(
                                        painter = rememberAsyncImagePainter(
                                            ImageRequest.Builder(context)
                                                .data(report.compressedImagePath)
                                                .build()
                                        ),
                                        contentDescription = "Report image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }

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
                                            "${report.cityName}",
                                            style = TextStyle(
                                                color = Color(0XFFF8FAFC),
                                                fontWeight = FontWeight.Bold
                                            )
                                        )

                                        Spacer(Modifier.height(5.dp))

                                        Text(
                                            "${report.condition}",
                                            style = TextStyle(
                                                color = Color(0XFFF8FAFC),
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 10.sp
                                            )
                                        )

                                        Spacer(Modifier.height(5.dp))

                                        Text(
                                            "${report.timestamp}",
                                            style = TextStyle(
                                                color = Color(0XFFF8FAFC),
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 10.sp
                                            )
                                        )
                                    }

                                    Box(
                                        modifier = Modifier.wrapContentWidth()
                                            .clip(shape = RoundedCornerShape(5.dp))
                                            .background(color = Color(0xFF66774E))
                                            .padding(horizontal = 5.dp, vertical = 5.dp),
                                    ) {
                                        Text(
                                            text = "${report.temperature}",
                                            style = TextStyle(
                                                color = Color(0XFFF8FAFC)
                                            )
                                        )
                                    }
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
                                            .background(color = Color(0x0FFF9800))
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                    ) {
                                        Column(modifier = Modifier.wrapContentWidth()) {
                                            Text(
                                                text = "Original",
                                                textAlign = TextAlign.Start,
                                                style = TextStyle(
                                                    color = Color(0x9FF9FAFB),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )

                                            Spacer(Modifier.height(12.dp))

                                            Text(
                                                text = "${report.originalSize}",
                                                textAlign = TextAlign.Start,
                                                style = TextStyle(
                                                    color = Color(0XFFE1712B)
                                                )
                                            )
                                        }
                                    }

                                    Box (
                                        modifier = Modifier.weight(1f)
                                            .clip(shape = RoundedCornerShape(12.dp))
                                            .background(color = Color(0x16009688))
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                    ) {
                                        Column(modifier = Modifier.wrapContentWidth()) {
                                            Text(
                                                text = "Compressed",
                                                textAlign = TextAlign.Start,
                                                style = TextStyle(
                                                    color = Color(0x9FF9FAFB),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )

                                            Spacer(Modifier.height(12.dp))

                                            Text(
                                                text = "${report.compressedSize}",
                                                textAlign = TextAlign.Start,
                                                style = TextStyle(
                                                    color = Color(0xFF009688)
                                                )
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (report.notes.isNotBlank()) {
                                        Box(
                                            modifier = Modifier.weight(0.5f)
                                                .clip(shape = RoundedCornerShape(12.dp))
                                                .background(color = Color(0XFF525252))
                                                .padding(horizontal = 4.dp, vertical = 12.dp),
                                        ) {
                                            Text(
                                                modifier = Modifier.fillMaxWidth(),
                                                text = if (report.notes.isNotBlank()) report.notes else "",
                                                textAlign = TextAlign.Center,
                                                style = TextStyle(
                                                    color = Color(0xE8EADFDF)
                                                )
                                            )
                                        }
                                    }

                                    Box (
                                        modifier = Modifier.weight(0.5f)
                                            .clip(shape = RoundedCornerShape(12.dp))
                                            .padding(horizontal = 4.dp, vertical = 12.dp),
                                    ) {

                                    }
                                }

                                Spacer(Modifier.height(15.dp))
                            }
                        }
                    }
                }
            }

            is SavedReportsUiState.Empty -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CloudOff,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No saved reports yet", fontSize = 16.sp)
                        Text(
                            "Create your first weather report!",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is SavedReportsUiState.Error -> {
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
                            (uiState as SavedReportsUiState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.refresh() }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}