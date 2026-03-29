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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bikerentingapp.R
import com.example.bikerentingapp.model.BikeCategory
import com.example.bikerentingapp.ui.screens.CustomerSelection

@Composable
fun SummaryScreen(
    customerSelection: CustomerSelection,
    priceTotal: Double,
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
            text = stringResource(R.string.summary),
            fontSize = 30.sp
        )
        Text(
            text = stringResource(R.string.control_your_choice_before_you_go_to_payment),
            fontSize = 18.sp
        )

        Box(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(0.9f)
                .background(color = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column (
                modifier = Modifier
                    .padding(5.dp)
                    .fillMaxWidth(0.9f)
            ){
                Column (
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(0.9f)
                ) {
                    Text(
                        text = stringResource(R.string.bike_brand),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = customerSelection.bike.brand.name,
                        fontSize = 15.sp
                    )
                }
                Column (
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(0.9f)
                ){
                    Text(
                        text = stringResource(R.string.model),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = customerSelection.bike.brandModel,
                        fontSize = 15.sp
                    )
                }
                Column (
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(0.9f)
                ) {
                    Text(
                        text = stringResource(R.string.electric),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = customerSelection.bike.electric.toString(),
                        fontSize = 15.sp
                    )
                }
                Column (
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(0.9f)
                ) {
                    Text(
                        text = stringResource(R.string.size),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (customerSelection.category != BikeCategory.KidsBike) {
                        Text(
                            text = stringResource(
                                R.string.frame_size_cm,
                                customerSelection.bikeSize.frameSizeFrom,
                                customerSelection.bikeSize.frameSizeTo,
                                customerSelection.bikeSize.label ),
                            fontSize = 15.sp
                        )
                    } else {
                        Text(
                            text = stringResource(
                                R.string.wheel_age_r_height_cm,
                                customerSelection.bikeSize.wheelSize,
                                customerSelection.bikeSize.ageFrom,
                                customerSelection.bikeSize.ageTo,
                                customerSelection.bikeSize.heightFrom,
                                customerSelection.bikeSize.heightTo),
                            fontSize = 15.sp
                        )
                    }
                }
                Column (
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(0.9f)
                ) {
                    Text(
                        text = stringResource(R.string.rent_date_from),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = customerSelection.startDate.toString(),
                        fontSize = 15.sp
                    )
                }
                Column(
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(0.9f)
                ) {
                    Text(
                        text = stringResource(R.string.number_of_days),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = customerSelection.numberOfDays.toString(),
                        fontSize = 15.sp
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = Color.Gray)

                Row (
                    modifier = Modifier
                        .padding(5.dp)
                        .fillMaxWidth(0.9f)
                ){
                    Text(
                        text = stringResource(R.string.total_price),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = priceTotal.toString(),
                        fontSize = 15.sp
                    )
                }
            }

        }

        // Navigation Buttons
        Row(){
            Button(
                modifier = Modifier
                    .weight(1f),
                // the button is enabled when the user makes a selection
                //enabled = selectedValue.isNotEmpty(),
                onClick = onHomeClicked
            ) {
                Text(stringResource(R.string.home))
            }
            Button(
                modifier = Modifier
                    .weight(1f),
                // the button is enabled when the user makes a selection
                //enabled = selectedValue.isNotEmpty(),
                onClick = onPreviousButtonClicked
            ) {
                Text(stringResource(R.string.previous))
            }
            Button(
                modifier = Modifier
                    .weight(1f),
                // the button is enabled when the user makes a selection
                //enabled = selectedValue.isNotEmpty(),
                onClick = onNextButtonClicked
            ) {
                Text(stringResource(R.string.next))
            }
        }
    }
}