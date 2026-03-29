package com.example.bikerentingapp.screens

import android.R.attr.onClick
import android.R.id.input
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bikerentingapp.R
import com.example.bikerentingapp.model.Bike
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.model.BikeSize

@Composable
fun DetailScreen(
    selectedCategory: BikeCategory,
    powerType: Int,
    powerTypeGroup: List<String>,
    onPowerTypeGroupChange: (String) -> Unit,
    shownBikeList: List<Bike>,
    selectedBike: Bike,
    onBikeChoiceChange: (Bike) -> Unit,
    recommendedSize: BikeSize,
    shownBikeSizeList: List<BikeSize>,
    selectedBikeSize: BikeSize,
    onBikeSizeChange: (BikeSize) -> Unit,
    onHomeClicked: () -> Unit,
    onNextButtonClicked: () -> Unit,
    onPreviousButtonClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){

        Text(
            text = selectedCategory.toString(),
            fontSize = 30.sp,
            modifier = Modifier.padding(20.dp)
        )

        Text(
            text = stringResource(R.string.detail),
            fontSize = 20.sp
        )

        // Radio Buttons
        Row() {
            RadioButtonGroup(
                selectedOption =
                    when (powerType) {
                        1 -> "Non-Electrical"
                        2 -> "Electrical"
                        else -> "All"
                    },
                options = powerTypeGroup,
                onOptionSelected = { option -> onPowerTypeGroupChange(option)}
            )
        }

        // Lazy column for showing bikes
        LazyColumn {
            items(shownBikeList) { bike ->
                Row(modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .border(width = 1.dp, color = Color.Gray)
                    .padding(10.dp)
                    .clickable(
                        onClick = {
                            onBikeChoiceChange(bike)
                        }
                    )
                ) {
                    Text(
                        text = " ${bike.brand.name}, ${bike.brandModel} (${bike.brand.country})",
                        fontSize = 20.sp,
                        style = if (selectedBike == bike) {
                            TextStyle(textDecoration = TextDecoration.Underline)
                        } else {
                            TextStyle(textDecoration = TextDecoration.None)
                        }
                    )
                }
            }
        }

        // Recommend size:
        Text(
            text = stringResource(R.string.recommended_size_based_on_your_height),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(20.dp)
        )

        if (selectedCategory != BikeCategory.KidsBike) {
            Text(
                text = "Frame: ${recommendedSize.frameSizeFrom} - ${recommendedSize.frameSizeTo} cm " + "(${recommendedSize.label})",
                fontSize = 18.sp
            )
        } else {
            Text(
                text = "Wheel: ${recommendedSize.wheelSize}\"." +
                        "Age: ${recommendedSize.ageFrom} - ${recommendedSize.ageTo} år." +
                        "Height: ${recommendedSize.heightFrom} - ${recommendedSize.heightTo} cm.",
                fontSize = 18.sp
            )
        }


        // Dropdown menu for size
        BikeSizeDropdownMenu(
            modifier = Modifier,
            selectedCategory = selectedCategory,
            selectedOption = selectedBikeSize,
            options = shownBikeSizeList,
            onOptionSelected = onBikeSizeChange)


        // Navigation buttons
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
                    .weight(1f)
                    .testTag("detailNextButton"),
                onClick = onNextButtonClicked
            ) {
                Text(stringResource(R.string.next))
            }
        }
    }
}

@Composable
fun BikeSizeDropdownMenu(
    modifier: Modifier = Modifier,
    selectedCategory: BikeCategory,
    selectedOption: BikeSize,
    options: List<BikeSize>,
    onOptionSelected: (BikeSize) -> Unit
) {
    var expanded by remember { mutableStateOf(false)}

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(color = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row() {
            IconButton(onClick = {
                expanded = !expanded }
            ) {
                Text(
                    text = if (expanded) "▲" else "▼",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (selectedCategory != BikeCategory.KidsBike) {
                Text(
                    text = stringResource( R.string.frame_size_cm, selectedOption.frameSizeFrom, selectedOption.frameSizeTo, selectedOption.label ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expanded = !expanded
                        }
                        .padding(start = 0.dp, top = 12.dp, bottom = 12.dp)
                )
            } else {
                Text(
                    text = stringResource(
                        R.string.wheel_age_r_height_cm,
                        selectedOption.wheelSize,
                        selectedOption.ageFrom,
                        selectedOption.ageTo,
                        selectedOption.heightFrom,
                        selectedOption.heightTo
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expanded = !expanded
                        }
                        .padding(start = 0.dp, top = 12.dp, bottom = 12.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        if (selectedCategory != BikeCategory.KidsBike) {
                            Text(
                                text = stringResource( R.string.frame_size_cm, option.frameSizeFrom, option.frameSizeTo, option.label ),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 0.dp, top = 12.dp, bottom = 12.dp)
                            )
                        } else {
                            Text(
                                text = stringResource(
                                    R.string.wheel_age_r_height_cm,
                                    option.wheelSize,
                                    option.ageFrom,
                                    option.ageTo,
                                    option.heightFrom,
                                    option.heightTo
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 0.dp, top = 12.dp, bottom = 12.dp)
                            )
                        }
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}