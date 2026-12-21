package com.example.bikerentingapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bikerentingapp.R
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.model.BikeSizeAdult
import com.example.bikerentingapp.model.BikeSizeKid
import com.example.bikerentingapp.ui.screens.BikeRentalUiState
import com.example.bikerentingapp.ui.screens.CustomerSelection

@Composable
fun SummaryScreen(
    uiState: BikeRentalUiState,
    onHomeClicked: () -> Unit,
    onNextButtonClicked: () -> Unit,
    onPreviousButtonClicked: () -> Unit
) {
    val selection = uiState.customerSelection
    val bikeWrap = selection.bikeWithBrand

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Summary", fontSize = 30.sp)

        Card(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                SummaryItem(label = "Bike Brand", value = "${bikeWrap?.brand?.name}")
                SummaryItem(label = "Model", value = "${bikeWrap?.bike?.brandModel}")
                SummaryItem(label = "Electric", value = if (bikeWrap?.bike?.electric == true) "Yes" else "No")

                // Polymorphic size display
                val size = selection.bikeSize
                val sizeText = when (size) {
                    is BikeSizeAdult -> "Frame: ${size.frameSizeFrom}-${size.frameSizeTo} cm (${size.label})"
                    is BikeSizeKid -> "Wheel: ${size.wheelSize}\", Age: ${size.ageFrom}-${size.ageTo}"
                    else -> "Not selected"
                }
                SummaryItem(label = "Size", value = sizeText)
                SummaryItem(label = "Start From", value = uiState.customerSelection.startDate.toString() )
                SummaryItem(label = "Duration", value = "${selection.numberOfDays} days")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                SummaryItem(label = "Total Price", value = "$${uiState.priceTotal}", isBold = true)
            }
        }
        //BottomNavRow(onHomeClicked, onPreviousButtonClicked, onNextButtonClicked)
        Row(){
            Button(
                modifier = Modifier
                    .weight(1f),
                onClick = onHomeClicked
            ) {
                Text(stringResource(R.string.home))
            }
            Button(
                modifier = Modifier
                    .weight(1f),
                onClick = onPreviousButtonClicked
            ) {
                Text(stringResource(R.string.previous))
            }
            Button(
                modifier = Modifier
                    .weight(1f),
                onClick = onNextButtonClicked
            ) {
                Text(stringResource(R.string.next))
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, value: String, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, fontWeight = FontWeight.Light)
        Text(
            text = value,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}
