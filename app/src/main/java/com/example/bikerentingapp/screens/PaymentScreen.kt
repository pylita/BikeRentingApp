package com.example.bikerentingapp.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.example.bikerentingapp.R

@Composable
fun PaymentScreen(
    priceTotal: Double,
    onHomeClicked: () -> Unit,
    onPayButtonClicked: () -> Unit,
    onPreviousButtonClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = stringResource(R.string.payment),
            fontSize = 30.sp
        )

        Button(
            modifier = Modifier
                .fillMaxWidth(0.75f),
            // the button is enabled when the user makes a selection
            //enabled = selectedValue.isNotEmpty(),
            onClick = onPayButtonClicked
        ) {
            Text(stringResource(R.string.pay_now, priceTotal))
        }
        Button(
            modifier = Modifier
                .fillMaxWidth(0.75f),
            // the button is enabled when the user makes a selection
            //enabled = selectedValue.isNotEmpty(),
            onClick = onPreviousButtonClicked
        ) {
            Text(stringResource(R.string.previous))
        }
        Button(
            modifier = Modifier
                .fillMaxWidth(0.75f),
            // the button is enabled when the user makes a selection
            //enabled = selectedValue.isNotEmpty(),
            onClick = onHomeClicked
        ) {
            Text(stringResource(R.string.home))
        }
    }
}