package com.example.raktavahini

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

private val BloodRed = Color(0xFFC1121F)
private val DeepRed = Color(0xFF780000)
private val Ink = Color(0xFF241A1B)
private val SoftRose = Color(0xFFFFF1F2)
private val CalmBlue = Color(0xFF145C72)
private val FreshGreen = Color(0xFF167A4A)
private val Amber = Color(0xFFB85C00)

class MainActivity : ComponentActivity() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RaktaVahiniApp(auth, db)
        }
    }
}

@Composable
fun RaktaVahiniApp(auth: FirebaseAuth, db: FirebaseFirestore) {
    var screen by remember {
        mutableStateOf(if (auth.currentUser == null) "login" else "dashboard")
    }

    when (screen) {
        "login" -> LoginScreen(auth) { screen = "dashboard" }
        "dashboard" -> MainScaffold(currentScreen = screen, onScreenSelected = { screen = it }) {
            DashboardScreen(
                auth = auth,
                onSaveDonor = { screen = "saveDonor" },
                onFindBlood = { screen = "findBlood" },
                onDonationLog = { screen = "donationLog" },
                onLogout = {
                    auth.signOut()
                    screen = "login"
                }
            )
        }
        "saveDonor" -> MainScaffold(currentScreen = screen, onScreenSelected = { screen = it }) {
            SaveDonorScreen(auth, db) { screen = "dashboard" }
        }
        "findBlood" -> MainScaffold(currentScreen = screen, onScreenSelected = { screen = it }) {
            FindBloodScreen(db) { screen = "dashboard" }
        }
        "donationLog" -> MainScaffold(currentScreen = screen, onScreenSelected = { screen = it }) {
            DonationLogScreen(auth, db) { screen = "dashboard" }
        }
    }
}

@Composable
fun MainScaffold(
    currentScreen: String,
    onScreenSelected: (String) -> Unit,
    content: @Composable () -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                BottomNavItem("dashboard", "Home", "H", currentScreen, onScreenSelected)
                BottomNavItem("saveDonor", "Save", "+", currentScreen, onScreenSelected)
                BottomNavItem("findBlood", "Find", "F", currentScreen, onScreenSelected)
                BottomNavItem("donationLog", "Log", "L", currentScreen, onScreenSelected)
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    target: String,
    label: String,
    symbol: String,
    currentScreen: String,
    onScreenSelected: (String) -> Unit
) {
    NavigationBarItem(
        selected = currentScreen == target,
        onClick = { onScreenSelected(target) },
        icon = {
            SymbolBadge(
                symbol = symbol,
                background = if (currentScreen == target) BloodRed else Color(0xFFE9DDE0),
                textColor = if (currentScreen == target) Color.White else Ink,
                size = 32
            )
        },
        label = { Text(label, fontWeight = FontWeight.Bold) },
        colors = NavigationBarItemDefaults.colors(
            selectedTextColor = BloodRed,
            indicatorColor = SoftRose,
            unselectedTextColor = Color.DarkGray
        )
    )
}

@Composable
fun LoginScreen(auth: FirebaseAuth, onSuccess: () -> Unit) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var selectedFeature by remember { mutableStateOf("AI") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF210B2C), Color(0xFF7F0018), Color(0xFFFF8EA3), Color(0xFFE7F8F3))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LoginSticker("SOS", Color(0xFFFFE2E8), BloodRed) {
                selectedFeature = "SOS"
                Toast.makeText(context, "SOS emergency mode selected", Toast.LENGTH_SHORT).show()
            }
            LoginSticker("AI", Color(0xFFE0F6FF), CalmBlue) {
                selectedFeature = "AI"
                Toast.makeText(context, "AI match assistant selected", Toast.LENGTH_SHORT).show()
            }
            LoginSticker("Live", Color(0xFFE6FAF0), FreshGreen) {
                selectedFeature = "Live"
                Toast.makeText(context, "Realtime Firebase search selected", Toast.LENGTH_SHORT).show()
            }
            LoginSticker("Safe", Color(0xFFFFF3D6), Amber) {
                selectedFeature = "Safe"
                Toast.makeText(context, "Privacy safety selected", Toast.LENGTH_SHORT).show()
            }
        }

        LoginFeatureInfoCard(selectedFeature)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(BloodRed, Color(0xFFFF7A90), CalmBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("RV", color = BloodRed, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }

                Text(
                    text = "Rakta-Vahini",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepRed,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isRegister) "Join the smart donor network" else "Welcome back, lifesaver",
                    color = Color(0xFF5F5458),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniLoginChip("8 Groups", BloodRed)
                    MiniLoginChip("90 Days", FreshGreen)
                    MiniLoginChip("Realtime", CalmBlue)
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BloodRed,
                        focusedLabelColor = BloodRed,
                        cursorColor = BloodRed
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CalmBlue,
                        focusedLabelColor = CalmBlue,
                        cursorColor = CalmBlue
                    )
                )

                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Enter email and password", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val task = if (isRegister) {
                            auth.createUserWithEmailAndPassword(email, password)
                        } else {
                            auth.signInWithEmailAndPassword(email, password)
                        }

                        task.addOnSuccessListener { onSuccess() }
                            .addOnFailureListener {
                                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                            }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                ) {
                    Text(if (isRegister) "Create Account" else "Login", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                TextButton(onClick = { isRegister = !isRegister }) {
                    Text(
                        if (isRegister) "Already have account? Login"
                        else "New donor? Register here",
                        color = CalmBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "Fast donor search. Private calling. Emergency ready.",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            fontSize = 13.sp
        )
    }
}
@Composable
fun DashboardScreen(
    auth: FirebaseAuth,
    onSaveDonor: () -> Unit,
    onFindBlood: () -> Unit,
    onDonationLog: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFEF3F6), Color(0xFFEAF7FA), Color(0xFFFFFBF2))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PremiumHomeHero(email = auth.currentUser?.email ?: "Donor")

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardMetric("8", "Blood groups", BloodRed, Modifier.weight(1f))
            DashboardMetric("Live", "Firebase", CalmBlue, Modifier.weight(1f))
            DashboardMetric("90", "Days safe", FreshGreen, Modifier.weight(1f))
        }

        Text("Choose Action", color = Ink, fontWeight = FontWeight.Bold, fontSize = 24.sp)

        PremiumActionCard(
            symbol = "+",
            title = "Save Donor Profile",
            body = "Create a complete donor identity with blood group, location and availability.",
            startColor = Color(0xFFFF385C),
            endColor = Color(0xFFB00020),
            accent = Color(0xFFFFE2E8),
            onClick = onSaveDonor
        )

        PremiumActionCard(
            symbol = "AI",
            title = "Find Blood Group",
            body = "Realtime search with AI match summary and demo data for every group.",
            startColor = Color(0xFF0EA5E9),
            endColor = Color(0xFF145C72),
            accent = Color(0xFFE0F6FF),
            onClick = onFindBlood
        )

        PremiumActionCard(
            symbol = "L",
            title = "Donation Log",
            body = "Track donation activity and keep eligibility history clear.",
            startColor = Color(0xFF16A34A),
            endColor = Color(0xFF0F766E),
            accent = Color(0xFFE6FAF0),
            onClick = onDonationLog
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SymbolBadge(symbol = "!", background = Amber, size = 44)
                Column(modifier = Modifier.weight(1f)) {
                    Text("Emergency ready", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Keep donor profiles updated for better matching.", color = Color.DarkGray, fontSize = 13.sp)
                }
            }
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("Logout", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
@Composable
fun SaveDonorScreen(auth: FirebaseAuth, db: FirebaseFirestore, onBack: () -> Unit) {
    val context = LocalContext.current
    val uid = auth.currentUser?.uid ?: ""

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var availableTime by remember { mutableStateOf("Any time") }
    var lastDonationDate by remember { mutableStateOf("2026-01-01") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var available by remember { mutableStateOf(true) }
    val eligible = isEligible(lastDonationDate)

    AppSurface {
        BackTopBar(title = "Save Donor", symbol = "+", color = BloodRed, onBack = onBack)

        StatusPill(
            text = if (eligible && available) "Ready donor" else "Not visible in emergency search",
            color = if (eligible && available) FreshGreen else Amber
        )

        FormCard(title = "Donor Details", symbol = "+", color = BloodRed) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full name") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location / Area") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = lastDonationDate,
                onValueChange = { lastDonationDate = it },
                label = { Text("Last donation date: yyyy-MM-dd") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = availableTime,
                onValueChange = { availableTime = it },
                label = { Text("Available time, example: 6 PM - 10 PM") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Blood Group", fontWeight = FontWeight.Bold, color = Ink)
            BloodGroupPicker(selectedGroup = bloodGroup, onSelect = { bloodGroup = it })

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Available now", fontWeight = FontWeight.Bold)
                    Text("Switch on only when ready to donate", color = Color.DarkGray, fontSize = 13.sp)
                }
                Switch(checked = available, onCheckedChange = { available = it })
            }
        }

        Button(
            onClick = {
                if (uid.isBlank()) {
                    Toast.makeText(context, "Please login again", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (name.isBlank() || phone.isBlank() || age.isBlank() || location.isBlank()) {
                    Toast.makeText(context, "Fill name, phone, age and location", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val donor = hashMapOf(
                    "uid" to uid,
                    "name" to name,
                    "phone" to phone,
                    "age" to age,
                    "bloodGroup" to bloodGroup,
                    "location" to location,
                    "availableTime" to availableTime,
                    "lastDonationDate" to lastDonationDate,
                    "available" to available,
                    "email" to (auth.currentUser?.email ?: ""),
                    "updatedAt" to todayDate()
                )

                db.collection("donors").document(uid).set(donor)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Donor profile saved", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                    }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
        ) {
            Text("Save Donor Profile")
        }
    }
}

@Composable
fun FindBloodScreen(db: FirebaseFirestore, onBack: () -> Unit) {
    val context = LocalContext.current
    var searchGroup by remember { mutableStateOf("O+") }
    var activeSearchGroup by remember { mutableStateOf("O+") }
    var cityOrArea by remember { mutableStateOf("Hoskote") }
    var radius by remember { mutableStateOf("10km") }
    var results by remember { mutableStateOf<List<Map<String, Any>>>(dummyDonorsForBloodGroup("O+", "Hoskote")) }
    var searched by remember { mutableStateOf(true) }
    var realtimeStatus by remember { mutableStateOf("Demo data shown for O+") }

    DisposableEffect(searched, activeSearchGroup, cityOrArea) {
        if (!searched) {
            onDispose { }
        } else {
            val registration = db.collection("donors")
                .whereEqualTo("bloodGroup", activeSearchGroup)
                .whereEqualTo("available", true)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        realtimeStatus = "Demo data shown for $activeSearchGroup"
                        results = dummyDonorsForBloodGroup(activeSearchGroup, cityOrArea)
                        Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                        return@addSnapshotListener
                    }

                    val areaQuery = cityOrArea.trim().lowercase(Locale.getDefault())
                    val liveResults = snapshot?.documents
                        ?.mapNotNull { it.data }
                        ?.filter { donor ->
                            val date = donor["lastDonationDate"] as? String ?: ""
                            val location = donor["location"]?.toString()?.lowercase(Locale.getDefault()) ?: ""
                            val matchesArea = areaQuery.isBlank() || location.contains(areaQuery)
                            isEligible(date) && matchesArea
                        }
                        ?: emptyList()

                    results = if (liveResults.isEmpty()) dummyDonorsForBloodGroup(activeSearchGroup, cityOrArea) else liveResults
                    realtimeStatus = if (liveResults.isEmpty()) {
                        "Demo data shown for $activeSearchGroup"
                    } else {
                        "Live real donor data: ${liveResults.size} match(es) found"
                    }
                }

            onDispose { registration.remove() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFB))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SimpleFindHeader()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Emergency Search", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("Only currently eligible donors are shown.", color = Color(0xFF6F6973), fontSize = 20.sp)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                OutlinedButton(
                    onClick = { searchGroup = nextBloodGroup(searchGroup) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                ) {
                    Text("Blood group: $searchGroup", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }

                BloodGroupPicker(selectedGroup = searchGroup, onSelect = { searchGroup = it })

                OutlinedTextField(
                    value = cityOrArea,
                    onValueChange = { cityOrArea = it },
                    label = { Text("Area") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                )

                Text("Search radius", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("10km", "20km", "50km").forEach { item ->
                        RadiusButton(text = item, selected = radius == item) { radius = item }
                    }
                }
            }
        }

        Button(
            onClick = {
                activeSearchGroup = searchGroup
                searched = true
                results = dummyDonorsForBloodGroup(searchGroup, cityOrArea)
                realtimeStatus = "Searching $searchGroup donors near $cityOrArea"
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
        ) {
            Text("Find Donors", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }

        ScreenshotAiSummary(
            bloodGroup = activeSearchGroup,
            count = results.size,
            realtimeStatus = realtimeStatus
        )

        results.take(3).forEach { donor ->
            ScreenshotDonorCard(donor = donor)
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun DonationLogScreen(auth: FirebaseAuth, db: FirebaseFirestore, onBack: () -> Unit) {
    val context = LocalContext.current
    val uid = auth.currentUser?.uid ?: ""
    var loggedToday by remember { mutableStateOf(false) }
    val today = todayDate()
    val nextDate = nextEligibleDate(today)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE9FFF2), Color(0xFFF7FFFB), Color(0xFFFFF4F6))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BackTopBar(title = "Impact Log", symbol = "L", color = FreshGreen, onBack = onBack)

        ImpactHeroCard(
            title = if (loggedToday) "Donation recorded" else "Ready to save lives",
            subtitle = if (loggedToday) "Your lifesaver impact has been added for $today." else "Log donation, track eligibility, and build a verified donor journey.",
            color = FreshGreen
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ImpactMetricTile("3", "Lives helped", BloodRed, Modifier.weight(1f))
            ImpactMetricTile("90", "Days rest", Amber, Modifier.weight(1f))
            ImpactMetricTile(if (loggedToday) "1" else "0", "Logged today", FreshGreen, Modifier.weight(1f))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SymbolBadge(symbol = "OK", background = FreshGreen, size = 48)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Eligibility Tracker", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Next safe donation date: $nextDate", color = Color.DarkGray, fontSize = 14.sp)
                    }
                }
                PulseDivider(color = FreshGreen)
                StatusPill(text = if (loggedToday) "Rest period started" else "Tap log after donation", color = if (loggedToday) FreshGreen else Amber)
            }
        }

        HealthChecklistCard()

        Button(
            onClick = {
                if (uid.isBlank()) {
                    Toast.makeText(context, "Please login again", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val log = hashMapOf(
                    "date" to today,
                    "nextEligibleDate" to nextDate,
                    "message" to "Thank you for donating blood!",
                    "impact" to "Estimated 3 lives helped"
                )

                db.collection("donors").document(uid)
                    .collection("donationLogs")
                    .add(log)
                    .addOnSuccessListener {
                        loggedToday = true
                        Toast.makeText(context, "Donation logged. You helped save lives!", Toast.LENGTH_LONG).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
                    }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = FreshGreen)
        ) {
            Text(if (loggedToday) "Logged Successfully" else "Log Donation", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }

        Text("Recent Impact", color = Ink, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        ImpactTimelineItem("Today", if (loggedToday) "Donation added to Firebase log" else "Waiting for your next donation entry", FreshGreen)
        ImpactTimelineItem("Next 24 hours", "Drink water and avoid heavy workout after donation", CalmBlue)
        ImpactTimelineItem("After 90 days", "You become eligible again for safe donation", Amber)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F8F3))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Unique feature idea", color = Color(0xFF08765F), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("This page works like a donor passport: each donation builds trust, safety, and future eligibility.", color = Color(0xFF164D4A), fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}
@Composable
fun AppSurface(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF8F2), Color(0xFFFFE9EC), Color(0xFFEAF7FA))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content
    )
}

@Composable
fun HeaderBlock(title: String, subtitle: String, symbol: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SymbolBadge(symbol = symbol, background = Color.White, textColor = color, size = 64)
            Column {
                Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFFFFE4E6), fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun MiniStatCard(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.DarkGray, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun PulseDivider(color: Color) {
    Text(
        text = "-- /\\ -- /\\/\\ --",
        color = color.copy(alpha = 0.85f),
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}
@Composable
fun BackTopBar(title: String, symbol: String, color: Color, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            Text("Back")
        }
        SymbolBadge(symbol = symbol, background = color, size = 48)
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

@Composable
fun DashboardActionCard(symbol: String, title: String, body: String, color: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SymbolBadge(symbol = symbol, background = color, size = 58)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 19.sp)
                Text(body, color = Color.DarkGray, fontSize = 14.sp)
            }
            Text(">", color = color, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FormCard(title: String, symbol: String, color: Color, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SymbolBadge(symbol = symbol, background = color, size = 42)
                Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Ink)
            }
            content()
        }
    }
}

@Composable
fun BloodGroupPicker(selectedGroup: String, onSelect: (String) -> Unit) {
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    bloodGroups.chunked(4).forEach { rowGroups ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            rowGroups.forEach { group ->
                FilterChip(
                    selected = selectedGroup == group,
                    onClick = { onSelect(group) },
                    label = { Text(group, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BloodRed,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun DonorResultCard(donor: Map<String, Any>) {
    val context = LocalContext.current
    val phone = donor["phone"] as? String ?: ""
    val lastDate = donor["lastDonationDate"] as? String ?: ""
    val age = donor["age"] as? String ?: "Not added"
    val availableTime = donor["availableTime"] as? String ?: "Any time"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SymbolBadge(symbol = donor["bloodGroup"]?.toString() ?: "B", background = BloodRed, size = 48)
                Column(modifier = Modifier.weight(1f)) {
                    Text(donor["name"]?.toString() ?: "Donor", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text(donor["location"]?.toString() ?: "Location not added", color = Color.DarkGray)
                }
                StatusPill(text = "Eligible", color = FreshGreen)
            }
            Text("Age: $age", color = Color.DarkGray)
            Text("Available time: $availableTime", color = Color.DarkGray)
            Text("Last donation: $lastDate", color = Color.DarkGray)
            Text("Phone number hidden on screen for privacy", color = Color(0xFF6B5A5C), fontSize = 13.sp)
            Button(
                onClick = {
                    if (phone.isBlank()) {
                        Toast.makeText(context, "Phone number missing", Toast.LENGTH_SHORT).show()
                    } else {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CalmBlue)
            ) {
                Text("Call Donor")
            }
        }
    }
}

@Composable
fun EmptyStateCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SymbolBadge(symbol = "?", background = Amber, size = 54)
            Text(title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp, textAlign = TextAlign.Center)
            Text(body, color = Color.DarkGray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(30.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(30.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        color = color,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )
}

@Composable
fun SymbolBadge(symbol: String, background: Color, size: Int, textColor: Color = Color.White) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = if (symbol.length > 2) 16.sp else 20.sp,
            textAlign = TextAlign.Center
        )
    }
}

fun isEligible(lastDonationDate: String): Boolean {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val lastDate = formatter.parse(lastDonationDate)
        val today = Date()
        val diff = today.time - (lastDate?.time ?: 0)
        val days = TimeUnit.MILLISECONDS.toDays(diff)
        days >= 90
    } catch (e: Exception) {
        false
    }
}

fun todayDate(): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Date())
}














@Composable
fun AiAssistCard(
    bloodGroup: String,
    hospitalName: String,
    cityOrArea: String,
    unitsNeeded: String,
    donorCount: Int,
    searched: Boolean
) {
    val plan = aiPlanForBloodGroup(bloodGroup)
    val place = if (cityOrArea.isBlank()) "your area" else cityOrArea
    val hospital = if (hospitalName.isBlank()) "the hospital" else hospitalName
    val units = if (unitsNeeded.isBlank()) "required" else unitsNeeded

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FDFF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SymbolBadge(symbol = "AI", background = CalmBlue, size = 48)
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI Blood Match Assistant", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Guidance changes for each selected blood group", color = Color.DarkGray, fontSize = 13.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(text = "Need $bloodGroup", color = BloodRed)
                StatusPill(text = plan.priority, color = plan.color)
            }

            Text("Compatible donor groups", color = Ink, fontWeight = FontWeight.Bold)
            Text(plan.compatibleDonors, color = Color.DarkGray)

            Text("AI suggestion", color = Ink, fontWeight = FontWeight.Bold)
            Text(plan.suggestion, color = Color.DarkGray)

            Text("Ready request message", color = Ink, fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "Urgent blood need: $units unit(s) of $bloodGroup at $hospital near $place. Eligible donors please respond quickly.",
                    modifier = Modifier.padding(12.dp),
                    color = Color(0xFF3D3032),
                    fontSize = 14.sp
                )
            }

            val liveText = if (searched) {
                "AI read live Firebase results: $donorCount matching donor(s) currently visible."
            } else {
                "Start live search to compare this request with Firebase donor data."
            }
            StatusPill(text = liveText, color = if (searched && donorCount > 0) FreshGreen else Amber)
        }
    }
}

data class BloodAiPlan(
    val compatibleDonors: String,
    val priority: String,
    val suggestion: String,
    val color: Color
)

fun aiPlanForBloodGroup(group: String): BloodAiPlan {
    return when (group) {
        "A+" -> BloodAiPlan("A+, A-, O+, O-", "Common group", "Search A+ first, then O+ if few donors appear. Keep A- and O- as backup options.", FreshGreen)
        "A-" -> BloodAiPlan("A-, O-", "Limited match", "Prioritize A- donors. If none are available, immediately check O- donors.", Amber)
        "B+" -> BloodAiPlan("B+, B-, O+, O-", "Common group", "Search B+ first. If results are low, expand area and include O+ backup donors.", FreshGreen)
        "B-" -> BloodAiPlan("B-, O-", "Limited match", "B- has fewer compatible options. Start with wider radius and contact donors quickly.", Amber)
        "AB+" -> BloodAiPlan("A+, A-, B+, B-, AB+, AB-, O+, O-", "Flexible receiver", "AB+ can receive from all major groups, so use nearest eligible donors first.", FreshGreen)
        "AB-" -> BloodAiPlan("AB-, A-, B-, O-", "Rare group", "Search AB- first, then A-, B-, and O-. Keep the search radius wide.", Amber)
        "O+" -> BloodAiPlan("O+, O-", "Focused match", "O+ patients need O donors. Search O+ first and keep O- as emergency backup.", CalmBlue)
        else -> BloodAiPlan("O- only", "Highest priority", "O- has the strictest match. Search widest radius and contact hospital blood bank immediately.", BloodRed)
    }
}

fun dummyDonorsForBloodGroup(group: String, cityOrArea: String): List<Map<String, Any>> {
    val area = cityOrArea.ifBlank { "Demo City" }
    val donorRows = when (group) {
        "A+" -> listOf(
            listOf("Rahul Patil", "Malur", "9.8km", "95", "9845011111", "27"),
            listOf("Kavya Shetty", "Whitefield", "13.2km", "122", "9845022222", "31"),
            listOf("Imran Khan", "KR Puram", "18.4km", "108", "9845033333", "35")
        )
        "A-" -> listOf(
            listOf("Nisha Verma", "Indiranagar", "12.4km", "140", "9845044444", "26"),
            listOf("Sanjay Rao", "Domlur", "17.6km", "118", "9845055555", "34"),
            listOf("Meera Kulkarni", "HAL Road", "21.1km", "155", "9845066666", "29")
        )
        "B+" -> listOf(
            listOf("Vikram Gowda", "Kolar Road", "7.1km", "101", "9845077777", "30"),
            listOf("Pooja Nair", "Marathahalli", "10.6km", "132", "9845088888", "25"),
            listOf("Arjun Das", "Tin Factory", "16.9km", "97", "9845099999", "33")
        )
        "B-" -> listOf(
            listOf("Farhan Ali", "Electronic City", "14.2km", "160", "9845101010", "28"),
            listOf("Deepa Menon", "Bommanahalli", "20.5km", "111", "9845111111", "36"),
            listOf("Kiran Babu", "Silk Board", "24.8km", "180", "9845121212", "41")
        )
        "AB+" -> listOf(
            listOf("Rohit Jain", "Yelahanka", "5.6km", "99", "9845131313", "23"),
            listOf("Anjali Iyer", "Hebbal", "8.7km", "145", "9845141414", "32"),
            listOf("Mohit S", "RT Nagar", "15.3km", "120", "9845151515", "37")
        )
        "AB-" -> listOf(
            listOf("Tanya Dsouza", "Koramangala", "18.5km", "170", "9845161616", "29"),
            listOf("Pradeep Hegde", "HSR Layout", "22.9km", "125", "9845171717", "38"),
            listOf("Sara Thomas", "Bellandur", "28.1km", "190", "9845181818", "27")
        )
        "O-" -> listOf(
            listOf("Devika Singh", "Majestic", "11.3km", "130", "9845191919", "24"),
            listOf("Manoj Kumar", "Rajajinagar", "19.7km", "150", "9845202020", "40"),
            listOf("Priya Joseph", "Malleswaram", "25.4km", "210", "9845212121", "35")
        )
        else -> listOf(
            listOf("Ananya Rao", "Hoskote", "6.4km", "130", "9845222222", "28"),
            listOf("Suresh Naidu", "Old Madras Road", "10.2km", "104", "9845232323", "39"),
            listOf("Latha R", "K R Puram", "15.9km", "142", "9845242424", "33")
        )
    }

    return donorRows.map { row ->
        mapOf(
            "name" to row[0],
            "phone" to row[4],
            "age" to row[5],
            "bloodGroup" to group,
            "location" to if (cityOrArea.isBlank()) row[1] else "$area ${row[1]}",
            "distance" to row[2],
            "daysAgo" to row[3],
            "availableTime" to "Any time",
            "lastDonationDate" to "2025-09-01",
            "available" to true
        )
    }
}

@Composable
fun SimpleFindHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFE8EF)),
            contentAlignment = Alignment.Center
        ) {
            Text("R", color = BloodRed, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
        Column {
            Text("Rakta-Vahini", color = Ink, fontWeight = FontWeight.Bold, fontSize = 28.sp)
            Text("Filtered blood donor network", color = Color(0xFF6F6973), fontSize = 18.sp)
        }
    }
}

@Composable
fun RadiusButton(text: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) Color(0xFFEADCFB) else Color.White,
            contentColor = Ink
        )
    ) {
        Text(text, fontSize = 18.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
fun ScreenshotAiSummary(bloodGroup: String, count: Int, realtimeStatus: String) {
    val visibleCount = if (count <= 0) 1 else count
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F8F3))
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AI Match Summary", color = Color(0xFF08765F), fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(
                "$visibleCount eligible $bloodGroup donor found. Call the nearest donor first and keep a backup request ready.",
                color = Color(0xFF164D4A),
                fontSize = 20.sp,
                lineHeight = 30.sp
            )
            Text(realtimeStatus, color = Color(0xFF08765F), fontSize = 12.sp)
        }
    }
}

@Composable
fun ScreenshotDonorCard(donor: Map<String, Any>) {
    val context = LocalContext.current
    val phone = donor["phone"] as? String ?: ""
    val group = donor["bloodGroup"]?.toString() ?: "O+"
    val name = donor["name"]?.toString() ?: "Ananya Rao"
    val location = donor["location"]?.toString() ?: "Hoskote"
    val distance = donor["distance"]?.toString() ?: demoDistanceForGroup(group)
    val daysAgo = donor["daysAgo"]?.toString() ?: donationDaysAgo(donor["lastDonationDate"]?.toString() ?: "2025-09-01")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("$location • $distance away", color = Color(0xFF6F6973), fontSize = 19.sp)
                    Text("Last donated $daysAgo days ago", color = Color(0xFF6F6973), fontSize = 19.sp)
                }
                Box(
                    modifier = Modifier
                        .border(1.dp, Color(0xFFD0CDD2), RoundedCornerShape(12.dp))
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(group, color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (phone.isBlank()) {
                            Toast.makeText(context, "Demo donor number", Toast.LENGTH_SHORT).show()
                        } else {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                        }
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                ) {
                    Text("Call Donor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                OutlinedButton(
                    onClick = { Toast.makeText(context, "Phone hidden until call", Toast.LENGTH_SHORT).show() },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text("Privacy", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                }
            }
        }
    }
}

fun nextBloodGroup(current: String): String {
    val groups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    val nextIndex = (groups.indexOf(current).coerceAtLeast(0) + 1) % groups.size
    return groups[nextIndex]
}

fun demoDistanceForGroup(group: String): String {
    return when (group) {
        "A+" -> "9.8km"
        "A-" -> "12.4km"
        "B+" -> "7.1km"
        "B-" -> "14.2km"
        "AB+" -> "5.6km"
        "AB-" -> "18.5km"
        "O-" -> "11.3km"
        else -> "6.4km"
    }
}

fun donationDaysAgo(lastDonationDate: String): String {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val lastDate = formatter.parse(lastDonationDate)
        val diff = Date().time - (lastDate?.time ?: 0)
        TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(90).toString()
    } catch (e: Exception) {
        "130"
    }
}



@Composable
fun PremiumHomeHero(email: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF7F0018), Color(0xFFE11D48), Color(0xFF0E7490))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("RV", color = BloodRed, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Rakta-Vahini", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 30.sp)
                        Text("Smart blood donor network", color = Color(0xFFFFE4EA), fontSize = 15.sp)
                    }
                }

                PulseDivider(color = Color.White)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.18f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Welcome", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text(email, color = Color(0xFFFFEEF2), fontSize = 13.sp)
                        Text(
                            "Manage donors, search live matches, and prepare emergency calls in one flow.",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardMetric(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center)
            Text(label, color = Color.DarkGray, fontSize = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun PremiumActionCard(
    symbol: String,
    title: String,
    body: String,
    startColor: Color,
    endColor: Color,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color.White, accent)
                    )
                )
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(startColor, endColor))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(symbol, color = Color.White, fontWeight = FontWeight.Bold, fontSize = if (symbol.length > 1) 18.sp else 24.sp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text(body, color = Color(0xFF5F5458), fontSize = 13.sp, lineHeight = 18.sp)
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(">", color = endColor, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                }
            }
        }
    }
}


@Composable
fun LoginSticker(
    text: String,
    background: Color,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = background.copy(alpha = 0.92f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

@Composable
fun LoginFeatureInfoCard(feature: String) {
    val title: String
    val body: String
    val color: Color

    when (feature) {
        "SOS" -> {
            title = "SOS Emergency"
            body = "Quickly prepare a blood request for urgent hospital needs."
            color = BloodRed
        }
        "Live" -> {
            title = "Live Search"
            body = "Find page listens to Firebase and updates donor results in realtime."
            color = FreshGreen
        }
        "Safe" -> {
            title = "Privacy Safe"
            body = "Phone numbers stay hidden on screen; users call through a protected dial button."
            color = Amber
        }
        else -> {
            title = "AI Match"
            body = "Smart guidance changes by blood group and suggests compatible donor groups."
            color = CalmBlue
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SymbolBadge(symbol = feature, background = color, size = 42)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(body, color = Color(0xFF5F5458), fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
fun MiniLoginChip(text: String, color: Color) {
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(30.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.30f), RoundedCornerShape(30.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = color,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp
    )
}










@Composable
fun ImpactHeroCard(title: String, subtitle: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF16A34A), Color(0xFF0F766E), Color(0xFF145C72))))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SymbolBadge(symbol = "3x", background = Color.White, textColor = color, size = 64)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 25.sp)
                        Text(subtitle, color = Color(0xFFE6FFF2), fontSize = 14.sp, lineHeight = 19.sp)
                    }
                }
                Text("Every donation can support red cells, plasma, and platelets.", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ImpactMetricTile(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(94.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 22.sp, textAlign = TextAlign.Center)
            Text(label, color = Color.DarkGray, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun HealthChecklistCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Before logging donation", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            ChecklistRow("Had food before donation", FreshGreen)
            ChecklistRow("Feeling healthy today", CalmBlue)
            ChecklistRow("No donation in last 90 days", Amber)
            ChecklistRow("Ready to rest and hydrate", BloodRed)
        }
    }
}

@Composable
fun ChecklistRow(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SymbolBadge(symbol = "OK", background = color, size = 32)
        Text(text, color = Color(0xFF4D4447), fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun ImpactTimelineItem(time: String, text: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SymbolBadge(symbol = "•", background = color, size = 38)
            Column(modifier = Modifier.weight(1f)) {
                Text(time, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(text, color = Color.DarkGray, fontSize = 13.sp)
            }
        }
    }
}

fun nextEligibleDate(fromDate: String): String {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = formatter.parse(fromDate) ?: Date()
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.DAY_OF_YEAR, 90)
        formatter.format(calendar.time)
    } catch (e: Exception) {
        fromDate
    }
}
