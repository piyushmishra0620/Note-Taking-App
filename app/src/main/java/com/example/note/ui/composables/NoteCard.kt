package com.example.note.ui.composables

import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation3.runtime.*
import java.util.*
import java.text.SimpleDateFormat
import com.example.note.navigation.*

@Composable
fun NoteCard(
    id:Int,
    title: String,
    content: String,
    editState: String,
    time: Long,
    pinned:Boolean,
    state: String,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    onSelectionChanged: (Boolean) -> Unit,
    onLongClickHandler: ()-> Unit,
    backStack:NavBackStack<NavKey>
){
    val formattedData = remember(time){
        SimpleDateFormat("dd/MM/yy, HH:mm", Locale.getDefault()).format(Date(time))
    }
    Card(
        modifier = modifier
            .padding(5.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.onSecondary, RoundedCornerShape(15.dp))
            .combinedClickable(enabled=true,onClick={
                if(editMode)onSelectionChanged(!isSelected)
                else backStack.add(Note(id,title,content,time,pinned))
            },onLongClick={onLongClickHandler()}),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary),
        shape = RoundedCornerShape(15.dp)
    ){
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ){
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (editMode) 36.dp else 0.dp)
            ){
                if(title.isNotBlank()){
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                if(content.isNotBlank()){
                    if(title.isBlank()){
                        Text(
                            text = content,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = content,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = formattedData,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Box(
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = editMode,
                    enter = fadeIn() + scaleIn(initialScale = 0.6f),
                    exit = fadeOut() + scaleOut(targetScale = 0.6f)
                ){
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onSelectionChanged(it) },
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
