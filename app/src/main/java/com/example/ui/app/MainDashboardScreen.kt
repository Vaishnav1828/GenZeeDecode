package com.example.ui.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Cached
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm
import com.example.ui.MainViewModel
import com.example.ui.keyboard.SlangItemCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val setupStatus by viewModel.setupStatus.collectAsState()
    val testInput by viewModel.testInputText.collectAsState()
    val testResult by viewModel.testDecodeResult.collectAsState()
    val isDecoding by viewModel.isDecoding.collectAsState()
    val slangEntries by viewModel.slangEntries.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val cacheStats by viewModel.cacheStats.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Sandbox", "Setup", "Dictionary", "Privacy")
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        viewModel.refreshSetupStatus()
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("main_dashboard_screen"),
        containerColor = Color(0xFF0F0D1B),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF7C3AED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "GenzDecode",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AI Gen-Z Slang Decoder Keyboard",
                                color = Color(0xFFC4B5FD),
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    // Quick status chip
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (setupStatus.isKeyboardEnabled) Color(0xFF1E3A2B) else Color(0xFF332047))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (setupStatus.isKeyboardEnabled) "IME Active" else "IME Offline",
                            color = if (setupStatus.isKeyboardEnabled) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = { viewModel.refreshSetupStatus() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Status",
                            tint = Color(0xFFA59EC2)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF141224))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Tab Selector Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF141224),
                contentColor = Color(0xFF8B5CF6),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color(0xFF8B5CF6)
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) Color.White else Color(0xFFA59EC2)
                            )
                        }
                    )
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (selectedTab) {
                    0 -> SandboxTab(
                        testInput = testInput,
                        testResult = testResult,
                        isDecoding = isDecoding,
                        onInputChange = { viewModel.setTestInputText(it) },
                        onDecode = { viewModel.decodeTestInput() },
                        onCopy = { clipboardManager.setText(AnnotatedString(it)) }
                    )
                    1 -> SetupTab(
                        status = setupStatus,
                        onRefresh = { viewModel.refreshSetupStatus() }
                    )
                    2 -> SlangDictionaryScreen(
                        entries = slangEntries,
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        onSearchChange = { viewModel.setSearchQuery(it) },
                        onCategorySelect = { viewModel.setSelectedCategory(it) },
                        onAddSlang = { term, fullForm, meaning, category ->
                            viewModel.addCustomSlang(term, fullForm, meaning, category)
                        },
                        onDeleteSlang = { viewModel.deleteSlang(it) }
                    )
                    3 -> PrivacyTab(
                        cacheStats = cacheStats,
                        isAiConfigured = viewModel.isAiConfigured(),
                        onClearCache = { viewModel.clearCache() }
                    )
                }
            }
        }
    }
}

@Composable
fun SandboxTab(
    testInput: String,
    testResult: DecodeResult?,
    isDecoding: Boolean,
    onInputChange: (String) -> Unit,
    onDecode: () -> Unit,
    onCopy: (String) -> Unit
) {
    var copiedState by remember { mutableStateOf(false) }

    val sampleInputs = listOf(
        "Bro ngl he cooked fr 💀",
        "No cap bro that fit is straight fire",
        "She ate and left no crumbs periodt 💅",
        "I cooked dinner with pasta", // Literal context test
        "Why is blud being so delulu rn"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF19162B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "TRY GENZDECODE ENGINE",
                    color = Color(0xFF8B5CF6),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Type or test any Gen-Z slang message to see real-time decoding, context disambiguation, and plain English translation.",
                    color = Color(0xFFE2E8F0),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Quick Preset Chips
        Text(
            text = "TRY PRESET SAMPLES",
            color = Color(0xFF7C719C),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sampleInputs.forEach { sample ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF221E36))
                        .clickable {
                            onInputChange(sample)
                            onDecode()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = sample,
                        color = Color(0xFFC4B5FD),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Input Field
        OutlinedTextField(
            value = testInput,
            onValueChange = onInputChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sandbox_input_field"),
            label = { Text("Message to Decode") },
            placeholder = { Text("e.g. Bro ngl he cooked fr 💀") },
            minLines = 2,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF8B5CF6),
                unfocusedBorderColor = Color(0xFF2D2847),
                focusedContainerColor = Color(0xFF19162B),
                unfocusedContainerColor = Color(0xFF19162B),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        // Decode Button
        Button(
            onClick = onDecode,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("decode_message_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (isDecoding) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Analyzing...", fontSize = 14.sp)
            } else {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFFDE047),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Explain Message", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Results Display
        if (testResult != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("decode_result_card"),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF19162B)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "DETECTED TERMS (${testResult.detectedTerms.size})",
                            color = Color(0xFF8B5CF6),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF2E2452))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${testResult.overallConfidence}% CONFIDENCE",
                                color = Color(0xFF4ADE80),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (testResult.detectedTerms.isEmpty()) {
                        Text(
                            text = "No slang detected in this sentence (e.g. standard literal English).",
                            color = Color(0xFFA59EC2),
                            fontSize = 13.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            testResult.detectedTerms.forEach { term ->
                                SlangItemCard(term = term)
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFF2B2642))

                    // Plain English Translation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PLAIN ENGLISH TRANSLATION",
                            color = Color(0xFFFDE047),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = {
                                onCopy(testResult.plainEnglish)
                                copiedState = true
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (copiedState) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copy Plain English",
                                tint = if (copiedState) Color(0xFF4ADE80) else Color(0xFFDDD6FE),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF231E3D)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "\"${testResult.plainEnglish}\"",
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SetupTab(
    status: com.example.ui.KeyboardSetupStatus,
    onRefresh: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        KeyboardSetupGuide(status = status, onRefresh = onRefresh)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF19162B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "HOW TO USE IN CHAT APPS",
                    color = Color(0xFF8B5CF6),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "1. Open WhatsApp, Instagram, Telegram, Messenger, or any messaging app.\n" +
                           "2. Tap any chat input to reveal GenzDecode keyboard.\n" +
                           "3. As you or the other person type slang (like ngl, cooked, fr, 💀), real-time definitions appear above the keys.\n" +
                           "4. Tap the '✨ Explain' button to instantly decode the full message and get a clean Plain English translation!",
                    color = Color(0xFFE2E8F0),
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun PrivacyTab(
    cacheStats: String,
    isAiConfigured: Boolean,
    onClearCache: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF19162B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PRIVACY & LOCAL ARCHITECTURE",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "• Keystrokes are strictly processed in-memory.\n" +
                           "• Slang dictionary is stored locally in Room SQLite database.\n" +
                           "• No keystroke logging, background tracking, or persistent audio recording.\n" +
                           "• Offline-first: Core slang, abbreviations, phrases, and emojis work 100% without internet.\n" +
                           "• No Accessibility Service spying: GenzDecode operates purely as an Android InputMethodService.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        // Cache Management
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF19162B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Cached,
                        contentDescription = null,
                        tint = Color(0xFFFDE047),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PERFORMANCE CACHE",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = cacheStats,
                    color = Color(0xFFC4B5FD),
                    fontSize = 12.sp
                )

                Button(
                    onClick = onClearCache,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF332B52)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Clear In-Memory Cache", fontSize = 12.sp)
                }
            }
        }

        // AI Resolver Status
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF19162B)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "AI CONTEXT RESOLVER STATUS",
                    color = Color(0xFF8B5CF6),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (isAiConfigured) "Gemini API integration: ACTIVE (Online contextual fallback ready)" else "Local-first mode: ACTIVE (Offline dictionary ready)",
                    color = if (isAiConfigured) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "When offline or when API key is unset, GenzDecode seamlessly uses its built-in rule disambiguation and offline dictionary.",
                    color = Color(0xFFA59EC2),
                    fontSize = 11.sp
                )
            }
        }
    }
}
