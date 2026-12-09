package com.example.note.ui.composables

import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import androidx.compose.animation.*
import java.util.*
import java.text.SimpleDateFormat

@Composable
fun NoteCard(title:String,content:String,editState:String,time:Long,state:String,editMode:Boolean,modifier:Modifier=Modifier){
    val formattedData = remember(time){
        SimpleDateFormat("dd/MM/yy, HH:mm",Locale.getDefault()).format(Date(time))
    }
    Card(modifier=Modifier.padding(5.dp).border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(15.dp)),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.secondary),shape= RoundedCornerShape(15.dp)){

    }
}
