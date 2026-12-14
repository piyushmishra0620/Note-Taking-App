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
import androidx.compose.ui.text.style.TextOverflow
import java.util.*
import java.text.SimpleDateFormat

@Composable
fun NoteCard(
    title: String,
    content: String,
    editState: String,
    time: Long,
    state: String,
    editMode: Boolean,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onSelectionChanged: (Boolean) -> Unit = {}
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
            .clickable(enabled = editMode) {
                onSelectionChanged(!isSelected)
            },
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
