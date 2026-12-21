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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import com.example.bikerentingapp.model.BikeSizeAdult
import com.example.bikerentingapp.model.BikeSizeKid
import com.example.bikerentingapp.model.BikeWithBrand
import com.example.bikerentingapp.ui.screens.BikeRentalUiState

@Composable
fun DetailScreen(
    uiState: BikeRentalUiState,
    powerTypeGroup: List<String>,
    onPowerTypeGroupChange: (String) -> Unit,
    onBikeChoiceChange: (BikeWithBrand) -> Unit,
    onBikeSizeChange: (BikeSize) -> Unit,
    onHomeClicked: () -> Unit,
    onNextButtonClicked: () -> Unit,
    onPreviousButtonClicked: () -> Unit
) {
    val selection = uiState.customerSelection
    val selectedCategory = selection.category

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Category Title (Using the name from the data class)
        Text(
            text = selectedCategory?.name ?: "",
            fontSize = 30.sp,
            modifier = Modifier.padding(20.dp)
        )

        Text(
            text = stringResource(R.string.detail),
            fontSize = 20.sp
        )

        // 2. Power Type Selection (All, Non-Electrical, Electrical)
        Row {
            RadioButtonGroup(
                selectedOption = powerTypeGroup[selection.showBikesOfType],
                options = powerTypeGroup,
                onOptionSelected = onPowerTypeGroupChange
            )
        }

        // 3. Bike List (LazyColumn showing Bikes with their Brands)
        LazyColumn {
            items(uiState.currentBikes) { bikeWrap ->
                val isSelected = selection.bikeWithBrand?.bike?.id == bikeWrap.bike.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .padding(vertical = 4.dp)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                            shape = MaterialTheme.shapes.small
                        )
                        .clickable { onBikeChoiceChange(bikeWrap) }
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${bikeWrap.brand.name} ${bikeWrap.bike.brandModel} (${bikeWrap.brand.country})",
                        fontSize = 18.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Unspecified
                    )
                }
            }
        }

        // 4. Recommended Size Logic
        Text(
            text = stringResource(R.string.recommended_size_based_on_your_height),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )

        uiState.recommendedBikeSize?.let { size ->
            Text(
                text = formatSizeText(size),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        // 5. Size Dropdown Menu
        BikeSizeDropdownMenu(
            options = uiState.currentBikeSizes,
            selectedOption = selection.bikeSize,
            onOptionSelected = onBikeSizeChange
        )

        // 6. Navigation buttons
        Row(modifier = Modifier.padding(16.dp)) {
            Button(modifier = Modifier.weight(1f), onClick = onHomeClicked) {
                Text(stringResource(R.string.home))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(modifier = Modifier.weight(1f), onClick = onPreviousButtonClicked) {
                Text(stringResource(R.string.previous))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                modifier = Modifier.weight(1f).testTag("detailNextButton"),
                onClick = onNextButtonClicked,
                // Optional: Disable if no bike is selected
                enabled = selection.bikeWithBrand != null
            ) {
                Text(stringResource(R.string.next))
            }
        }
    }
}

@Composable
fun BikeSizeDropdownMenu(
    options: List<BikeSize>,
    selectedOption: BikeSize?,
    onOptionSelected: (BikeSize) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .padding(16.dp)
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            )
            .clickable { expanded = !expanded }
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (selectedOption != null) formatSizeText(selectedOption) else "Select a size",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = formatSizeText(option)) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Helper function to format size strings based on whether they are Adult or Kid sizes.
 */
@Composable
private fun formatSizeText(size: BikeSize): String {
    return when (size) {
        is BikeSizeAdult -> {
            stringResource(
                R.string.frame_size_cm,
                size.frameSizeFrom,
                size.frameSizeTo,
                size.label
            )
        }
        is BikeSizeKid -> {
            stringResource(
                R.string.wheel_age_r_height_cm,
                size.wheelSize,
                size.ageFrom,
                size.ageTo,
                size.heightFrom,
                size.heightTo
            )
        }
        else -> "Unknown Size"
    }
}
