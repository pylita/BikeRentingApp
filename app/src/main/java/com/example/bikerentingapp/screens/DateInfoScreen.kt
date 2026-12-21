package com.example.bikerentingapp.screens

import android.R.attr.text
import android.app.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikerentingapp.R
import com.example.bikerentingapp.ui.screens.BikeRentalUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun DateInfoScreen(
    uiState: BikeRentalUiState,
    onDateChange: (Date) -> Unit,
    onDurationChange: (Int) -> Unit,
    ageGroup: List<String>,
    onAgeGroupChange: (String) -> Unit,
    onAgeChange: (Int) -> Unit,
    onHeightChange: (Int) -> Unit,
    onHomeClicked: () -> Unit,
    onNextButtonClicked: () -> Unit,
    onPreviousButtonClicked: () -> Unit
) {

    val dateFormatter = remember {
        SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = stringResource(R.string.date_info),
            fontSize = 30.sp,
            modifier = Modifier.padding(20.dp)
        )
        Text(
            text = stringResource(R.string.rent_from_date),
            fontSize = 20.sp
        )
        DateSelector(modifier = Modifier, true, dateFormatter, initialDate = uiState.customerSelection.startDate, onDateSelected = { newDate -> onDateChange(newDate)} )

        // Number of Days input field:
        OutlinedTextField(
            value = if (uiState.customerSelection.numberOfDays == 0) "" else uiState.customerSelection.numberOfDays.toString(),
            onValueChange = { input ->
                if (input.isEmpty()) {
                    onDurationChange(0)
                } else {
                    val num = input.toIntOrNull()
                    if (num != null) {
                        onDurationChange(num)
                    }
                }
            },
            label = { Text(stringResource(R.string.number_of_days)) },
            modifier = Modifier
                .padding(16.dp)
                .testTag("numOfDaysField")
        )
        // Radio buttons:
        // Show age input field when Kid is chosen
        Row() {
            RadioButtonGroup(
                selectedOption = if (uiState.customerSelection.isAdult) "Adult" else "Child",
                options = ageGroup,
                onOptionSelected = { option -> onAgeGroupChange(option)}
            )
        }

        // Age input field for kids:
        if (!uiState.customerSelection.isAdult) {
            OutlinedTextField(
                value = if (uiState.customerSelection.age == 0) "" else uiState.customerSelection.age.toString(),
                onValueChange = { input ->
                    if (input.isEmpty()) {
                        onAgeChange(0)
                    } else {
                        val num = input.toIntOrNull()
                        if (num != null) {
                            onAgeChange(num)
                        }
                    } },
                label = { Text(stringResource(R.string.age_in_year)) },
                modifier = Modifier.padding(16.dp)
            )
        }
        // Height input field:
        OutlinedTextField(
            value = if (uiState.customerSelection.height == 0) "" else uiState.customerSelection.height.toString(),
            onValueChange = { input ->
                if (input.isEmpty()) {
                    onHeightChange(0)
                } else {
                    val num = input.toIntOrNull()
                    if (num != null) {
                        onHeightChange(num)
                    }
                }
            },
            label = { Text(stringResource(R.string.height_in_cm))},
            modifier = Modifier.padding(16.dp)
        )
        // Nav buttons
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
                    .testTag("dateInfoNextButton"),
                onClick = onNextButtonClicked
            ) {
                Text(stringResource(R.string.next))
            }
        }
    }
}

@Composable
fun DateSelector(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    formatter: SimpleDateFormat,
    initialDate: Date,
    onDateSelected: (date: Date) -> Unit
) {
    val context = LocalContext.current
    val calendar = remember(initialDate) {
        Calendar.getInstance().apply { time = initialDate} }

    //var selectedDate by remember { mutableStateOf(calendar.time) }
    val datePickerDialog = remember(initialDate) {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                //calendar.set(year, month, dayOfMonth) //change here!!
                //val newDate = calendar.time
                //selectedDate = newDate
                //onDateSelected(newDate)
                val pickedCalender = Calendar.getInstance()
                pickedCalender.set(year, month, dayOfMonth)
                onDateSelected(pickedCalender.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).also {
            it.datePicker.minDate = System.currentTimeMillis()
        }
    }

    Row(
        modifier = Modifier
            .clickable(enabled) { datePickerDialog.show() }
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            color = if (enabled) Color.Black else Color.Gray,
            text = formatter.format(initialDate),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = { datePickerDialog.show() },
            enabled = enabled
        ) {
            Icon(
                painter = painterResource(android.R.drawable.ic_menu_today),
                tint = Color.Black,
                contentDescription = stringResource(R.string.choose_date)
            )
        }
    }

}

@Composable
fun RadioButtonGroup(
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    options.forEach { option ->
        Row(
            modifier = Modifier.clickable(onClick = { onOptionSelected(option) }),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            RadioButton(
                selected = selectedOption == option,
                onClick = { onOptionSelected(option) }
            )
            Text(text= option)
        }
    }
}

