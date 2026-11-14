package com.example.note.ui.composables

import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.*
import androidx.compose.ui.unit.*
import androidx.compose.material3.*

@Composable
fun NoteCard(title:String,content:String,modifier:Modifier=Modifier){
    Card(modifier=Modifier,colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.secondary),shape= RoundedCornerShape(15.dp),border=BorderStroke(1.dp,MaterialTheme.colorScheme.onSecondary)){
    }
}
