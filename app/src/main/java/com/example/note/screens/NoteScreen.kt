package com.example.note.screens

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.shape.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.*
import androidx.paging.PagingData
import androidx.paging.compose.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import com.example.note.R
import com.example.note.navigation.*
import com.example.note.ui.theme.fabColor
import com.example.note.viewmodels.NoteViewModel
import com.example.note.ui.composables.NoteCard
import com.example.note.data.local.entities.Notes as DbNote
import com.airbnb.lottie.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreen(
    backStack: NavBackStack<NavKey>,
    viewmodel: NoteViewModel = viewModel(),
    isSelected: Boolean
) {
    val notes: LazyPagingItems<DbNote> = viewmodel.notes.collectAsLazyPagingItems()
    var noteLayout by rememberSaveable {
        mutableStateOf("Grid View")
    }
    var sortState by rememberSaveable {
        mutableStateOf("Sort by time created")
    }
    val gridState = rememberLazyStaggeredGridState()
    val listState = rememberLazyListState()
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.woman_searching_for_notes_v1))
    val animatable = rememberLottieAnimatable()
    var hasAnimated by rememberSaveable {
        mutableStateOf(false)
    }
    var isVisible by remember{mutableStateOf(false)}
    LaunchedEffect(noteLayout,sortState){
        isVisible=false
        delay(40)
        isVisible=true
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AnimatedVisibility(
                    visible = isSelected,
                    modifier = Modifier,
                    enter = fadeIn(
                        animationSpec = tween(
                            durationMillis = 300,
                            easing = LinearOutSlowInEasing,
                            delayMillis = 100
                        )
                    ),
                    exit = fadeOut(
                        animationSpec = tween(
                            durationMillis = 300,
                            delayMillis = 100,
                            easing = LinearOutSlowInEasing
                        )
                    )
                ) {
                    TopAppBar(
                        title = {
                            Text(text = "Notes", fontWeight = FontWeight.Bold, fontSize = 25.sp)
                        },
                        actions = {
                            var expanded by rememberSaveable { mutableStateOf(false) }
                            var view by rememberSaveable { mutableStateOf("List View") }
                            var menuText by remember { mutableStateOf(view) }
                            LaunchedEffect(expanded) {
                                if (expanded) {
                                    menuText = view
                                }
                            }
                            var sort by rememberSaveable { mutableStateOf("Sort by time edited") }
                            var sortText by remember { mutableStateOf(sort) }
                            LaunchedEffect(expanded) {
                                if (expanded) {
                                    sortText = sort
                                }
                            }
                            IconButton(onClick = {
                                backStack.add(Search)
                            }) {
                                Icon(
                                    Icons.Filled.Search,
                                    contentDescription = "Search",
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            IconButton(onClick = {
                                expanded = !(expanded)
                            }) {
                                Icon(
                                    Icons.Filled.MoreVert,
                                    contentDescription = "",
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                offset = DpOffset(x = (-12).dp, y = 0.dp),
                                modifier = Modifier
                                    .background(color = MaterialTheme.colorScheme.secondary)
                                    .padding(end = 6.dp, start = 6.dp),
                                shadowElevation = 6.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                DropdownMenuItem(text = {
                                    Text(
                                        "Edit",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }, onClick = {
                                    viewmodel.toggleEditMode(true)
                                    expanded = false
                                })
                                HorizontalDivider(
                                    thickness = 2.dp,
                                    color = MaterialTheme.colorScheme.onTertiary
                                )
                                DropdownMenuItem(text = {
                                    Text(
                                        menuText,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }, onClick = {
                                    expanded = false
                                    view = if (view == "List View") "Grid View" else "List View"
                                    noteLayout = if (noteLayout == "Grid View") "List View" else "Grid View"
                                })
                                HorizontalDivider(
                                    thickness = 2.dp,
                                    color = MaterialTheme.colorScheme.onTertiary
                                )
                                DropdownMenuItem(text = {
                                    Text(
                                        sortText,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }, onClick = {
                                    expanded = false
                                    if (sort == "Sort by time created") {
                                        sort = "Sort by time edited"
                                        sortState = "Sort by time createdAt"
                                        viewmodel.setSortParam("created_at")
                                    } else {
                                        sort = "Sort by time created"
                                        sortState = "Sort by time edited"
                                        viewmodel.setSortParam("last_updated")
                                    }
                                })
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .padding(paddingValues)
                    .clickable(
                        enabled = viewmodel.editMode,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        viewmodel.toggleEditMode(false)
                    }
            ) {
                if (notes.itemCount == 0) {
                    LaunchedEffect(isSelected, composition, notes.itemCount) {
                        val loadedComposition = composition
                        if (isSelected && !hasAnimated && loadedComposition != null) {
                            animatable.snapTo(composition = loadedComposition, progress = 0f)
                            animatable.animate(loadedComposition, iterations = 1)
                            hasAnimated = true
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LottieAnimation(
                            composition = composition,
                            progress = {
                                if (hasAnimated) 1f else animatable.progress
                            },
                            modifier = Modifier.size(200.dp)
                        )
                        Text(
                            text = "No Notes Yet",
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = (noteLayout == "Grid View"),
                        modifier = Modifier,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        LazyVerticalStaggeredGrid(
                            state = gridState,
                            columns = StaggeredGridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 10.dp,
                                end = 10.dp,
                                top = 10.dp,
                                bottom = 90.dp
                            ),
                            horizontalArrangement= Arrangement.spacedBy(5.dp),
                            verticalItemSpacing=5.dp,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                count = notes.itemCount,
                                key = notes.itemKey { note -> note.id }
                            ) { index ->
                                val note = notes[index]
                                if (note != null) {
                                    val staggerDelay = (index*50).coerceAtMost(400)
                                    AnimatedVisibility(
                                        visible=isVisible,
                                        enter=fadeIn(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay))+slideInVertically(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay)){it/3},
                                        exit=fadeOut(animationSpec=tween(durationMillis=300,delayMillis=staggerDelay))+slideOutVertically(animationSpec=tween(durationMillis=300)){it/3},
                                        modifier=Modifier.fillMaxWidth().animateItem()
                                    ){
                                        NoteCard(
                                            id = note.id,
                                            title = note.title ?: "",
                                            content = note.content ?: "",
                                            time = if (sortState == "Sort by time created") note.createdAt else note.lastUpdated,
                                            pinned = note.isPinned,
                                            editState = sortState,
                                            state = noteLayout,
                                            editMode = viewmodel.editMode,
                                            isSelected = viewmodel.selectedNoteIds.contains(note),
                                            onSelectionChanged = { isSelected ->
                                                viewmodel.toggleSelection(note)
                                            },
                                            onLongClickHandler = {
                                                viewmodel.toggleEditMode(true)
                                                viewmodel.toggleSelection(note)
                                            },
                                            backStack = backStack,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = (noteLayout == "List View"),
                        modifier = Modifier,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(
                                start = 10.dp,
                                end = 10.dp,
                                top = 10.dp,
                                bottom = 90.dp
                            ),
                            verticalArrangement = Arrangement.Top,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                count = notes.itemCount,
                                key = notes.itemKey { note -> note.id }
                            ) { index ->
                                val note = notes[index]
                                if (note != null) {
                                    val staggerDelay = (index * 50).coerceAtMost(400)
                                    AnimatedVisibility(
                                        visible = isVisible,
                                        enter = fadeIn(animationSpec = tween(durationMillis = 300, delayMillis = staggerDelay)) +
                                                slideInVertically(animationSpec = tween(durationMillis = 300, delayMillis = staggerDelay)) { it / 3 },
                                        exit = fadeOut(animationSpec = tween(durationMillis = 200)) +
                                               slideOutVertically(animationSpec = tween(durationMillis = 200)) { it / 3 },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                    ) {
                                        NoteCard(
                                            id = note.id,
                                            title = note.title ?: "",
                                            content = note.content ?: "",
                                            time = if (sortState == "Sort by time created") note.createdAt else note.lastUpdated,
                                            pinned = note.isPinned,
                                            editState = sortState,
                                            state = noteLayout,
                                            editMode = viewmodel.editMode,
                                            isSelected = viewmodel.selectedNoteIds.contains(note),
                                            onSelectionChanged = { isSelected ->
                                                viewmodel.toggleSelection(note)
                                            },
                                            onLongClickHandler = {
                                                viewmodel.toggleEditMode(true)
                                                viewmodel.toggleSelection(note)
                                            },
                                            backStack = backStack,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Overlay Bottom Sheet that appears over FAB and bottom bar, clickable but blocking touches to FAB/bottom bar
        AnimatedVisibility(
            visible = viewmodel.editMode,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(10f),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(animationSpec=tween(200,delayMillis=20,easing=LinearOutSlowInEasing),targetOffsetY = { it }) + fadeOut(animationSpec=tween(200,delayMillis=20,easing=LinearOutSlowInEasing))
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
                    ) {}, // Consumes touches so underlying FAB and navigation bar are not clickable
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
                            val selectedCount = viewmodel.selectedNoteIds.size
                            val isSingleSelected = selectedCount == 1
                            val hasSelection = selectedCount > 0

                            // Edit Button
                            Button(
                                onClick = {
                                    val note = viewmodel.selectedNoteIds.firstOrNull()
                                    if (note != null) {
                                        backStack.add(
                                            Note(
                                                id = note.id,
                                                initialTitle = note.title ?: "",
                                                initialContent = note.content ?: "",
                                                createdAt = note.createdAt,
                                                pinned = note.isPinned
                                            )
                                        )
                                        viewmodel.toggleEditMode(false)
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

                            // Delete Button
                            Button(
                                onClick = {
                                    viewmodel.deleteNotes(viewmodel.selectedNoteIds.toList())
                                    viewmodel.toggleEditMode(false)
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

                            // Pin Button
                            val selectedNote = viewmodel.selectedNoteIds.firstOrNull()
                            val isPinned = selectedNote?.isPinned == true
                            Button(
                                onClick = {
                                    if (selectedNote != null) {
                                        viewmodel.updateNote(selectedNote.copy(isPinned = !selectedNote.isPinned))
                                        viewmodel.toggleEditMode(false)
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
                                Icon(Icons.Filled.PushPin, contentDescription = if (isPinned) "Unpin" else "Pin")
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(if (isPinned) "Unpin" else "Pin")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun NoteScreenPreview() {
    NoteScreen(rememberNavBackStack(Notes), viewModel(), true)
}
