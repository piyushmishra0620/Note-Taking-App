package com.example.note.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.border.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*;
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.ui.graphics.*;
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview;
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.note.viewmodels.NoteViewModel
import com.example.note.data.local.entities.Notes
import androidx.navigation3.*
import androidx.navigation3.runtime.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Note(id:Int?,initialTitle:String="",initialContent:String="",createdAt:Long?=null,pinned:Boolean,navBackStack:NavBackStack<NavKey>,viewModel:NoteViewModel= viewModel(),isSelected:Boolean) {
    val formatedDate = remember {
        SimpleDateFormat("dd/MM/yy, HH:mm", Locale.getDefault()).format(Date())
    }
    var title by remember{
        mutableStateOf(initialTitle)
    }
    var content by remember{
        mutableStateOf(initialContent)
    }
    var pinState by rememberSaveable{
        mutableStateOf(pinned)
    }
    BackHandler(enabled=true){
        if(title.trim()!=initialTitle || content.trim()!=initialContent || pinned!=pinState){
            if(id==null)viewModel.insertNote(Notes(title=title,content=content,createdAt=System.currentTimeMillis(),lastUpdated=System.currentTimeMillis(),isPinned=pinState))
            else viewModel.updateNote(Notes(id=id,title=title,content=content,createdAt=createdAt!!,lastUpdated=System.currentTimeMillis(),isPinned=pinState))
        }
        navBackStack.removeLastOrNull()
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(), topBar = {
            var expanded by rememberSaveable {
                mutableStateOf(false)
            }

            AnimatedVisibility(visible=isSelected,enter=fadeIn(animationSpec=tween(durationMillis=300,easing=LinearOutSlowInEasing,delayMillis=100)),exit=fadeOut(animationSpec=tween(durationMillis=300,easing=LinearOutSlowInEasing,delayMillis=100))){
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(onClick={
                            if(title.trim()!=initialTitle || content.trim()!=initialContent || pinned!=pinState){
                                if(id==null)viewModel.insertNote(Notes(title=title,content=content,createdAt=System.currentTimeMillis(),lastUpdated=System.currentTimeMillis(),isPinned=pinState))
                                else viewModel.updateNote(Notes(id=id,title=title,content=content,createdAt=createdAt!!,lastUpdated=System.currentTimeMillis(),isPinned=pinState))
                            }
                            navBackStack.removeLastOrNull()
                        }){
                            Icon(Icons.AutoMirrored.Filled.ArrowBack,contentDescription="",modifier=Modifier.size(28.dp))
                        }
                    },
                    actions = {
                        var pin by rememberSaveable{
                            if(pinned) mutableStateOf("Unpin") else mutableStateOf("Pin")
                        }
                        var pinText by remember{
                            mutableStateOf(pin)
                        }
                        LaunchedEffect(expanded){
                            if(expanded)pinText=pin
                        }
                        Spacer(modifier = Modifier.weight(2.5f))
                        IconButton(onClick = {
                            if(title.trim()!=initialTitle || content.trim()!=initialContent || pinned!=pinState){
                                if(id==null)viewModel.insertNote(Notes(title=title,content=content,createdAt=System.currentTimeMillis(),lastUpdated=System.currentTimeMillis(),isPinned=pinState))
                                else viewModel.updateNote(Notes(id=id,title=title,content=content,createdAt=createdAt!!,lastUpdated=System.currentTimeMillis(),isPinned=pinState))
                            }
                            navBackStack.removeLastOrNull()
                        },Modifier.clip(RoundedCornerShape(8.dp)).border(1.dp,Color.Transparent,RoundedCornerShape(8.dp))) {
                            Text("Save",fontWeight=FontWeight.Bold,fontSize=17.sp)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = {}) {
                            Icon(Icons.Filled.Share, contentDescription = "", modifier = Modifier.size(28.dp))
                        }
                        IconButton(onClick = { expanded = !(expanded) }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "", modifier = Modifier.size(28.dp))
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            offset = DpOffset(x = (-12).dp, y = 0.dp),
                            modifier = Modifier.padding(end = 6.dp, start = 6.dp).size(180.dp,163.dp),
                            shadowElevation = 6.dp,
                            border = BorderStroke(3.dp, MaterialTheme.colorScheme.onTertiary),
                            shape = RoundedCornerShape(10.dp),
                            containerColor = MaterialTheme.colorScheme.background
                        ) {
                            DropdownMenuItem(text = {
                                Text(
                                    "Find",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }, onClick = { expanded = false })
                            HorizontalDivider(
                                thickness = 5.dp,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                            DropdownMenuItem(text = {
                                Text(
                                    pinText,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }, onClick = {
                                expanded = false
                                if(pin=="Pin"){
                                    pin="Unpin"
                                    pinState=true
                                }else{
                                    pin="Pin"
                                    pinState=false
                                }
                            })
                            HorizontalDivider(
                                thickness =5.dp,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                            DropdownMenuItem(text = {
                                Text(
                                    "Edit",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }, onClick = { expanded = false })
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ), scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(visible=isSelected,modifier=Modifier,enter=fadeIn(animationSpec=tween(durationMillis=300,delayMillis=0,easing=LinearOutSlowInEasing)),exit=fadeOut(animationSpec=tween(durationMillis=100,delayMillis=0,easing=LinearOutSlowInEasing))){
                BottomAppBar(
                    modifier=Modifier.height(115.dp).padding(bottom=15.dp,start=55.dp,end=55.dp,top=25.dp).navigationBarsPadding().clip(RoundedCornerShape(40.dp)).border(1.dp,MaterialTheme.colorScheme.onSecondary,shape=RoundedCornerShape(40.dp)).dropShadow(shape= RoundedCornerShape(20.dp),shadow=Shadow(radius=5.dp,spread=1.dp,color=Color.Black,offset=DpOffset(x=3.dp,y=3.dp))),
                    actions={
                        Row(verticalAlignment=Alignment.CenterVertically){
                            Spacer(modifier=Modifier.weight(0.1f))
                            IconButton(onClick={}){
                                val colors=listOf(Color(0xFFB84DEB),
                                    Color(0xFFE65BAF),
                                    Color(0xFFFF795D),
                                    Color(0xFFFF9B45),
                                    Color(0xFFB6DC4D),
                                    Color(0xFFB6DC4D),
                                    Color(0xFF22CDAA),
                                    Color(0xFF26A9E8),
                                    Color(0xFF4384ED)
                                )
                                Box(modifier=Modifier.size(24.dp).graphicsLayer{compositingStrategy=CompositingStrategy.Offscreen}.drawWithCache{
                                    val brush=Brush.linearGradient(
                                        colors=colors,
                                        start=Offset(0f,size.height),
                                        end=Offset(size.width,0f)
                                    )
                                    onDrawWithContent{
                                        drawContent()
                                        drawRect(brush=brush,blendMode=BlendMode.SrcIn)
                                    }
                                }){
                                    Icon(Icons.Rounded.AutoFixHigh,contentDescription="Edit Note",modifier=Modifier.fillMaxSize(),tint=Color.White)
                                }
                            }
                            Spacer(modifier=Modifier.weight(0.1f))
                            IconButton(onClick={}){
                                val colors=listOf(Color(0xFFB84DEB),
                                    Color(0xFFE65BAF),
                                    Color(0xFFFF795D),
                                    Color(0xFFFF9B45),
                                    Color(0xFFB6DC4D),
                                    Color(0xFFB6DC4D),
                                    Color(0xFF22CDAA),
                                    Color(0xFF26A9E8),
                                    Color(0xFF4384ED)
                                )
                                    Box(modifier=Modifier.size(24.dp).graphicsLayer{compositingStrategy=CompositingStrategy.Offscreen}.drawWithCache{
                                        val brush=Brush.linearGradient(
                                            colors=colors,
                                            start=Offset(0f,size.height),
                                            end=Offset(size.width,0f)
                                        )
                                        onDrawWithContent{
                                            drawContent()
                                            drawRect(brush=brush,blendMode=BlendMode.SrcIn)
                                        }
                                    }){
                                        Icon(Icons.Rounded.AutoAwesome,contentDescription="Summarization",modifier=Modifier.size(24.dp))
                                    }
                            }
                            Spacer(modifier=Modifier.weight(0.1f))
                            IconButton(onClick={}){
                                Icon(Icons.Filled.KeyboardVoice,contentDescription="voice",modifier=Modifier.size(24.dp))
                            }
                            Spacer(modifier=Modifier.weight(0.1f))
                            IconButton(onClick={}){
                                Icon(Icons.Filled.ControlPoint,contentDescription="visuals",modifier=Modifier.size(24.dp))
                            }
                            Spacer(modifier=Modifier.weight(0.1f))
                        }
                    },
                    contentColor=MaterialTheme.colorScheme.onSurface,
                    containerColor=MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        floatingActionButton = {}
    ) { paddingValue ->
        Column(modifier=Modifier.padding(paddingValue)){
            Box(Modifier.fillMaxWidth().padding(top=3.dp,bottom=3.dp,start=18.dp)){
                Text("$formatedDate | Default Notebook",fontSize=12.sp,fontWeight=FontWeight.Normal,color=MaterialTheme.colorScheme.outline)
            }
            Spacer(Modifier.width(5.dp))
            TextField(value=title,onValueChange={title=it},modifier=Modifier.fillMaxWidth(),textStyle=TextStyle(fontSize=25.sp,fontWeight=FontWeight.SemiBold),placeholder={Text("Title",color=MaterialTheme.colorScheme.tertiaryContainer,fontSize=25.sp,fontWeight=FontWeight.SemiBold)},colors=TextFieldDefaults.colors(unfocusedContainerColor=Color.Transparent,focusedContainerColor=Color.Transparent,focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent,cursorColor=Color(
                0xFFFFB300
            ),selectionColors=TextSelectionColors(handleColor=MaterialTheme.colorScheme.surfaceTint,backgroundColor=MaterialTheme.colorScheme.surfaceTint)))
            TextField(value=content,onValueChange={content=it},Modifier.fillMaxWidth().offset(y=(-16).dp),textStyle=TextStyle(fontSize=18.sp,fontWeight=FontWeight.Normal),colors=TextFieldDefaults.colors(unfocusedContainerColor=Color.Transparent,focusedContainerColor=Color.Transparent,focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent,cursorColor=Color(0xFFFFB300),selectionColors= TextSelectionColors(handleColor=MaterialTheme.colorScheme.surfaceTint,backgroundColor=MaterialTheme.colorScheme.surfaceTint)))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotePreview() {
    Note(id=0,initialTitle="Note",initialContent="This is Note Page",createdAt=System.currentTimeMillis(),pinned=true,rememberNavBackStack(),viewModel(),true);
}
