package com.example.note.ui.composables

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.material3.*
import androidx.compose.foundation.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import java.util.*
import java.text.SimpleDateFormat
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.*
import com.example.note.data.local.entities.Todos
import com.example.note.ui.theme.fabColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoCard(id:Int?,todo:String, deadline:Long,createdAt:Long, status:Float, editMode:Boolean, todoState:String, modifier:Modifier=Modifier, isSelected:Boolean, onSelectionChanged:(Boolean)->Unit, toggleBottomSheet:(Boolean)->Unit, updateTodo:(Todo: Todos)->Unit, onLongClickHandler:()->Unit, backStack:NavBackStack<NavKey>){
    val formattedDate = remember(deadline){
        SimpleDateFormat("dd/MM/yy, HH:mm",Locale.getDefault()).format(Date(deadline))
    }
    var progress by rememberSaveable{mutableFloatStateOf(status)}
    Card(modifier=modifier.padding(5.dp).animateContentSize(animationSpec=spring(dampingRatio=Spring.DampingRatioMediumBouncy,stiffness= Spring.StiffnessLow)).border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(15.dp)).combinedClickable(enabled=true,onClick={if(editMode)onSelectionChanged(!isSelected) else toggleBottomSheet(true)},onLongClick={onLongClickHandler()}),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.onPrimary),shape=RoundedCornerShape(15.dp)){
        Box(modifier=Modifier.padding(start=12.dp,top=12.dp)){
            androidx.compose.animation.AnimatedVisibility(visible=editMode,enter=fadeIn(animationSpec=tween(200,20,LinearEasing))+scaleIn(animationSpec=tween(200,20,LinearEasing),initialScale = 0.6f),exit=fadeOut(animationSpec=tween(200,20,LinearEasing))+scaleOut(animationSpec=tween(200,20,LinearEasing),targetScale=0.6f)){
                Checkbox(checked=isSelected,onCheckedChange={onSelectionChanged(it)},modifier=Modifier.size(28.dp),colors=CheckboxDefaults.colors(checkmarkColor = MaterialTheme.colorScheme.onSurface, checkedColor =fabColor))
            }
        }
        Box(modifier=Modifier.fillMaxWidth().padding(12.dp)){
            Column(modifier=Modifier.fillMaxWidth()){
                Text(text=todo,fontWeight= FontWeight.Bold,fontSize=16.sp,color=MaterialTheme.colorScheme.onSurface,maxLines=1,overflow= TextOverflow.Ellipsis)
                Spacer(modifier=Modifier.height(4.dp))
                Text(text="Deadline: $formattedDate",fontSize=11.sp,color=MaterialTheme.colorScheme.outline)
                Spacer(modifier=Modifier.height(4.dp))
                Row(modifier=Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Slider(
                        value = progress,
                        onValueChange = {
                            progress = it
                            updateTodo(Todos(id=id!!,todo=todo,createdAt=createdAt,deadline=deadline,status=progress))
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFFFC107),
                            activeTrackColor = Color(0xFFFFC107),
                            inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
                        ),
                        modifier = Modifier.weight(1f).height(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
