package com.example.note.screens

import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.ui.unit.*
import androidx.compose.ui.*
import androidx.paging.compose.*
import androidx.compose.ui.tooling.preview.Preview;
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.border.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.graphics.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.*
import androidx.compose.material3.*;
import androidx.compose.ui.text.*;
import androidx.compose.ui.text.font.*;
import androidx.compose.material.icons.filled.*;
import androidx.compose.foundation.interaction.*;
import androidx.compose.animation.*;
import androidx.compose.animation.core.*;
import androidx.compose.ui.draw.*;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation3.runtime.*
import com.example.note.viewmodels.TodoViewModel
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.note.ui.theme.fabColor
import com.example.note.R
import com.example.note.data.local.entities.Todos as DbTodo
import com.example.note.ui.composables.TodoCard
import com.example.note.ui.composables.TodoBottomSheet
import com.example.note.navigation.Todos
import com.airbnb.lottie.compose.*
import kotlinx.coroutines.*
import androidx.activity.compose.BackHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(backStack:NavBackStack<NavKey>,todoViewModel:TodoViewModel=viewModel(),isSelected:Boolean){
    BackHandler(enabled = todoViewModel.editMode) {
        todoViewModel.toggleEditMode(false)
    }

    val todos:LazyPagingItems<DbTodo> = todoViewModel.todos.collectAsLazyPagingItems()
    var todoLayout by rememberSaveable{
        mutableStateOf("Grid View")
    }
    var sortState by rememberSaveable{
        mutableStateOf("Sort by time created")
    }
    val gridState = rememberLazyStaggeredGridState()
    val listState = rememberLazyListState()
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.woman_searching_for_notes_v1))
    val animatable = rememberLottieAnimatable()
    var hasAnimated by rememberSaveable{
        mutableStateOf(false)
    }
    var isVisible by remember{mutableStateOf(false)}
    LaunchedEffect(todoLayout,sortState){
        isVisible=false
        delay(40)
        isVisible=true
    }
    var bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded=false)
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier=Modifier.fillMaxSize(),
            topBar={
                AnimatedVisibility(visible=isSelected,modifier=Modifier,enter=fadeIn(animationSpec=tween(durationMillis=300,delayMillis=100,easing=LinearOutSlowInEasing)),exit=fadeOut(animationSpec=tween(durationMillis=300,delayMillis=100,easing=LinearOutSlowInEasing))){
                    TopAppBar(
                        title={
                            Text(
                                text = "To-dos",
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp
                            )
                        },
                        actions={
                            var expanded by rememberSaveable{
                                mutableStateOf(false)
                            }
                            var view by rememberSaveable{
                                mutableStateOf("List View")
                            }
                            var text by remember{
                                mutableStateOf(view)
                            }
                            LaunchedEffect(expanded){
                                if(expanded){
                                    text=view
                                }
                            }
                            var sort by rememberSaveable{
                                mutableStateOf("Sort by deadline")
                            }
                            var sortText by remember{
                                mutableStateOf(sort)
                            }
                            LaunchedEffect(expanded){
                                if(expanded){
                                    sortText=sort
                                }
                            }
                            IconButton(onClick={
                                expanded=!(expanded)
                            }){
                                Icon(Icons.Filled.MoreVert,contentDescription="",modifier=Modifier.size(32.dp))
                            }
                            DropdownMenu(
                                expanded=expanded,
                                onDismissRequest={expanded=false},
                                offset=DpOffset(x=(-12).dp,y=0.dp),
                                shadowElevation=6.dp,
                                border=BorderStroke(1.dp,MaterialTheme.colorScheme.onSecondary),
                                shape=RoundedCornerShape(10.dp),
                                modifier=Modifier.background(color=MaterialTheme.colorScheme.secondary).padding(end=8.dp,start=8.dp,bottom=0.dp)
                            ){
                                Column(verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                                    DropdownMenuItem(text={Text(text,color=MaterialTheme.colorScheme.onSurface,fontSize=16.sp,fontWeight=FontWeight.SemiBold)},onClick={
                                        expanded=false
                                        view=if(view=="List View") "Grid View" else "List View"
                                        todoLayout=if(todoLayout=="Grid View") "List View" else "Grid View"
                                    })
                                    HorizontalDivider(thickness=2.dp,color=MaterialTheme.colorScheme.onTertiary)
                                    DropdownMenuItem(text={Text("Edit",color=MaterialTheme.colorScheme.onSurface,fontSize=16.sp,fontWeight=FontWeight.SemiBold)},onClick={
                                        expanded=false
                                        todoViewModel.toggleEditMode(true)
                                    })
                                    HorizontalDivider(thickness=2.dp,color=MaterialTheme.colorScheme.onTertiary)
                                    DropdownMenuItem(text={Text(sortText,color=MaterialTheme.colorScheme.onSurface,fontSize=16.sp,fontWeight=FontWeight.SemiBold)},onClick={
                                        expanded=false
                                        if(sort=="Sort by time created"){
                                            sort="Sort by deadline"
                                            sortState="Sort by time created"
                                            todoViewModel.setSortParam("created")
                                        }else{
                                            sort="Sort by time created"
                                            sortState="Sort by deadline"
                                            todoViewModel.setSortParam("deadline")
                                        }
                                    })
                                }
                            }
                        },
                        colors=TopAppBarDefaults.topAppBarColors(containerColor=Color.Transparent,titleContentColor=MaterialTheme.colorScheme.onSurface,actionIconContentColor=MaterialTheme.colorScheme.onSurface),
                        scrollBehavior=TopAppBarDefaults.pinnedScrollBehavior()
                    )
                }
            }
        ){
            innerPadding->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        enabled = todoViewModel.editMode
                    ) {
                        todoViewModel.toggleEditMode(false)
                    }
            ){
                if(todos.itemCount==0){
                    LaunchedEffect(isSelected,composition,todos.itemCount){
                        val loadedComposition=composition
                        if(isSelected && !hasAnimated && loadedComposition!=null){
                            animatable.snapTo(composition=loadedComposition,progress=0f)
                            animatable.animate(composition,iterations=1)
                            hasAnimated=true
                        }
                    }
                    Column(modifier=Modifier.fillMaxSize(),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
                        LottieAnimation(composition=composition,progress={if(hasAnimated)1f else animatable.progress},modifier=Modifier.size(200.dp))
                        Text(text="No To-dos Yet",fontSize=20.sp,color=MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.Bold)
                    }
                }else{
                    AnimatedVisibility(visible=(todoLayout=="Grid View"),modifier=Modifier.fillMaxSize(),enter=fadeIn()+slideInVertically(),exit=fadeOut()+slideOutVertically()){
                        LazyVerticalStaggeredGrid(state=gridState,columns= StaggeredGridCells.Fixed(2),contentPadding=PaddingValues(10.dp),horizontalArrangement=Arrangement.spacedBy(5.dp),verticalItemSpacing=5.dp,modifier=Modifier.fillMaxSize()){
                            items(count=todos.itemCount,key=todos.itemKey{it.id!!}){index->
                                val todo = todos[index]
                                val staggerDelay = (index*50).coerceAtMost(400)
                                AnimatedVisibility(visible=isVisible,enter=fadeIn(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay))+slideInVertically(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay)){it/3},exit=fadeOut(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay))+slideOutVertically(animationSpec=tween(durationMillis=300)){it/3},modifier=Modifier.fillMaxWidth().animateItem()){
                                    TodoCard(id=todo!!.id,todo=todo!!.todo,deadline=todo.deadline,createdAt=todo.createdAt,status=todo.status,editMode=todoViewModel.editMode,todoState=todoLayout,modifier=Modifier.fillMaxSize(),isSelected=todoViewModel.selectedTodoIds.contains(todo),onSelectionChanged={isSelected->todoViewModel.toggleSelection(todo)},toggleBottomSheet={todoViewModel.openBottomSheetForEdit(todo)},updateTodo={todoViewModel.updateTodo(it)},onLongClickHandler={todoViewModel.toggleEditMode(true)
                                        todoViewModel.toggleSelection(todo)},backStack=backStack)
                                }
                            }
                        }
                    }
                    AnimatedVisibility(visible=(todoLayout=="List View"),modifier=Modifier.fillMaxSize(),enter=fadeIn()+slideInVertically(),exit=fadeOut()+slideOutVertically()){
                        LazyColumn(state=listState,contentPadding=PaddingValues(10.dp),verticalArrangement=Arrangement.Top,modifier=Modifier.fillMaxSize()){
                            items(count=todos.itemCount,key=todos.itemKey { it.id!! }){index->
                                val todo=todos[index]
                                val staggerDelay = (index*50).coerceAtMost(400)
                                AnimatedVisibility(visible=isVisible,enter=fadeIn(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay))+slideInVertically(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay)){it/3},exit=fadeOut(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay))+slideOutVertically(animationSpec=tween(durationMillis=300)){it/3},modifier=Modifier.fillMaxWidth().animateItem()){
                                    TodoCard(id=todo!!.id,todo=todo!!.todo,deadline=todo.deadline,createdAt=todo.createdAt,status=todo.status,editMode=todoViewModel.editMode,todoState=todoLayout,modifier=Modifier.fillMaxSize(),isSelected=todoViewModel.selectedTodoIds.contains(todo),onSelectionChanged={isSelected->todoViewModel.toggleSelection(todo)},toggleBottomSheet={todoViewModel.openBottomSheetForEdit(todo)},updateTodo={todoViewModel.updateTodo(it)},onLongClickHandler={todoViewModel.toggleEditMode(true)
                                        todoViewModel.toggleSelection(todo)},backStack=backStack)
                                }
                            }
                        }
                    }
                }
                if(todoViewModel.bottomSheet){
                    TodoBottomSheet(
                        modifier = Modifier,
                        todoViewModel = todoViewModel,
                        bottomSheetState = bottomSheetState,
                        initialTodo = todoViewModel.currentTodoToEdit?.todo ?: "",
                        initialDeadline = todoViewModel.currentTodoToEdit?.deadline ?: System.currentTimeMillis(),
                        initialStatus = todoViewModel.currentTodoToEdit?.status ?: 0f,
                        id = todoViewModel.currentTodoToEdit?.id
                    )
                }
            }
        }

        // Overlay Bottom Sheet for Edit Mode (Matching NoteScreen)
        AnimatedVisibility(
            visible = todoViewModel.editMode,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(10f),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(animationSpec = tween(200, delayMillis = 20, easing = LinearOutSlowInEasing), targetOffsetY = { it }) + fadeOut(animationSpec = tween(200, delayMillis = 20, easing = LinearOutSlowInEasing))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onSecondary,
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {},
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 12.dp,
                shadowElevation = 12.dp,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 12.dp, horizontal = 16.dp)
                ) {
                    CompositionLocalProvider(LocalRippleConfiguration provides null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val selectedCount = todoViewModel.selectedTodoIds.size
                            val isSingleSelected = selectedCount == 1
                            val hasSelection = selectedCount > 0

                            Button(
                                onClick = {
                                    val todo = todoViewModel.selectedTodoIds.firstOrNull()
                                    if (todo != null) {
                                        todoViewModel.openBottomSheetForEdit(todo)
                                        todoViewModel.toggleEditMode(false)
                                    }
                                },
                                enabled = isSingleSelected,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    disabledContentColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit")
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Edit")
                            }

                            Button(
                                onClick = {
                                    todoViewModel.deleteTodos(todoViewModel.selectedTodoIds.toList())
                                    todoViewModel.toggleEditMode(false)
                                },
                                enabled = hasSelection,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    disabledContentColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete")
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground=true)
@Composable
fun TodoScreenPreview(){
    TodoScreen(backStack=rememberNavBackStack(Todos),viewModel(),true)
}
