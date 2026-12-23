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
import androidx.compose.ui.text.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.animation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.*
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.note.viewmodels.NoteViewModel
import com.example.note.data.local.entities.Notes
import com.example.note.ui.theme.*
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
    var isEditModalVisible by rememberSaveable{
        mutableStateOf(false)
    }
    var isColorPaletteVisible by rememberSaveable{
        mutableStateOf(false)
    }
    var selectedColorValue by rememberSaveable{
        mutableStateOf(android.graphics.Color.WHITE)
    }
    val selectedColor = Color(selectedColorValue)
    var fontSize by rememberSaveable{
        mutableFloatStateOf(18f)
    }
    val selectedFontSize = fontSize
    var fontFamily by rememberSaveable{
        mutableStateOf("Default")
    }
    val selectedFontFamily = fontFamily
    var lineSpacing by rememberSaveable{
        mutableFloatStateOf(22f)
    }
    val selectedLineSpacing = lineSpacing
    var paragraphSpacing by rememberSaveable{
        mutableFloatStateOf(10f)
    }
    val selectedParagraphSpacing = paragraphSpacing
    var textAlign by remember{
        mutableStateOf(TextAlign.Left)
    }
    val selectedTextAlign = textAlign
    var selectedFormatButton by rememberSaveable{
        mutableStateOf<String?>(null)
    }
    BackHandler(enabled=true){
        if(title.trim()!=initialTitle || content.trim()!=initialContent || pinned!=pinState){
            if(id==null)viewModel.insertNote(Notes(title=title,content=content,createdAt=System.currentTimeMillis(),lastUpdated=System.currentTimeMillis(),isPinned=pinState))
            else viewModel.updateNote(Notes(id=id,title=title,content=content,createdAt=createdAt!!,lastUpdated=System.currentTimeMillis(),isPinned=pinState))
        }
        navBackStack.removeLastOrNull()
    }
    Box(modifier = Modifier.fillMaxSize()) {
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
                                }, onClick = { 
                                    expanded = false
                                    isEditModalVisible = true
                                })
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
                AnimatedVisibility(visible=isSelected && !isEditModalVisible,modifier=Modifier,enter=fadeIn(animationSpec=tween(durationMillis=300,delayMillis=0,easing=LinearOutSlowInEasing)),exit=fadeOut(animationSpec=tween(durationMillis=100,delayMillis=0,easing=LinearOutSlowInEasing))){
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
                                        Icon(Icons.Rounded.AutoFixHigh,contentDescription="Generation",modifier=Modifier.size(24.dp))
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
                TextField(value=content,onValueChange={content=it},Modifier.fillMaxWidth().offset(y=(-16).dp),textStyle=TextStyle(color=selectedColor,fontSize=selectedFontSize.sp,fontWeight=if(selectedFormatButton=="B")FontWeight.Bold else FontWeight.Normal,fontStyle=if(selectedFormatButton=="I")FontStyle.Italic else FontStyle.Normal,textDecoration=when(selectedFormatButton){"U̲"->TextDecoration.Underline;"S̶"->TextDecoration.LineThrough;else->TextDecoration.None},baselineShift=when(selectedFormatButton){"X²"->BaselineShift.Superscript;"Xₐ"->BaselineShift.Subscript;else->BaselineShift.None},fontFamily=when(selectedFontFamily){"Serif"->FontFamily.Serif;"Monospace"->FontFamily.Monospace;"SansSerif"->FontFamily.SansSerif;"Cursive"->FontFamily.Cursive;else->FontFamily.Default},lineHeight=selectedLineSpacing.sp,textAlign=selectedTextAlign),colors=TextFieldDefaults.colors(unfocusedContainerColor=Color.Transparent,focusedContainerColor=Color.Transparent,focusedIndicatorColor=Color.Transparent,unfocusedIndicatorColor=Color.Transparent,cursorColor=Color(0xFFFFB300),selectionColors= TextSelectionColors(handleColor=MaterialTheme.colorScheme.surfaceTint,backgroundColor=MaterialTheme.colorScheme.surfaceTint)))
            }
        }

        AnimatedVisibility(
            visible = isEditModalVisible,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            var selectedNavTab by rememberSaveable { mutableStateOf("Body") }
            var lineSpacingText by rememberSaveable { mutableStateOf("22") }
            var paragraphSpacingText by rememberSaveable { mutableStateOf("10") }
            var fontSizeText by rememberSaveable { mutableStateOf("18") }
            var fontSelectionText by rememberSaveable { mutableStateOf("Default") }

            LaunchedEffect(selectedNavTab) {
                when (selectedNavTab) {
                    "Body" -> {
                        fontSizeText = "18"
                        fontSize = 18f
                        lineSpacingText = "22"
                        lineSpacing = 22f
                        paragraphSpacingText = "10"
                        paragraphSpacing = 10f
                    }
                    "Note" -> {
                        fontSizeText = "14"
                        fontSize = 14f
                        lineSpacingText = "18"
                        lineSpacing = 18f
                        paragraphSpacingText = "8"
                        paragraphSpacing = 8f
                    }
                    "Heading" -> {
                        fontSizeText = "20"
                        fontSize = 20f
                        lineSpacingText = "24"
                        lineSpacing = 24f
                        paragraphSpacingText = "12"
                        paragraphSpacing = 12f
                    }
                    "Subtitle" -> {
                        fontSizeText = "23"
                        fontSize = 23f
                        lineSpacingText = "28"
                        lineSpacing = 28f
                        paragraphSpacingText = "14"
                        paragraphSpacing = 14f
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(12.dp)
                    .border(2.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(20.dp)),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 12.dp,
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Top-right close button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { isEditModalVisible = false },colors=IconButtonDefaults.iconButtonColors(containerColor=Color.Transparent,contentColor=MaterialTheme.colorScheme.onSurface)) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Modal")
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Navigation options: Subtitle, Heading, Body, Note
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Subtitle", "Heading", "Body", "Note").forEach { tab ->
                            val isSelectedTab = selectedNavTab == tab
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelectedTab) shadedYellow else Color.Transparent)
                                    .clickable { selectedNavTab = tab }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // First Row: B, I, U, S, X2, Xa
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val formatButtons = listOf("B", "I", "U̲", "S̶", "X²", "Xₐ")
                        formatButtons.forEach { btnText ->
                            val isSelected = selectedFormatButton == btnText
                            Button(
                                onClick = { selectedFormatButton = btnText },
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.onSecondary, RoundedCornerShape(10.dp)),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) shadedYellow else Color.Transparent
                                )
                            ) {
                                Text(
                                    text = btnText,
                                    fontWeight = if (btnText == "B") FontWeight.Bold else null,
                                    fontStyle = if (btnText == "I") FontStyle.Italic else null,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Second Row: Left alignment, Center aligning, Right aligning, Justify
                    val alignList = listOf(TextAlign.Left, TextAlign.Center, TextAlign.Right, TextAlign.Justify)
                    val alignButtons = listOf(Icons.AutoMirrored.Filled.FormatAlignLeft, Icons.Filled.FormatAlignCenter, Icons.AutoMirrored.Filled.FormatAlignRight, Icons.Filled.FormatAlignJustify)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        alignButtons.forEachIndexed { index, itm ->
                            val align = alignList[index]
                            val isSelected = selectedTextAlign == align
                            IconButton(
                                onClick = { textAlign = align },
                                modifier = Modifier
                                    .background(if (isSelected) shadedYellow else Color.Transparent)
                                    .border(1.dp, MaterialTheme.colorScheme.onSecondary, RoundedCornerShape(10.dp))
                            ) {
                                Icon(itm, contentDescription = "")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Third Row: Two fields without label but placeholders for line spacing and paragraph spacing
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = lineSpacingText,
                            onValueChange = { 
                                lineSpacingText = it
                                lineSpacing = it.toFloatOrNull() ?: 22f
                            },
                            placeholder = { Text("Line spacing") },
                            modifier = Modifier.weight(1f).border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(20.dp)),
                            singleLine = true,
                            colors= OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color.Transparent,focusedBorderColor=Color.Transparent,cursorColor=Color.Yellow)
                        )
                        OutlinedTextField(
                            value = paragraphSpacingText,
                            onValueChange = { 
                                paragraphSpacingText = it
                                paragraphSpacing = it.toFloatOrNull() ?: 10f
                            },
                            placeholder = { Text("Paragraph spacing") },
                            modifier = Modifier.weight(1f).border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(20.dp)),
                            singleLine = true,
                            colors= OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color.Transparent,focusedBorderColor=Color.Transparent,cursorColor=Color.Yellow)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Fourth Row: A circle to select colors from, font selection bar, and a font size field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                        // Circle to select colors from
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(selectedColor)
                                .border(1.dp, MaterialTheme.colorScheme.onSecondary, CircleShape)
                                .clickable { isColorPaletteVisible = !isColorPaletteVisible },
                            contentAlignment = Alignment.Center
                        ) {}

                        // Font selection dropdown
                        var isFontDropdownExpanded by rememberSaveable { mutableStateOf(false) }
                        val fontOptions = listOf("Default", "SansSerif", "Serif", "Monospace", "Cursive")

                        Box(modifier = Modifier.weight(1.5f)) {
                            OutlinedTextField(
                                value = fontFamily,
                                onValueChange = {},
                                readOnly = true,
                                placeholder = { Text("Font") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.onSecondary, RoundedCornerShape(20.dp)),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedBorderColor = Color.Transparent,
                                    cursorColor = Color.Yellow
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { isFontDropdownExpanded = true }
                            ) {}

                            DropdownMenu(
                                expanded = isFontDropdownExpanded,
                                onDismissRequest = { isFontDropdownExpanded = false }
                            ) {
                                fontOptions.forEach { fontName ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                fontName,
                                                fontFamily = when (fontName) {
                                                    "Serif" -> FontFamily.Serif
                                                    "Monospace" -> FontFamily.Monospace
                                                    "SansSerif" -> FontFamily.SansSerif
                                                    "Cursive" -> FontFamily.Cursive
                                                    else -> FontFamily.Default
                                                }
                                            )
                                        },
                                        onClick = {
                                            fontFamily = fontName
                                            fontSelectionText = fontName
                                            isFontDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Font size field
                        OutlinedTextField(
                            value = fontSizeText,
                            onValueChange = { 
                                fontSizeText = it
                                fontSize = it.toFloatOrNull() ?: 18f
                            },
                            placeholder = { Text("Size") },
                            modifier = Modifier.weight(1f).border(1.dp,MaterialTheme.colorScheme.onSecondary,RoundedCornerShape(20.dp)),
                            singleLine = true,
                            colors= OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color.Transparent,focusedBorderColor=Color.Transparent,cursorColor=Color.Yellow)
                        )
                    }
                }
            }
        }

        // Color Palette Overlay appearing over everything else
        AnimatedVisibility(
            visible = isColorPaletteVisible,
            enter = fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.8f, animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.8f, animationSpec = tween(300)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { isColorPaletteVisible = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .padding(24.dp)
                        .wrapContentSize()
                        .border(2.dp, MaterialTheme.colorScheme.onSecondary, RoundedCornerShape(24.dp)),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(24.dp),
                    tonalElevation = 16.dp,
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select Color",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { isColorPaletteVisible = false }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close Palette")
                            }
                        }

                        val paletteColors = listOf(
                            Color.White,
                            Color.Black,
                            Color.Gray,
                            Color(0xFFB84DEB),
                            Color(0xFFE65BAF),
                            Color(0xFFFF795D),
                            Color(0xFFFF9B45),
                            Color(0xFFB6DC4D),
                            Color(0xFF22CDAA),
                            Color(0xFF26A9E8),
                            Color(0xFF4384ED)
                        )

                        val rows = paletteColors.chunked(4)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            rows.forEach { rowColors ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowColors.forEach { color ->
                                        val isSelected = color.toArgb() == selectedColorValue
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    width = if (isSelected) 3.dp else 1.dp,
                                                    color = if (isSelected) Color.Yellow else MaterialTheme.colorScheme.onSecondary,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    selectedColorValue = color.toArgb()
                                                    isColorPaletteVisible = false
                                                }
                                        ) {}
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotePreview() {
    Note(id=0,initialTitle="Note",initialContent="This is Note Page",createdAt=System.currentTimeMillis(),pinned=true,rememberNavBackStack(),viewModel(),true);
}
