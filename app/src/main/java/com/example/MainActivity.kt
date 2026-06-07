package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.PersonEntity
import com.example.ui.RabbitViewModel
import com.example.ui.components.RabbitIcon
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: RabbitViewModel by viewModels {
        RabbitViewModel.provideFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                RabbitCounterScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RabbitCounterScreen(viewModel: RabbitViewModel) {
    val context = LocalContext.current

    // Period Tabs: Haftalık (Weekly), Aylık (Monthly), Yıllık (Yearly)
    val periods = listOf("weekly" to "Haftalık 📅", "monthly" to "Aylık 📆", "yearly" to "Yıllık 🗓️")
    var selectedPeriodIndex by remember { mutableStateOf(0) }
    val currentPeriodKey = periods[selectedPeriodIndex].first

    // Screen Tabs within the period: Kişiler & Sayaçlar (Tab 1), Tavşanlar (Tab 2)
    var selectedScreenTab by remember { mutableStateOf(0) }

    // Observe data
    val weeklyPersons by viewModel.weeklyPersons.collectAsStateWithLifecycle()
    val monthlyPersons by viewModel.monthlyPersons.collectAsStateWithLifecycle()
    val yearlyPersons by viewModel.yearlyPersons.collectAsStateWithLifecycle()

    val currentPersons = when (currentPeriodKey) {
        "weekly" -> weeklyPersons
        "monthly" -> monthlyPersons
        else -> yearlyPersons
    }

    // New Year Reset Alert Dialog State
    val isResetDetected by viewModel.isNewYearResetDetected.collectAsStateWithLifecycle()

    // About Dialog State
    var showInfoDialog by remember { mutableStateOf(false) }

    // Input States
    var personNameInput by remember { mutableStateOf("") }

    // Only Show Rabbits Option State (for second tab)
    var onlyShowRabbits by remember { mutableStateOf(true) }

    // Handle New Year Reset Notification
    if (isResetDetected) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissResetNotification() },
            title = {
                Text(
                    text = "Mutlu Yıllar! 🎉",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Text(
                    text = "Yılbaşı geldiği için tüm haftalık, aylık ve yıllık verileriniz otomatik olarak sıfırlandı! Yeni bir sayfa açıldı. 🐰✨",
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissResetNotification() },
                    modifier = Modifier.testTag("dismiss_reset_alert_button")
                ) {
                    Text("Teşekkürler!")
                }
            }
        )
    }

    // Info/Settings Dialog
    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = "Tavşan Sayacı Hakkında 🐰",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                ScrollViewableDialogContent(
                    onForceReset = {
                        viewModel.forceResetAll()
                        showInfoDialog = false
                        Toast.makeText(context, "Tüm veriler sıfırlandı!", Toast.LENGTH_SHORT).show()
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showInfoDialog = false },
                    modifier = Modifier.testTag("close_info_button")
                ) {
                    Text("Kapat")
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Tavşan Sayacı",
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "🐰", fontSize = 24.sp)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showInfoDialog = true },
                        modifier = Modifier.testTag("info_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Bilgi ve Ayarlar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {
            // Period selector tabs (Haftalık, Aylık, Yıllık)
            TabRow(
                selectedTabIndex = selectedPeriodIndex,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("period_tab_row")
            ) {
                periods.forEachIndexed { index, (key, label) ->
                    Tab(
                        selected = selectedPeriodIndex == index,
                        onClick = {
                            selectedPeriodIndex = index
                        },
                        text = {
                            Text(
                                text = label,
                                fontWeight = if (selectedPeriodIndex == index) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("period_tab_$key")
                    )
                }
            }

            // Divider
            HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), thickness = 1.dp)

            // Inner Tabs (1. Sekme: Kişiler & Sayaçlar, 2. Sekme: Tavşanlar & İkonlar)
            TabRow(
                selectedTabIndex = selectedScreenTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("screen_tab_row")
            ) {
                Tab(
                    selected = selectedScreenTab == 0,
                    onClick = { selectedScreenTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("1. Sayaç Girişi", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    },
                    modifier = Modifier.testTag("screen_tab_counters")
                )
                Tab(
                    selected = selectedScreenTab == 1,
                    onClick = { selectedScreenTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐰", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("2. Tavşan Alanı", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    },
                    modifier = Modifier.testTag("screen_tab_rabbits")
                )
            }

            // Active Tab Content
            AnimatedContent(
                targetState = selectedScreenTab,
                transitionSpec = {
                    slideInHorizontally(animationSpec = spring()) { width -> if (targetState > initialState) width else -width } togetherWith
                    slideOutHorizontally(animationSpec = spring()) { width -> if (targetState > initialState) -width else width }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "tabChangeAnimation"
            ) { activeTab ->
                when (activeTab) {
                    0 -> {
                        // TAB 1: KİŞİLER & SAYAÇLAR
                        CountersTab(
                            persons = currentPersons,
                            nameInput = personNameInput,
                            onNameChange = { personNameInput = it },
                            onAddPerson = {
                                if (personNameInput.isNotBlank()) {
                                    viewModel.addPerson(personNameInput, currentPeriodKey)
                                    personNameInput = ""
                                } else {
                                    Toast.makeText(context, "Lütfen isim girin!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onIncrement = { viewModel.incrementCount(it) },
                            onDecrement = { viewModel.decrementCount(it) },
                            onDelete = { viewModel.deletePerson(it) }
                        )
                    }
                    1 -> {
                        // TAB 2: TAVŞANLAR & İKONLAR
                        RabbitsTab(
                            persons = currentPersons,
                            onlyShowRabbits = onlyShowRabbits,
                            onToggleFilter = { onlyShowRabbits = it },
                            onIncrement = { viewModel.incrementCount(it) },
                            onDecrement = { viewModel.decrementCount(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScrollViewableDialogContent(onForceReset: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 400.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Tavşan Sayacı, kişi bazında haftalık, aylık ve yıllık sayıları tutabileceğiniz eğlenceli ve modern bir Android uygulamasıdır.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🐰 Tavşan Eşikleri:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐ En az ", fontSize = 13.sp)
                        Text("2 Sayı", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Text(" -> ", fontSize = 13.sp)
                        Text("\"Tavşan\" 🐰", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💫 En az ", fontSize = 13.sp)
                        Text("3 Sayı", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFE91E63))
                        Text(" -> ", fontSize = 13.sp)
                        Text("\"Ultra Tavşan\" 🐰💫", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFE91E63))
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("👑 En az ", fontSize = 13.sp)
                        Text("4 Sayı", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFFFA000))
                        Text(" -> ", fontSize = 13.sp)
                        Text("\"Ultra Lüks Tavşan\" 👑🐰💫", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFFFA000))
                    }
                }
            }
        }
        item {
            Text(
                text = "📅 Otomatik Sıfırlama:",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Tüm veriler her yılbaşında (1 Ocak 00:00) otomatik olarak temizlenir. Bu kural kesin olarak uygulanmaktadır.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                text = "Geliştirici Sınama Seçeneği:",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onForceReset,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("force_reset_test_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Yılbaşını Simüle Et (Tümünü Sıfırla)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun CountersTab(
    persons: List<PersonEntity>,
    nameInput: String,
    onNameChange: (String) -> Unit,
    onAddPerson: () -> Unit,
    onIncrement: (PersonEntity) -> Unit,
    onDecrement: (PersonEntity) -> Unit,
    onDelete: (PersonEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Person Adding Row
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = onNameChange,
                    placeholder = { Text("Kişi ismi girin...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("person_name_input_field"),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        if (nameInput.isNotEmpty()) {
                            IconButton(onClick = { onNameChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Temizle",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                )
                
                Spacer(modifier = Modifier.width(10.dp))
                
                Button(
                    onClick = onAddPerson,
                    modifier = Modifier
                        .height(56.dp) // Maintain exact TextField height
                        .testTag("add_person_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Ekle")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ekle", fontWeight = FontWeight.Bold)
                }
            }
        }

        // List Header or Title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Kayıtlı Kişiler (${persons.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (persons.isNotEmpty()) {
                Text(
                    text = "Sayaçları güncellemek için + / - kullanın",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // List
        if (persons.isEmpty()) {
            EmptyListPlaceholder(
                message = "Henüz bu kategoriye kimseyi eklemediniz.\nYukarıdaki alandan kişi ekleyebilirsiniz!"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(persons, key = { it.id }) { person ->
                    CounterPersonItem(
                        person = person,
                        onIncrement = { onIncrement(person) },
                        onDecrement = { onDecrement(person) },
                        onDelete = { onDelete(person) }
                    )
                }
            }
        }
    }
}

@Composable
fun CounterPersonItem(
    person: PersonEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onDelete: () -> Unit
) {
    // Determine title / status preview in counters
    val currentStatusText = when {
        person.count == 2 -> "🐰 Tavşan"
        person.count == 3 -> "🐰🌟 Ultra Tavşan"
        person.count >= 4 -> "👑🐰🌟 Ultra Lüks"
        else -> null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(14.dp))
            .testTag("person_card_${person.name}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (currentStatusText != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left content: Person Name & Active Role Badge
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = person.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                AnimatedVisibility(
                    visible = currentStatusText != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    if (currentStatusText != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        person.count == 2 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.60f)
                                        person.count == 3 -> Color(0xFFFFB7B2).copy(alpha = 0.35f)
                                        else -> Color(0xFFFFD54F).copy(alpha = 0.35f)
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = currentStatusText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    person.count == 2 -> MaterialTheme.colorScheme.primary
                                    person.count == 3 -> Color(0xFFC62828)
                                    else -> Color(0xFFE65100)
                                }
                            )
                        }
                    }
                }
            }

            // Right content: + and - controls & delete button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Decrement Button
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
                        .testTag("decrement_${person.name}"),
                    enabled = person.count > 0
                ) {
                    Text(
                        text = "–",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (person.count > 0) MaterialTheme.colorScheme.error else Color.Gray,
                        modifier = Modifier.offset(y = (-1).dp)
                    )
                }

                // Score text
                Box(
                    modifier = Modifier
                        .widthIn(min = 36.dp)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = person.count.toString(),
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Increment Button
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.60f))
                        .testTag("increment_${person.name}")
                ) {
                    Text(
                        text = "+",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.offset(y = (-1).dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Delete Button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_${person.name}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Sil",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.82f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RabbitsTab(
    persons: List<PersonEntity>,
    onlyShowRabbits: Boolean,
    onToggleFilter: (Boolean) -> Unit,
    onIncrement: (PersonEntity) -> Unit,
    onDecrement: (PersonEntity) -> Unit
) {
    val displayedPersons = remember(persons, onlyShowRabbits) {
        if (onlyShowRabbits) {
            persons.filter { it.count >= 2 }
        } else {
            persons
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Toggle Area for Filtering
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tavşan Rolleri Alanı",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleFilter(!onlyShowRabbits) }
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Checkbox(
                    checked = onlyShowRabbits,
                    onCheckedChange = { onToggleFilter(it) },
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("rabbit_only_checkbox")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Sadece Rolü Olanlar (≥2)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // List
        if (displayedPersons.isEmpty()) {
            EmptyListPlaceholder(
                message = if (onlyShowRabbits) {
                    "Henüz rollerini almış tavşan kimse yok!\n(Roller 2, 3 ve 4. sayı ile kilidini açar, Sayaç Girişinden sayı ekleyebilirsiniz)"
                } else {
                    "Kategoriye henüz kimseyi kaydetmediniz!"
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayedPersons, key = { it.id }) { person ->
                    RabbitRoleItem(
                        person = person,
                        onIncrement = { onIncrement(person) },
                        onDecrement = { onDecrement(person) }
                    )
                }
            }
        }
    }
}

@Composable
fun RabbitRoleItem(
    person: PersonEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val count = person.count

    // Determine status metadata
    val roleTitle: String
    val roleDescription: String
    val cardBgColor: Color
    val badgeBgColor: Color
    val textColor: Color
    val isRabbitUnlocked = count >= 2

    when {
        count == 2 -> {
            roleTitle = "Tavşan"
            roleDescription = "Bu kişi sevimli bir standart tavşandır! 🐰"
            cardBgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
            badgeBgColor = MaterialTheme.colorScheme.primaryContainer
            textColor = MaterialTheme.colorScheme.primary
        }
        count == 3 -> {
            roleTitle = "Ultra Tavşan"
            roleDescription = "Vay canına! Tüylü ve sevimli kuyruklu bir ultra tavşan! 🐰✨"
            cardBgColor = Color(0xFFFFCDD2).copy(alpha = 0.15f)
            badgeBgColor = Color(0xFFFFCDD2)
            textColor = Color(0xFFC62828)
        }
        count >= 4 -> {
            roleTitle = "Ultra Lüks Tavşan"
            roleDescription = "Muhteşem! Kafasında görkemli altın bir taç olan ultra lüks soylu tavşan! 👑🐰"
            cardBgColor = Color(0xFFFFF9C4).copy(alpha = 0.25f)
            badgeBgColor = Color(0xFFFFE082)
            textColor = Color(0xFFE65100)
        }
        else -> {
            roleTitle = "Sıradan Üye"
            roleDescription = "Tavşan kulübüne katılmak üzere! (Tavşan olmak için en az 2 yapın)"
            cardBgColor = MaterialTheme.colorScheme.surface
            badgeBgColor = MaterialTheme.colorScheme.surfaceVariant
            textColor = Color.Gray
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 1.dp, shape = RoundedCornerShape(16.dp))
            .testTag("rabbit_card_${person.name}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardBgColor
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.2.dp,
            if (isRabbitUnlocked) textColor.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left content: Rabbit Drawing
            if (isRabbitUnlocked) {
                RabbitIcon(
                    level = count,
                    modifier = Modifier
                        .size(80.dp)
                        .testTag("drawn_rabbit_icon")
                )
            } else {
                // Locked State Icon placeholder
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("locked_rabbit_icon"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔒", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "$count/2", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Middle & Right combined content: Name, Badges, Direct Updates
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = person.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Quick update counter in this view
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onDecrement,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface),
                            enabled = person.count > 0
                        ) {
                            Text("–", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        
                        Text(
                            text = person.count.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        
                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            Text("+", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Role Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBgColor)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = roleTitle,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = textColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Description
                Text(
                    text = roleDescription,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyListPlaceholder(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🐰", fontSize = 42.sp)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = message,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
