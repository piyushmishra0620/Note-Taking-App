package com.example.note.ui.composables

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.*
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import com.example.note.data.local.entities.Todos
import com.example.note.ui.theme.*
import com.example.note.viewmodels.TodoViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoBottomSheet(
    modifier: Modifier = Modifier,
    todoViewModel: TodoViewModel = viewModel(),
    bottomSheetState: SheetState,
    initialTodo: String = "",
    initialDeadline: Long = System.currentTimeMillis(),
    initialStatus: Float = 0f,
    id: Int? = null
) {
    var todo by rememberSaveable {
        mutableStateOf(initialTodo)
    }
    var deadline by rememberSaveable {
        mutableStateOf<Long?>(initialDeadline)
    }
    var status by rememberSaveable {
        mutableFloatStateOf(initialStatus)
    }

    ModalBottomSheet(
        sheetState = bottomSheetState,
        onDismissRequest = { todoViewModel.toggleBottomSheet(false) },
        modifier = modifier.fillMaxWidth().padding(top=15.dp,start=15.dp,end=15.dp,bottom=25.dp),
        containerColor = MaterialTheme.colorScheme.background,
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (id == null) "New Todo" else "Edit Todo",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Todo: ",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                TextField(
                    value = todo,
                    onValueChange = { todo = it },
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color(0xFFFFB300),
                        selectionColors = TextSelectionColors(
                            handleColor = MaterialTheme.colorScheme.surfaceTint,
                            backgroundColor = MaterialTheme.colorScheme.surfaceTint
                        )
                    ),
                    modifier = Modifier.border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(15.dp))
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Deadline: ",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            DatePickerField(
                deadline = deadline,
                onDeadlineSelected = { deadline = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status: ",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = status,
                    onValueChange = { status = it },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFFC107),
                        activeTrackColor = Color(0xFFFFC107),
                        inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${(status * 100).toInt()} %",
                    fontWeight = FontWeight.Bold,
                    color=MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Button(
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(20.dp),
                onClick = {
                    val finalDeadline = deadline ?: System.currentTimeMillis()
                    if (todo.trim() != initialTodo || deadline != initialDeadline || status != initialStatus) {
                        if (id == null) {
                            todoViewModel.insertTodo(
                                Todos(
                                    todo = todo,
                                    createdAt = System.currentTimeMillis(),
                                    deadline = finalDeadline,
                                    status = status
                                )
                            )
                        } else {
                            todoViewModel.updateTodo(
                                Todos(
                                    id = id,
                                    todo = todo,
                                    createdAt = System.currentTimeMillis(),
                                    deadline = finalDeadline,
                                    status = status
                                )
                            )
                        }
                    }
                    todoViewModel.toggleBottomSheet(false)
                },
                enabled = (todo.trim() != initialTodo || deadline != initialDeadline || status != initialStatus) && todo.isNotBlank(),
                shape = ButtonDefaults.shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceTint,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceTint.copy(alpha = 0.3f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            ) {
                if (id == null) {
                    Text("Add", fontWeight = FontWeight.Normal, fontSize = 13.sp, textAlign = TextAlign.Center)
                } else {
                    Text(text = "Edit", fontWeight = FontWeight.Normal, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun DatePickerField(deadline: Long?, onDeadlineSelected: (Long?) -> Unit) {
    var showDatePicker by remember {
        mutableStateOf(false)
    }
    val dateFormat = remember {
        SimpleDateFormat("dd/MM/yy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
    Box {
        OutlinedTextField(
            value = dateFormat.format(Date(deadline ?: System.currentTimeMillis())),
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Select Date")
                }
            },
            modifier = Modifier.fillMaxWidth().border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(15.dp))
        )
        Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
    }
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = deadline ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeadlineSelected(datePickerState.selectedDateMillis)
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) {
                    Text(text = "OK",color=MaterialTheme.colorScheme.onSurface,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Cancel",color=MaterialTheme.colorScheme.onSurface,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                }
            },colors=DatePickerDefaults.colors()
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    headlineContentColor = MaterialTheme.colorScheme.onSurface,
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    selectedDayContentColor = MaterialTheme.colorScheme.onSurface,
                    dayContentColor = MaterialTheme.colorScheme.onSurface,
                    todayContentColor = MaterialTheme.colorScheme.onSurface,
                    todayDateBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
