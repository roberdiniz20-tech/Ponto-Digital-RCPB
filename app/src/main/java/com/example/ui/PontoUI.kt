package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdjustmentRequest
import com.example.data.TimeRecord
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import com.example.ui.theme.*

@Composable
fun PontoApp(viewModel: PontoViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val isHrMode by viewModel.isHrMode.collectAsState()
    val context = LocalContext.current

    // Observe clock-in success events to show a Receipt Dialog
    var activeReceipt by remember { mutableStateOf<TimeRecord?>(null) }
    LaunchedEffect(key1 = true) {
        viewModel.receiptEvent.collect { record ->
            activeReceipt = record
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                currentUser == null -> {
                    LoginScreen(
                        onLogin = { id, name -> viewModel.login(id, name) },
                        onHrLogin = { viewModel.login("HR-999", "Gestor de RH", isHr = true) }
                    )
                }
                isHrMode -> {
                    HrDashboard(
                        viewModel = viewModel,
                        onLogout = { viewModel.logout() }
                    )
                }
                else -> {
                    EmployeeDashboard(
                        viewModel = viewModel,
                        onLogout = { viewModel.logout() }
                    )
                }
            }

            // Virtual Receipt Modal Dialog
            activeReceipt?.let { record ->
                ReceiptDialog(
                    record = record,
                    onDismiss = { activeReceipt = null }
                )
            }
        }
    }
}

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onHrLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var isHrSelection by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SleekBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Logo Icon
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(SleekBlue.copy(alpha = 0.12f), CircleShape)
                .border(BorderStroke(2.dp, SleekBlue), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "Logo",
                tint = SleekBlue,
                modifier = Modifier.size(54.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Ponto Digital",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = SleekTextPrimary,
                letterSpacing = 1.sp
            )
        )

        Text(
            text = "Sistema Seguro de Jornada de Trabalho",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = SleekTextSecondary,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, SleekBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isHrSelection) "Acesso Gestor de RH" else "Identificação do Colaborador",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = SleekBlue
                    ),
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                if (!isHrSelection) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome Completo", color = SleekTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SleekTextPrimary,
                            unfocusedTextColor = SleekTextPrimary,
                            focusedBorderColor = SleekBlue,
                            unfocusedBorderColor = SleekBorder,
                            cursorColor = SleekBlue
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = SleekTextSecondary)
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = id,
                        onValueChange = { id = it },
                        label = { Text("Matrícula / ID", color = SleekTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SleekTextPrimary,
                            unfocusedTextColor = SleekTextPrimary,
                            focusedBorderColor = SleekBlue,
                            unfocusedBorderColor = SleekBorder,
                            cursorColor = SleekBlue
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_id_input"),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = SleekTextSecondary)
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (name.trim().isNotEmpty() && id.trim().isNotEmpty()) {
                                onLogin(id, name)
                            } else {
                                Toast.makeText(context, "Por favor, preencha todos os campos.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SleekBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Entrar no Painel",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Text(
                        text = "Acesse o painel administrativo para gerenciar registros e aprovar solicitações de ajuste dos colaboradores.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SleekTextSecondary),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    Button(
                        onClick = { onHrLogin() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SleekBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_hr_submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Acessar como RH",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Demo Quick Select Section (makes testing and demonstrating very friendly)
        if (!isHrSelection) {
            Text(
                "Acesso rápido para demonstração:",
                style = MaterialTheme.typography.labelMedium.copy(color = SleekTextSecondary),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                OutlinedButton(
                    onClick = { onLogin("1001", "Ana Silva") },
                    border = BorderStroke(1.dp, SleekBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = SleekTextPrimary
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Ana (Home Office)", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { onLogin("1002", "Carlos Souza") },
                    border = BorderStroke(1.dp, SleekBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = SleekTextPrimary
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Carlos (Escritório)", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Switch Mode Link
        Text(
            text = if (isHrSelection) "Entrar como Colaborador" else "Entrar como Gestor de RH",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = SleekBlue
            ),
            modifier = Modifier
                .clickable { isHrSelection = !isHrSelection }
                .padding(12.dp)
                .testTag("switch_login_mode_link")
        )
    }
}

@Composable
fun EmployeeDashboard(
    viewModel: PontoViewModel,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val myRecords by viewModel.myRecords.collectAsState()
    val myRequests by viewModel.myRequests.collectAsState()
    val nextSuggestedType by viewModel.nextSuggestedType.collectAsState()

    var showClockInDialog by remember { mutableStateOf(false) }
    var showAdjustmentDialog by remember { mutableStateOf(false) }

    // State for local dynamic live clock
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(key1 = true) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale.getDefault())
    val hourOfDay = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)

    val greeting = when {
        hourOfDay in 6..12 -> "Bom dia"
        hourOfDay in 13..18 -> "Boa tarde"
        else -> "Boa noite"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SleekBg)
    ) {
        // App Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Profile Avatar Placeholder
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(SleekBlue, CircleShape)
                            .border(BorderStroke(2.dp, Color.White), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentUser?.name?.take(2)?.uppercase() ?: "CO",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "$greeting,",
                            color = SleekTextSecondary,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = currentUser?.name ?: "Colaborador",
                            color = SleekTextPrimary,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // Styled square logout button matching the Sleek design header button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(BorderStroke(1.dp, SleekBorder), RoundedCornerShape(12.dp))
                        .clickable { onLogout() }
                        .testTag("employee_logout_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sair",
                        tint = SleekTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header spacing
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Live Clock Card (Sleek Blue solid card with white elements and tabular clock numbers)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SleekBlue),
                    shape = RoundedCornerShape(32.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dateFormat.format(Date(currentTimeMillis)).uppercase(),
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = timeFormat.format(Date(currentTimeMillis)),
                            color = Color.White,
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sugerido: $nextSuggestedType",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { showClockInDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = SleekBlue
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("registrar_ponto_button"),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                // Sleek indicator dot matching HTML style: <div class="w-3 h-3 bg-blue-600 rounded-full"></div>
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(SleekBlue, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "REGISTRAR PONTO",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Summary Grid Row (ENTRADA, ALMOÇO, TOTAL HOJE)
            item {
                val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                val todayRecords = myRecords.filter {
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it.timestamp)) == todayStr
                }
                
                val entradaTime = todayRecords.firstOrNull { it.type == "Entrada" }?.let {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                } ?: "--:--"
                
                val almocoTime = todayRecords.firstOrNull { it.type == "Intervalo" }?.let {
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.timestamp))
                } ?: "--:--"
                
                var totalMinutes = 0L
                val sortedToday = todayRecords.sortedBy { it.timestamp }
                var lastInTime: Long? = null
                for (r in sortedToday) {
                    if (r.type == "Entrada" || r.type == "Retorno") {
                        lastInTime = r.timestamp
                    } else if ((r.type == "Intervalo" || r.type == "Saída") && lastInTime != null) {
                        totalMinutes += (r.timestamp - lastInTime) / (60 * 1000)
                        lastInTime = null
                    }
                }
                if (lastInTime != null) {
                    totalMinutes += (System.currentTimeMillis() - lastInTime) / (60 * 1000)
                }
                val hours = totalMinutes / 60
                val minutes = totalMinutes % 60
                val totalStr = if (totalMinutes > 0) String.format(Locale.getDefault(), "%02d:%02d", hours, minutes) else "--:--"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Entry Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SleekBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "ENTRADA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekTextMuted,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                entradaTime,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekTextPrimary
                                )
                            )
                        }
                    }

                    // Lunch Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SleekBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "ALMOÇO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekTextMuted,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                almocoTime,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekTextPrimary
                                )
                            )
                        }
                    }

                    // Total Worked Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SleekBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "TOTAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekTextMuted,
                                    fontSize = 10.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                totalStr,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SleekBlue
                                )
                            )
                        }
                    }
                }
            }

            // Quick Request Adjustment trigger banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SleekBlueLight.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, SleekBlue.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showAdjustmentDialog = true }
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NoteAdd,
                                contentDescription = null,
                                tint = SleekBlue,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Esqueceu de bater o ponto?",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SleekBlue
                                    )
                                )
                                Text(
                                    "Solicite uma correção/ajuste ao RH",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = SleekTextSecondary
                                    )
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Criar",
                            tint = SleekBlue
                        )
                    }
                }
            }

            // Tabs / Section Title
            item {
                Text(
                    text = "Meus Registros Recentes",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // List of today's / recent clock-ins
            if (myRecords.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SleekBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = SleekTextSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Nenhum ponto registrado hoje.",
                                color = SleekTextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(myRecords) { record ->
                    TimeRecordRow(record)
                }
            }

            // My Requests Section
            if (myRequests.isNotEmpty()) {
                item {
                    Text(
                        text = "Minhas Solicitações de Ajuste",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SleekTextPrimary
                        ),
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                items(myRequests) { request ->
                    AdjustmentRequestRow(request)
                }
            }

            // Footer Spacer
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Interactive Dialogs
    if (showClockInDialog) {
        ConfirmClockInDialog(
            nextType = nextSuggestedType,
            onDismiss = { showClockInDialog = false },
            onConfirm = { location, notes ->
                viewModel.registerClockIn(location, notes)
                showClockInDialog = false
            }
        )
    }

    if (showAdjustmentDialog) {
        RequestAdjustmentDialog(
            onDismiss = { showAdjustmentDialog = false },
            onSubmit = { date, time, type, reason ->
                viewModel.requestAdjustment(date, time, type, reason)
                showAdjustmentDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HrDashboard(
    viewModel: PontoViewModel,
    onLogout: () -> Unit
) {
    val allRecords by viewModel.allRecords.collectAsState()
    val allRequests by viewModel.allRequests.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredRecords = remember(allRecords, searchQuery) {
        if (searchQuery.isEmpty()) {
            allRecords
        } else {
            allRecords.filter {
                it.employeeName.contains(searchQuery, ignoreCase = true) ||
                        it.employeeId.contains(searchQuery) ||
                        it.type.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SleekBg)
    ) {
        // App Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(SleekBlue, CircleShape)
                            .border(BorderStroke(2.dp, Color.White), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Painel Administrativo",
                            color = SleekTextPrimary,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Gestor de RH",
                            color = SleekTextSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                // Styled square logout button matching the Sleek design header button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(BorderStroke(1.dp, SleekBorder), RoundedCornerShape(12.dp))
                        .clickable { onLogout() }
                        .testTag("hr_logout_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sair",
                        tint = SleekTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        val pendingCount = allRequests.count { it.status == "Pendente" }

        // Statistics cards in row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SleekBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Batidas", style = MaterialTheme.typography.labelMedium, color = SleekTextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${allRecords.size}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = if (pendingCount > 0) SleekAmberBg else Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (pendingCount > 0) SleekAmber.copy(alpha = 0.3f) else SleekBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ajustes Pendentes", style = MaterialTheme.typography.labelMedium, color = SleekTextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "$pendingCount",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (pendingCount > 0) SleekAmber else SleekTextPrimary
                    )
                }
            }
        }

        // Navigation Tabs
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = Color.White,
            contentColor = SleekBlue,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = SleekBlue
                )
            }
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Solicitações (${pendingCount})", fontWeight = FontWeight.Bold, color = if (activeTab == 0) SleekBlue else SleekTextSecondary) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Ver Registros", fontWeight = FontWeight.Bold, color = if (activeTab == 1) SleekBlue else SleekTextSecondary) }
            )
        }

        // Tab Contents
        when (activeTab) {
            0 -> {
                // Pending adjustments queue
                if (allRequests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SleekEmerald,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Tudo em dia!",
                                style = MaterialTheme.typography.titleMedium.copy(color = SleekTextPrimary),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Não há solicitações de ajuste pendentes.",
                                color = SleekTextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(allRequests) { request ->
                            HrAdjustmentRequestCard(
                                request = request,
                                onApprove = { viewModel.approveAdjustment(it) },
                                onReject = { viewModel.rejectAdjustment(it) }
                            )
                        }
                    }
                }
            }
            1 -> {
                // Searchable, list of everyone's entries
                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Filtrar por nome ou matrícula...", color = SleekTextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SleekTextPrimary,
                            unfocusedTextColor = SleekTextPrimary,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = SleekBlue,
                            unfocusedBorderColor = SleekBorder,
                            cursorColor = SleekBlue
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.People, contentDescription = null, tint = SleekTextSecondary)
                        }
                    )

                    if (filteredRecords.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Nenhum registro encontrado.", color = SleekTextSecondary)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredRecords) { record ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, SleekBorder)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    record.employeeName,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SleekTextPrimary
                                                )
                                                Text(
                                                    "ID: ${record.employeeId}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SleekTextSecondary
                                                )
                                            }

                                            PontoTypeTag(record.type)
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = if (record.location == "Home Office") Icons.Outlined.Home else Icons.Outlined.Work,
                                                    contentDescription = null,
                                                    tint = SleekTextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    record.location,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SleekTextSecondary
                                                )
                                            }

                                            Text(
                                                text = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(record.timestamp)),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = SleekBlue
                                            )
                                        }

                                        if (record.notes.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SleekBg)
                                                    .border(BorderStroke(1.dp, SleekBorder), RoundedCornerShape(8.dp))
                                                    .padding(8.dp)
                                            ) {
                                                Text(
                                                    "Obs: ${record.notes}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = SleekTextSecondary
                                                )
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
    }
}

@Composable
fun TimeRecordRow(record: TimeRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SleekBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Circle visual representation
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            when (record.type) {
                                "Entrada" -> SleekEmeraldBg
                                "Intervalo" -> SleekAmberBg
                                "Retorno" -> SleekBlueLight
                                else -> SleekRoseBg
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (record.type) {
                            "Entrada" -> Icons.Default.Done
                            "Intervalo" -> Icons.Default.Timer
                            "Retorno" -> Icons.Default.Schedule
                            else -> Icons.Default.Close
                        },
                        contentDescription = null,
                        tint = when (record.type) {
                            "Entrada" -> SleekEmerald
                            "Intervalo" -> SleekAmber
                            "Retorno" -> SleekBlue
                            else -> SleekRose
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        record.type,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = SleekTextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            record.location,
                            style = MaterialTheme.typography.labelSmall,
                            color = SleekTextSecondary
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(record.timestamp)),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = SleekTextPrimary
                    )
                    Text(
                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(record.timestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = SleekTextSecondary
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))

                // GEO OK Badge matching HTML style
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SleekBg)
                        .border(BorderStroke(1.dp, SleekBorder), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "GEO OK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = SleekTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun AdjustmentRequestRow(request: AdjustmentRequest) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SleekBorder),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = SleekTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Ajuste: ${request.requestedDate} às ${request.requestedTime}",
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Status Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (request.status) {
                                "Pendente" -> SleekAmberBg
                                "Aprovado" -> SleekEmeraldBg
                                else -> SleekRoseBg
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        request.status,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (request.status) {
                            "Pendente" -> SleekAmber
                            "Aprovado" -> SleekEmerald
                            else -> SleekRose
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Tipo sugerido: ${request.type}",
                style = MaterialTheme.typography.bodySmall,
                color = SleekTextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Motivo: ${request.reason}",
                style = MaterialTheme.typography.bodySmall,
                color = SleekTextSecondary
            )
        }
    }
}

@Composable
fun HrAdjustmentRequestCard(
    request: AdjustmentRequest,
    onApprove: (AdjustmentRequest) -> Unit,
    onReject: (AdjustmentRequest) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SleekBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        request.employeeName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = SleekTextPrimary
                    )
                    Text(
                        "Matrícula: ${request.employeeId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SleekTextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (request.status) {
                                "Pendente" -> SleekAmberBg
                                "Aprovado" -> SleekEmeraldBg
                                else -> SleekRoseBg
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        request.status,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (request.status) {
                            "Pendente" -> SleekAmber
                            "Aprovado" -> SleekEmerald
                            else -> SleekRose
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SleekBg, RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, SleekBorder), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Horário Solicitado: ", fontWeight = FontWeight.Bold, color = SleekTextPrimary, style = MaterialTheme.typography.bodySmall)
                    Text("${request.requestedDate} às ${request.requestedTime} (${request.type})", color = SleekTextSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("Motivo do Ajuste: ", fontWeight = FontWeight.Bold, color = SleekTextPrimary, style = MaterialTheme.typography.bodySmall)
                    Text(request.reason, style = MaterialTheme.typography.bodySmall, color = SleekTextSecondary)
                }
            }

            if (request.status == "Pendente") {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { onReject(request) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SleekRose),
                        border = BorderStroke(1.dp, SleekRose.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("Rejeitar")
                    }

                    Button(
                        onClick = { onApprove(request) },
                        colors = ButtonDefaults.buttonColors(containerColor = SleekEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Aprovar Ponto")
                    }
                }
            }
        }
    }
}

@Composable
fun PontoTypeTag(type: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                when (type) {
                    "Entrada" -> SleekEmeraldBg
                    "Intervalo" -> SleekAmberBg
                    "Retorno" -> SleekBlueLight
                    else -> SleekRoseBg
                }
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            type,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = when (type) {
                "Entrada" -> SleekEmerald
                "Intervalo" -> SleekAmber
                "Retorno" -> SleekBlue
                else -> SleekRose
            }
        )
    }
}

@Composable
fun ConfirmClockInDialog(
    nextType: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var selectedLocation by remember { mutableStateOf("Home Office") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedLocation, notes) },
                colors = ButtonDefaults.buttonColors(containerColor = SleekBlue, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("dialog_confirm_button")
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SleekTextSecondary),
                border = BorderStroke(1.dp, SleekBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancelar")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = SleekBlue,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Registrar: $nextType", color = SleekTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Selecione seu local de trabalho atual e confirme o registro do ponto digital.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SleekTextSecondary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text("Local:", fontWeight = FontWeight.Bold, color = SleekTextPrimary, style = MaterialTheme.typography.bodySmall)

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLocation = "Home Office" }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedLocation == "Home Office",
                            onClick = { selectedLocation = "Home Office" },
                            colors = RadioButtonDefaults.colors(selectedColor = SleekBlue)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Home Office", style = MaterialTheme.typography.bodyMedium, color = SleekTextPrimary)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLocation = "Escritório" }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedLocation == "Escritório",
                            onClick = { selectedLocation = "Escritório" },
                            colors = RadioButtonDefaults.colors(selectedColor = SleekBlue)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Escritório", style = MaterialTheme.typography.bodyMedium, color = SleekTextPrimary)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLocation = "Externa" }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = selectedLocation == "Externa",
                            onClick = { selectedLocation = "Externa" },
                            colors = RadioButtonDefaults.colors(selectedColor = SleekBlue)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Visita Externa", style = MaterialTheme.typography.bodyMedium, color = SleekTextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observação (opcional)", color = SleekTextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SleekTextPrimary,
                        unfocusedTextColor = SleekTextPrimary,
                        focusedBorderColor = SleekBlue,
                        unfocusedBorderColor = SleekBorder,
                        cursorColor = SleekBlue
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}

@Composable
fun RequestAdjustmentDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Entrada") }
    var reason by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Autofill date today to make it easy
    LaunchedEffect(key1 = true) {
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        date = todayStr
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        time = timeStr
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (date.isNotEmpty() && time.isNotEmpty() && reason.isNotEmpty()) {
                        onSubmit(date, time, type, reason)
                    } else {
                        Toast.makeText(context, "Por favor, preencha todos os campos.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SleekBlue, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("dialog_request_submit")
            ) {
                Text("Enviar Solicitação")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SleekTextSecondary),
                border = BorderStroke(1.dp, SleekBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancelar")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.NoteAdd,
                    contentDescription = null,
                    tint = SleekBlue,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Solicitar Ajuste", color = SleekTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Solicite correções de ponto caso tenha esquecido ou ocorrido algum erro operacional.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SleekTextSecondary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Data (dd/mm/aaaa)", color = SleekTextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SleekTextPrimary,
                        unfocusedTextColor = SleekTextPrimary,
                        focusedBorderColor = SleekBlue,
                        unfocusedBorderColor = SleekBorder,
                        cursorColor = SleekBlue
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Horário (hh:mm)", color = SleekTextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SleekTextPrimary,
                        unfocusedTextColor = SleekTextPrimary,
                        focusedBorderColor = SleekBlue,
                        unfocusedBorderColor = SleekBorder,
                        cursorColor = SleekBlue
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Tipo de Marcação:", fontWeight = FontWeight.Bold, color = SleekTextPrimary, style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Entrada", "Intervalo", "Retorno", "Saída").forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = type == item,
                                onClick = { type = item },
                                colors = RadioButtonDefaults.colors(selectedColor = SleekBlue)
                            )
                            Text(item, style = MaterialTheme.typography.bodySmall, color = SleekTextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Justificativa / Motivo", color = SleekTextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SleekTextPrimary,
                        unfocusedTextColor = SleekTextPrimary,
                        focusedBorderColor = SleekBlue,
                        unfocusedBorderColor = SleekBorder,
                        cursorColor = SleekBlue
                    ),
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}

@Composable
fun ReceiptDialog(
    record: TimeRecord,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val mockNsd = remember { (100000000..999999999).random() }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = SleekBlue, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Fechar")
            }
        },
        dismissButton = {
            IconButton(
                onClick = {
                    Toast.makeText(context, "Comprovante compartilhado com sucesso!", Toast.LENGTH_SHORT).show()
                }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Compartilhar", tint = SleekBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Compartilhar", color = SleekBlue, fontWeight = FontWeight.Bold)
                }
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SleekEmerald,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Ponto Registrado!",
                    fontWeight = FontWeight.Bold,
                    color = SleekTextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SleekBg, RoundedCornerShape(16.dp))
                    .border(BorderStroke(1.dp, SleekBorder), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "COMPROVANTE DE REGISTRO DE PONTO",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = SleekTextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "--------------------------------------",
                    fontFamily = FontFamily.Monospace,
                    color = SleekBorder
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Colaborador:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = SleekTextSecondary)
                    Text(record.employeeName, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Matrícula:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = SleekTextSecondary)
                    Text(record.employeeId, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tipo:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = SleekTextSecondary)
                    Text(record.type, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Local:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = SleekTextSecondary)
                    Text(record.location, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Data:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = SleekTextSecondary)
                    Text(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(record.timestamp)), fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Horário:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = SleekTextSecondary)
                    Text(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(record.timestamp)), fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekTextPrimary)
                }

                Text(
                    text = "--------------------------------------",
                    fontFamily = FontFamily.Monospace,
                    color = SleekBorder
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("NSD Serial:", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = SleekTextSecondary)
                    Text("#$mockNsd", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = SleekTextPrimary)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Assinado Digitalmente",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SleekEmerald
                )

                Text(
                    text = "Este documento serve como comprovante legal de jornada conforme normas trabalhistas vigentes.",
                    fontSize = 9.sp,
                    color = SleekTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}
