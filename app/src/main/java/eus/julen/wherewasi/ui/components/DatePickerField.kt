package eus.julen.wherewasi.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eus.julen.wherewasi.ui.theme.WhereWasIBlue
import eus.julen.wherewasi.ui.theme.WhereWasIInk
import eus.julen.wherewasi.ui.theme.WhereWasIMuted
import eus.julen.wherewasi.ui.theme.WhereWasISage
import eus.julen.wherewasi.ui.theme.WhereWasIWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val showDialog = remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    Column(modifier = modifier) {
        FormLabel(label)

        Box(modifier = Modifier.fillMaxWidth()) {
            CustomTextField(
                value = value,
                onValueChange = {},
                placeholder = "dd/mm/aaaa",
                readOnly = true
            )

            // Capa invisible superior para interceptar el tap y abrir el DatePicker
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showDialog.value = true }
            )
        }
    }

    if (showDialog.value) {
        DatePickerDialog(
            onDismissRequest = { showDialog.value = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }
                        onDateSelected(sdf.format(Date(millis)))
                    }
                    showDialog.value = false
                }) {
                    Text("OK", color = WhereWasIBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog.value = false }) {
                    Text("Cancelar", color = WhereWasIMuted)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun FormLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = WhereWasIMuted,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = WhereWasIMuted, fontSize = 13.sp) },
        singleLine = true,
        readOnly = readOnly,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = WhereWasIWhite,
            unfocusedContainerColor = WhereWasIWhite,
            focusedBorderColor = WhereWasIBlue,
            unfocusedBorderColor = WhereWasISage,
            focusedTextColor = WhereWasIInk,
            unfocusedTextColor = WhereWasIInk
        ),
        modifier = modifier.fillMaxWidth()
    )
}