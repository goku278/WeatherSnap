package com.example.weatherapp.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatherapp.viewmodel.WeatherViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.delay

@Composable
//@Preview(showBackground = true)
fun WeatherSnap2(
    onNavigateToCreateReport: (String, Double, Double) -> Unit,
    onNavigateToSavedReports: () -> Unit,
    viewModel: WeatherViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    var searchText by remember { mutableStateOf("") }

    val systemUiController = rememberSystemUiController()

    var city by remember { mutableStateOf("") }

    SideEffect {

        systemUiController.setStatusBarColor(
            color = Color(0XFF21BCFF),
            darkIcons = false
        )
    }

    // Debounce search
    LaunchedEffect(city) {
        if (city.isNotEmpty()) {
            delay(500)
            if (city.length > 2) {
                viewModel.searchCities(city)
            }
        }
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
                        text = "WeatherSnap",
                        color = Color(0XFF0C0A09),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        text = "Live weather reports with camera evidence",
                        color = Color(0XFF44403B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }

                Button(
                    onClick = onNavigateToSavedReports,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0XFF192E03),
                        contentColor = Color(0XFFF8FAFC)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Reports",
                        style = TextStyle(
                            color = Color(0XFFD8F999)
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(
                    color = Color(0xFF0A0A0A)
                )
                .padding(
                    vertical = 5.dp,
                    horizontal = 10.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(
                            horizontal = 5.dp,
                            vertical = 5.dp
                        ),
                    verticalArrangement = Arrangement.Center
                ) {

                    OutlinedTextField(
                        value = city,
                        onValueChange = { newValue ->
                            city = newValue
                        },
                        enabled = true,
                        supportingText = {
                            if (city.length <= 2 && city.isNotEmpty()) {
                                Text(
                                    text = "Enter more than 2 letters to start city suggestions",
                                    color = Color.Gray
                                )
                            }
                        },
                        label = {
                            Text(
                                text = "City",
                                color = Color.Gray
                            )
                        },

                        placeholder = {
                            Text(
                                text = "Enter city here.",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        },

                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 16.sp
                        ),

                        shape = RoundedCornerShape(7.dp),

                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,

                            focusedBorderColor = Color(0xFF116045),
                            unfocusedBorderColor = Color.Gray,

                            focusedLabelColor = Color(0xFF116045),
                            unfocusedLabelColor = Color.Gray,

                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray,

                            cursorColor = Color.White
                        ),

                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        text = "Enter more than 2 letters to start city suggestions",
                        style = TextStyle(
                            color = Color.Gray
                        )
                    )
                }

                Spacer(Modifier.width(5.dp))

                Column(
                    verticalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            if (city.isNotEmpty() && city.length >= 3) {
                                viewModel.searchCities(city)
                            }
                        },
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0XFFD8F999),
                            contentColor = Color(0XFF57534D)
                        )
                    ) {
                        Text(
                            text = "Search",
                            style = TextStyle(
                                color = Color(0XFF1C1917),
                                fontSize = 12.sp
                            )
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "\n",
                        style = TextStyle(
                            color = Color.Gray
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(25.dp))

        when (uiState) {
            is WeatherUiState.Loading -> {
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
            }

            is WeatherUiState.Suggestions -> {
                val suggestionsState = uiState as WeatherUiState.Suggestions
                if (suggestionsState.suggestions.isNotEmpty()) {
                    LazyColumn (
                        modifier = Modifier.fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .weight(1f)
                    ) {
                        items(suggestionsState.suggestions) { suggestion ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        viewModel.selectCity(suggestion)
                                        searchText = suggestion.name
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0XFFD8F999)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Text(
                                    text = suggestion.name,
                                    modifier = Modifier.padding(16.dp),
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No cities found. Try a different search term.")
                    }
                }
            }

            is WeatherUiState.WeatherLoaded -> {
                val weatherData = (uiState as WeatherUiState.WeatherLoaded).weatherData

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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(
                                        horizontal = 5.dp,
                                        vertical = 5.dp
                                    ),
                                verticalArrangement = Arrangement.Center
                            ) {

                                Text(
                                    text = "${weatherData.cityName}",
                                    style = TextStyle(
                                        color = Color(0XFFF8FAFC),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = "${weatherData.condition}",
                                    style = TextStyle(
                                        color = Color(0x9FF9FAFB)
                                    )
                                )
                            }

                            Spacer(Modifier.width(5.dp))

                            Column(
                                modifier = Modifier.padding(vertical = 15.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier.wrapContentWidth()
                                        .clip(shape = RoundedCornerShape(12.dp))
                                        .background(
                                            color = Color(0XFF178236)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = "${weatherData.temperature}",
                                        style = TextStyle(
                                            color = Color(0XFFF8FAFC),
                                            fontSize = 18.sp
                                        )
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = "",
                                    style = TextStyle(
                                        color = Color.Gray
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
                                    .background(color = Color(0x2A2A9689))
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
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
                                        text = "${weatherData.humidity}",
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(
                                            color = Color(0xFF053F30)
                                        )
                                    )
                                }
                            }

                            Box (
                                modifier = Modifier.weight(1f)
                                    .clip(shape = RoundedCornerShape(12.dp))
                                    .background(color = Color(0x2A2196F3))
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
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
                                        text = "${weatherData.windSpeed}",
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(
                                            color = Color(0x9E05223B)
                                        )
                                    )
                                }
                            }

                            Box (
                                modifier = Modifier.weight(1f)
                                    .clip(shape = RoundedCornerShape(12.dp))
                                    .background(color = Color(0x7CFF9800))
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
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
                                        text = "${weatherData.pressure}",
                                        textAlign = TextAlign.Start,
                                        style = TextStyle(
                                            color = Color(0XFFE1712B)
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Box(modifier = Modifier.fillMaxWidth()
                            .clip(shape = RoundedCornerShape(12.dp))
                            .background(color = Color(0xFF516463))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Report readiness",
                                    style = TextStyle(
                                        color = Color(0XFFE5E7EB)
                                    )
                                )

                                Text(
                                    text = "Camera and Room DB enabled",
                                    style = TextStyle(
                                        color = Color(0XFFE5E7EB)
                                    )
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Box (
                            modifier = Modifier.fillMaxWidth()
                                .clickable {
                                        onNavigateToCreateReport(
                                            weatherData.cityName,
                                            weatherData.latitude,
                                            weatherData.longitude
                                        )
                                }
                                .clip(shape = RoundedCornerShape(35.dp))
                                .background(color = Color(0XFFD8F999))
                                .padding(horizontal = 4.dp, vertical = 12.dp),
                        ) {
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = "Create Report",
                                textAlign = TextAlign.Center,
                                style = TextStyle(
                                    color = Color(0XFF0C0A09)
                                )
                            )
                        }

                        Spacer(Modifier.height(15.dp))
                    }
                }
            }

            is WeatherUiState.Error -> {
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
                            text = (uiState as WeatherUiState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            modifier = Modifier.fillMaxWidth()
                                .clip(shape = RoundedCornerShape(18.dp)),
                            onClick = {
                                if (searchText.isNotEmpty() && searchText.length > 2) {
                                    viewModel.searchCities(searchText)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0XFFD8F999),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Retry",
                                style = TextStyle(
                                    color = Color.Black,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            is WeatherUiState.Initial -> {
                if (searchText.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.LocationCity,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Search for a city to get weather information",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Enter a city name above to begin",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}