package com.example.note

import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.*
import androidx.navigation3.scene.*
import com.example.note.navigation.*
import com.example.note.screens.*
import com.example.note.ui.theme.NoteTheme
import com.example.note.ui.theme.fabColor
import com.example.note.viewmodels.*
import kotlinx.coroutines.flow.distinctUntilChanged

class MainActivity : ComponentActivity() {

    private val app by lazy { application as NoteApplication }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashscreen = installSplashScreen()
        splashscreen.setOnExitAnimationListener { splashScreenView ->
            splashScreenView.view.animate().setDuration(150).alpha(0f).scaleX(0f)
                .scaleY(0f)
                .setInterpolator(AccelerateDecelerateInterpolator())
                .withEndAction { splashScreenView.remove() }.start()
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val noteViewModel: NoteViewModel = viewModel(factory = app.noteViewModel)
            val todoViewModel: TodoViewModel = viewModel(factory = app.todoViewModel)
            val topLevelRoutes = remember { listOf(Notes, Todos) }
            val navigationState = rememberNavigationState(Notes, topLevelRoutes)
            val navigator = remember { Navigator(navigationState) }


            val lastOnCurrentTab =
                navigationState.backStacks[navigationState.topLevelDestination]?.last()
            val onTopLevel = lastOnCurrentTab is Notes || lastOnCurrentTab is Todos

            val pagerState = rememberPagerState(
                initialPage = topLevelRoutes.indexOf(navigationState.topLevelDestination)
                    .coerceAtLeast(0),
                pageCount = { topLevelRoutes.size }
            )


            LaunchedEffect(navigationState.topLevelDestination) {
                val target = topLevelRoutes.indexOf(navigationState.topLevelDestination)
                if (target != -1 && pagerState.currentPage != target) {
                    pagerState.animateScrollToPage(target)
                }
            }

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.currentPage }
                    .distinctUntilChanged()
                    .collect { page ->
                        val route = topLevelRoutes.getOrNull(page) ?: return@collect
                        if (route != navigationState.topLevelDestination) navigator.navigate(route)
                    }
            }


            BackHandler(enabled = onTopLevel && navigationState.topLevelDestination != Notes) {
                navigator.navigate(Notes)
            }

            NoteTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        AnimatedVisibility(visible = onTopLevel && !noteViewModel.editMode && !todoViewModel.editMode,enter=fadeIn()+slideInVertically(), exit=fadeOut()+slideOutVertically()) {
                            TopNavBar(
                                Modifier,
                                selectedKey = navigationState.topLevelDestination,
                                onSelectedKey = { navigator.navigate(it) }
                            )
                        }
                    },
                    floatingActionButton = {
                        val interactSource = remember { MutableInteractionSource() }
                        val pressed by interactSource.collectIsPressedAsState()
                        val scale by animateFloatAsState(
                            targetValue = if (pressed) 0.88f else 1f,
                            label = "button_scale",
                            animationSpec = spring(
                                stiffness = Spring.StiffnessLow,
                                dampingRatio = Spring.DampingRatioLowBouncy
                            )
                        )
                        val fabShape = RoundedCornerShape(50.dp)
                        AnimatedContent(
                            targetState = navigationState.topLevelDestination,
                            modifier = Modifier,
                            transitionSpec = {
                                scaleIn(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        delayMillis = 20,
                                        easing = LinearEasing
                                    )
                                ) + fadeIn(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        delayMillis = 20,
                                        easing = LinearEasing
                                    )
                                ) togetherWith scaleOut(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        delayMillis = 20,
                                        easing = LinearEasing
                                    )
                                ) + fadeOut(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        delayMillis = 20,
                                        easing = LinearEasing
                                    )
                                )
                            }) {
                            when (it) {
                                Notes -> {
                                    AnimatedVisibility(
                                        visible = (navigationState.backStacks[navigationState.topLevelDestination]?.last() is Notes || navigationState.backStacks[navigationState.topLevelDestination]?.last() is Todos) && !noteViewModel.editMode,
                                        enter = scaleIn(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                delayMillis = 50,
                                                easing = LinearOutSlowInEasing
                                            )
                                        ) + fadeIn(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                delayMillis = 50,
                                                easing = LinearOutSlowInEasing
                                            )
                                        ),
                                        exit = scaleOut(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                easing = LinearOutSlowInEasing,
                                                delayMillis = 50
                                            )
                                        ) + fadeOut(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                easing = LinearOutSlowInEasing,
                                                delayMillis = 50
                                            )
                                        )
                                    ) {
                                        FloatingActionButton(
                                            modifier = Modifier
                                                .clickable(
                                                    interactionSource = interactSource,
                                                    indication = null,
                                                    onClick = {})
                                                .scale(scale)
                                                .dropShadow(
                                                    shape = RoundedCornerShape(50.dp),
                                                    shadow = Shadow(
                                                        radius = 4.dp,
                                                        spread = 1.dp,
                                                        color = Color(0xFFFFC107)
                                                    )
                                                )
                                                .border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.onSurface,
                                                    fabShape
                                                ),
                                            onClick = {
                                                if (navigationState.topLevelDestination == Notes) {
                                                    navigationState.backStacks[navigationState.topLevelDestination]?.add(
                                                        Note(id=null,initialTitle="",initialContent="",pinned=false)
                                                    )
                                                } else if (navigationState.topLevelDestination == Todos) {
                                                    todoViewModel.openBottomSheetForNew()
                                                }
                                            },
                                            shape = fabShape,
                                            containerColor = fabColor,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            interactionSource = interactSource
                                        ) {
                                            Icon(
                                                Icons.Filled.Add,
                                                contentDescription = "Add",
                                                modifier = Modifier.size(43.dp)
                                            )
                                        }
                                    }
                                }

                                Todos -> {
                                    AnimatedVisibility(
                                        visible = (navigationState.backStacks[navigationState.topLevelDestination]?.last() is Notes || navigationState.backStacks[navigationState.topLevelDestination]?.last() is Todos) && !noteViewModel.editMode,
                                        enter = scaleIn(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                delayMillis = 50,
                                                easing = LinearOutSlowInEasing
                                            )
                                        ) + fadeIn(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                delayMillis = 50,
                                                easing = LinearOutSlowInEasing
                                            )
                                        ),
                                        exit = scaleOut(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                delayMillis = 50,
                                                easing = LinearOutSlowInEasing
                                            )
                                        ) + fadeOut(
                                            animationSpec = tween(
                                                durationMillis = 500,
                                                delayMillis = 50,
                                                easing = LinearOutSlowInEasing
                                            )
                                        )
                                    ) {
                                        AnimatedVisibility(
                                            visible = (navigationState.backStacks[navigationState.topLevelDestination]?.last() is Notes || navigationState.backStacks[navigationState.topLevelDestination]?.last() is Todos) && !todoViewModel.editMode,
                                            enter = scaleIn(
                                                animationSpec = tween(
                                                    durationMillis = 500,
                                                    delayMillis = 50,
                                                    easing = LinearOutSlowInEasing
                                                )
                                            ) + fadeIn(
                                                animationSpec = tween(
                                                    durationMillis = 500,
                                                    delayMillis = 50,
                                                    easing = LinearOutSlowInEasing
                                                )
                                            ),
                                            exit = scaleOut(
                                                animationSpec = tween(
                                                    durationMillis = 500,
                                                    easing = LinearOutSlowInEasing,
                                                    delayMillis = 50
                                                )
                                            ) + fadeOut(
                                                animationSpec = tween(
                                                    durationMillis = 500,
                                                    easing = LinearOutSlowInEasing,
                                                    delayMillis = 50
                                                )
                                            )
                                        ) {
                                            FloatingActionButton(
                                                modifier = Modifier
                                                    .clickable(
                                                        interactionSource = interactSource,
                                                        indication = null,
                                                        onClick = {})
                                                    .scale(scale)
                                                    .dropShadow(
                                                        shape = RoundedCornerShape(50.dp),
                                                        shadow = Shadow(
                                                            radius = 4.dp,
                                                            spread = 1.dp,
                                                            color = Color(0xFFFFC107)
                                                        )
                                                    )
                                                    .border(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.onSurface,
                                                        fabShape
                                                    ),
                                                onClick = {
                                                    if (navigationState.topLevelDestination == Notes) {
                                                        navigationState.backStacks[navigationState.topLevelDestination]?.add(
                                                            Note(id=null,initialTitle="",initialContent="",pinned=false)
                                                        )
                                                    } else if (navigationState.topLevelDestination == Todos) {
                                                        todoViewModel.openBottomSheetForNew()
                                                    }
                                                },
                                                shape = fabShape,
                                                containerColor = fabColor,
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                                interactionSource = interactSource
                                            ) {
                                                Icon(
                                                    Icons.Filled.Add,
                                                    contentDescription = "Add",
                                                    modifier = Modifier.size(43.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    floatingActionButtonPosition = FabPosition.End
                ) { innerPadding ->
                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = onTopLevel,
                        beyondViewportPageCount = 1,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                        key = { page -> topLevelRoutes[page] }
                    ) { page ->
                        val route = topLevelRoutes[page]
                        val pageBackStack = navigationState.backStacks[route]!!
                        NavDisplay(
                            backStack = pageBackStack,
                            onBack = navigator::goBack,
                            entryDecorators = listOf(
                                rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                                rememberViewModelStoreNavEntryDecorator()
                            ),
                            entryProvider = entryProvider {
                                entry<Notes> {
                                    NoteScreen(
                                        pageBackStack,
                                        noteViewModel,
                                        navigationState.topLevelDestination == Notes
                                    )
                                }
                                entry<Todos> {
                                    TodoScreen(
                                        pageBackStack,
                                        todoViewModel,
                                        navigationState.topLevelDestination == Todos
                                    )
                                }
                                entry<Note>(
                                    metadata = NavDisplay.transitionSpec {
                                        slideInHorizontally(
                                            tween(
                                                200,
                                                100,
                                                LinearOutSlowInEasing
                                            )
                                        ) { it } +
                                                fadeIn(
                                                    tween(
                                                        200,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) togetherWith
                                                slideOutHorizontally(
                                                    tween(
                                                        200,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) { -it } +
                                                fadeOut(tween(200, 100, LinearOutSlowInEasing))
                                    } + NavDisplay.popTransitionSpec {
                                        slideInHorizontally(
                                            tween(
                                                200,
                                                100,
                                                LinearOutSlowInEasing
                                            )
                                        ) { -it } +
                                                fadeIn(
                                                    tween(
                                                        200,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) togetherWith
                                                slideOutHorizontally(
                                                    tween(
                                                        200,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) { it } +
                                                fadeOut(tween(200, 100, LinearOutSlowInEasing))
                                    } + NavDisplay.predictivePopTransitionSpec {
                                        slideInHorizontally(
                                            tween(
                                                200,
                                                100,
                                                LinearOutSlowInEasing
                                            )
                                        ) { -it } +
                                                fadeIn(
                                                    tween(
                                                        200,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) togetherWith
                                                slideOutHorizontally(
                                                    tween(
                                                        200,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) { it } +
                                                fadeOut(tween(200, 100, LinearOutSlowInEasing))
                                    }
                                ) {noteRoute->
                                    Note(id=noteRoute.id,initialTitle=noteRoute.initialTitle,initialContent=noteRoute.initialContent,createdAt=noteRoute.createdAt,pinned=noteRoute.pinned,pageBackStack, noteViewModel, true)
                                }
                                entry<Search>(
                                    metadata = NavDisplay.transitionSpec {
                                        slideIn(
                                            tween(
                                                120,
                                                easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
                                            )
                                        ) { full ->
                                            IntOffset(full.width - 5, -full.height)
                                        } + fadeIn(tween(120)) togetherWith
                                                slideOut(
                                                    tween(
                                                        120,
                                                        easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
                                                    )
                                                ) { full ->
                                                    IntOffset(full.width - 5, -(full.height - 5))
                                                } + fadeOut(tween(120))
                                    } + NavDisplay.popTransitionSpec {
                                        slideInHorizontally(
                                            tween(
                                                120,
                                                100,
                                                LinearOutSlowInEasing
                                            )
                                        ) { -it } +
                                                fadeIn(
                                                    tween(
                                                        120,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) togetherWith
                                                slideOutHorizontally(
                                                    tween(
                                                        120,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) { it } +
                                                fadeOut(tween(120, 100, LinearOutSlowInEasing))
                                    } + NavDisplay.predictivePopTransitionSpec {
                                        slideInHorizontally(
                                            tween(
                                                120,
                                                100,
                                                LinearOutSlowInEasing
                                            )
                                        ) { -it } +
                                                fadeIn(
                                                    tween(
                                                        120,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) togetherWith
                                                slideOutHorizontally(
                                                    tween(
                                                        120,
                                                        100,
                                                        LinearOutSlowInEasing
                                                    )
                                                ) { it } +
                                                fadeOut(tween(120, 100, LinearOutSlowInEasing))
                                    }
                                ) {
                                    Search(pageBackStack, noteViewModel)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
