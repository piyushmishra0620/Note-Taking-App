package com.example.note.ui.composables

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import java.util.*
import java.text.SimpleDateFormat
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun TodoCard(todo:String,deadline:Long,status:Float,editMode:Boolean,todoState:String,modifier:Modifier=Modifier){
    val formattedDate = remember(deadline){
        SimpleDateFormat("dd/MM/yy, HH:mm",Locale.getDefault()).format(Date(deadline))
    }
    Card(modifier=modifier.padding(5.dp).animateContentSize(animationSpec=spring(dampingRatio=Spring.DampingRatioMediumBouncy,stiffness= Spring.StiffnessLow)).border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(15.dp)).clickable(enabled=editMode){
        onSelectedChanged()
    },colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.secondary),shape=RoundedCornerShape(15.dp)){
        Box(modifier=Modifier.fillMaxWidth().padding(12.dp)){
            Column(modifier=Modifier.fillMaxWidth().padding(start= if(editMode) 36.dp else 0.dp)){
                Text(text=todo,fontWeight= FontWeight.Bold,fontSize=16.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow= TextOverflow.Ellipsis)
                Spacer(modifier=Modifier.height(4.dp))
                Text(text="Deadline: $formattedDate",fontSize=11.sp,color=MaterialTheme.colorScheme.outline)
                Spacer(modifier=Modifier.height(4.dp))
                Box(modifier=Modifier.align(Alignment.TopStart)){

                }
            }
        }
    }
}
