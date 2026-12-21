package com.example.bikerentingapp.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bikerentingapp.R
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.ui.screens.BikeRentalUiState

@Composable
fun CategoryScreen(
    uiState: BikeRentalUiState,
    onCategoryChange: (BikeCategory) -> Unit,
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
            text = stringResource(R.string.category),
            fontSize = 30.sp,
            modifier = Modifier.padding(20.dp)
        )

        LazyColumn {
            items(uiState.currentCategories) { bikeCategory ->
                Row(modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .border( width = 1.dp, color = Color.Gray)
                    .padding(10.dp)
                    .clickable(
                        onClick =  {
                            onCategoryChange(bikeCategory)
                        }
                    )
                    ) {
                    Text(
                        text = bikeCategory.name,
                        fontSize = 25.sp,
                        style = if (uiState.customerSelection.category == bikeCategory) {
                            TextStyle(textDecoration = TextDecoration.Underline)
                        } else {
                            TextStyle(textDecoration = TextDecoration.None)
                        }
                    )
                }
            }
        }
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
                    .testTag("categoryNextButton"),
                onClick = onNextButtonClicked
            ) {
                Text(stringResource(R.string.next))
            }
        }
    }
}