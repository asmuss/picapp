package com.example.picapp

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private val HGreen      = Color(0xFF2EAA5B)
private val HGreenLight = Color(0xFFE8F9EF)
private val HNavy       = Color(0xFF1A1A2E)
private val HMuted      = Color(0xFF9AA5B4)

private data class EventCategory(val emoji: String, val name: String, val city: String, val seats: Int)
private data class RideItem(
    val from: String, val to: String,
    val dateTime: String, val duration: String, val eventType: String,
    val driverInitials: String, val driverName: String,
    val rating: String, val numRides: Int,
    val price: Int, val seats: Int
)

private val eventCategories = listOf(
    EventCategory("🎵", "Concert",  "Stockholm",  12),
    EventCategory("⚽", "Football", "Gothenburg",  8),
    EventCategory("🎭", "Theatre",  "Malmö",       5),
    EventCategory("🎮", "Gaming",   "Uppsala",     3),
)

private val allRides = listOf(
    // Football
    RideItem("Stockholm",  "Friends Arena",   "Tomorrow, 18:30", "45 min", "Football", "M", "Marcus", "4.9", 47, 85, 2),
    RideItem("Gothenburg", "Ullevi Stadium",  "Saturday, 14:00", "30 min", "Football", "SA", "Sofia A.",  "4.7", 23, 60, 3),
    RideItem("Malmö",      "Malmö Stadium",   "Friday, 19:00",   "25 min", "Football", "EK", "Erik K.",   "4.8", 31, 55, 1),
    RideItem("Stockholm",  "Tele2 Arena",     "Sunday, 15:00",   "40 min", "Football", "TL", "Tobias L.", "4.6", 19, 70, 2),
    // Concert
    RideItem("Stockholm",  "Avicii Arena",    "Tonight, 20:00",  "35 min", "Concert",  "LN", "Lena N.",   "4.6", 18, 75, 3),
    RideItem("Uppsala",    "Konserthuset",    "Saturday, 19:30", "20 min", "Concert",  "PH", "Peter H.",  "4.9", 52, 50, 2),
    RideItem("Gothenburg", "Ullevi Arena",    "Sunday, 18:00",   "30 min", "Concert",  "ML", "Maria L.",  "4.5",  9, 65, 4),
    RideItem("Malmö",      "Malmö Live",      "Friday, 20:30",   "15 min", "Concert",  "FS", "Fatima S.", "4.8", 27, 55, 1),
    // Theatre
    RideItem("Malmö",      "Malmö Opera",     "Tomorrow, 18:00", "15 min", "Theatre",  "AK", "Anna K.",   "5.0",  8, 45, 4),
    RideItem("Stockholm",  "Dramaten",        "Friday, 18:30",   "30 min", "Theatre",  "CL", "Carl L.",   "4.5", 14, 65, 2),
    RideItem("Gothenburg", "Göteborgsoperan", "Saturday, 17:00", "20 min", "Theatre",  "IB", "Ida B.",    "4.7", 11, 50, 3),
    // Gaming
    RideItem("Uppsala",    "Expo Center",     "Saturday, 10:00", "20 min", "Gaming",   "JB", "Johan B.",  "4.3",  6, 40, 4),
    RideItem("Stockholm",  "Gaming Expo",     "Sunday, 11:00",   "40 min", "Gaming",   "MS", "Maja S.",   "4.7", 12, 70, 2),
    RideItem("Uppsala",    "LAN Party Hall",  "Friday, 16:00",   "15 min", "Gaming",   "NG", "Niklas G.", "4.4",  3, 35, 3),
)

private val popularRides = allRides.filter { it.eventType == "Football" }.take(2)

// ── Root screen — owns all shared state ──────────────────────────────────────

@Composable
fun HomeScreen() {
    var selectedTab      by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var searchQuery      by remember { mutableStateOf("") }
    val bookedRides      = remember { mutableStateListOf<RideItem>() }

    when {
        selectedTab == 1 -> SearchScreen(
            initialQuery  = searchQuery,
            bookedRides   = bookedRides,
            selectedTab   = selectedTab,
            onTabSelected = { selectedTab = it; searchQuery = "" }
        )
        selectedTab == 2 -> BookingsScreen(
            bookedRides   = bookedRides,
            selectedTab   = selectedTab,
            onTabSelected = { selectedTab = it }
        )
        selectedTab == 3 -> ProfileScreen(
            bookedRides   = bookedRides,
            selectedTab   = selectedTab,
            onTabSelected = { selectedTab = it }
        )
        selectedCategory != null -> {
            val cat = eventCategories.first { it.name == selectedCategory }
            CategoryRidesScreen(
                category      = cat,
                rides         = allRides.filter { it.eventType == cat.name },
                bookedRides   = bookedRides,
                selectedTab   = selectedTab,
                onTabSelected = { selectedTab = it; selectedCategory = null },
                onBack        = { selectedCategory = null }
            )
        }
        else -> HomeContent(
            selectedTab     = selectedTab,
            onTabSelected   = { selectedTab = it },
            onCategoryClick = { selectedCategory = it },
            bookedRides     = bookedRides,
            onSearch        = { query -> searchQuery = query; selectedTab = 1 }
        )
    }
}

// ── Home content ──────────────────────────────────────────────────────────────

@Composable
private fun HomeContent(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onCategoryClick: (String) -> Unit,
    bookedRides: MutableList<RideItem>,
    onSearch: (String) -> Unit
) {
    var toQuery by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {

                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                            .background(Brush.verticalGradient(listOf(Color(0xFF1DB954), Color(0xFF2EAA5B))))
                    ) {
                        Box(Modifier.size(180.dp).offset(x = 230.dp, y = (-40).dp)
                            .clip(CircleShape).background(Color.White.copy(alpha = 0.07f)))
                        Box(Modifier.size(110.dp).offset(x = 290.dp, y = 50.dp)
                            .clip(CircleShape).background(Color.White.copy(alpha = 0.05f)))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 52.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text("Good morning", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
                                Text("Asmus Lægteskov", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("Where are you going?", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
                            }

                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 138.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Search, null, tint = HGreen, modifier = Modifier.size(22.dp))
                                Column(modifier = Modifier.padding(start = 10.dp)) {
                                    Text("FROM", fontSize = 11.sp, color = HMuted, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                    Text("Stockholm", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = HNavy)
                                }
                            }
                            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                HorizontalDivider(modifier = Modifier.align(Alignment.Center).padding(start = 32.dp, end = 40.dp), color = Color(0xFFE4EBF3))
                                Box(
                                    modifier = Modifier.align(Alignment.CenterEnd).size(30.dp).clip(CircleShape)
                                        .border(1.dp, Color(0xFFDDE3EE), CircleShape).background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) { Text("⇅", fontSize = 14.sp, color = HNavy) }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null,
                                    tint = if (toQuery.isEmpty()) HMuted else HGreen,
                                    modifier = Modifier.size(22.dp))
                                Column(modifier = Modifier.padding(start = 10.dp).weight(1f)) {
                                    Text("TO", fontSize = 11.sp, color = HMuted, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                    Box {
                                        if (toQuery.isEmpty()) {
                                            Text("Where? (e.g. event venue)", fontSize = 15.sp, color = HMuted.copy(alpha = 0.7f))
                                        }
                                        BasicTextField(
                                            value = toQuery,
                                            onValueChange = { toQuery = it },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = HNavy)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { onSearch(toQuery) },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = HGreen)
                            ) { Text("Search rides", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text("UPCOMING EVENTS NEAR YOU",
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HMuted, letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 20.dp, bottom = 12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    eventCategories.forEach { event ->
                        EventCard(event, onClick = { onCategoryClick(event.name) })
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text("POPULAR RIDES THIS WEEK",
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HMuted, letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 20.dp, bottom = 12.dp))
                popularRides.forEach { ride ->
                    RideCard(
                        ride     = ride,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        isBooked = bookedRides.contains(ride),
                        onBook   = { if (!bookedRides.contains(ride)) bookedRides.add(ride) }
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
            HomeBottomNavBar(selectedTab, onTabSelected)
        }


    }
}

// ── Category rides screen ─────────────────────────────────────────────────────

@Composable
private fun CategoryRidesScreen(
    category: EventCategory,
    rides: List<RideItem>,
    bookedRides: MutableList<RideItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFF1DB954), Color(0xFF2EAA5B))))
                ) {
                    Box(
                        modifier = Modifier.padding(start = 16.dp, top = 50.dp).size(40.dp)
                            .clip(CircleShape).background(Color.White.copy(alpha = 0.2f))
                            .clickable(remember { MutableInteractionSource() }, null) { onBack() },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }

                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 20.dp)) {
                        Text("${category.emoji}  ${category.name}", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text("${rides.size} rides available", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (rides.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("No rides available for ${category.name}.", color = HMuted, fontSize = 15.sp)
                    }
                } else {
                    rides.forEach { ride ->
                        RideCard(
                            ride     = ride,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            isBooked = bookedRides.contains(ride),
                            onBook   = { if (!bookedRides.contains(ride)) bookedRides.add(ride) }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
            HomeBottomNavBar(selectedTab, onTabSelected)
        }
    }
}

// ── Bookings screen ───────────────────────────────────────────────────────────

@Composable
private fun BookingsScreen(
    bookedRides: MutableList<RideItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(140.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF1DB954), Color(0xFF2EAA5B))))
            ) {
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, bottom = 20.dp)) {
                    Text("My Bookings", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (bookedRides.isEmpty()) "No upcoming rides"
                        else "${bookedRides.size} upcoming ride${if (bookedRides.size > 1) "s" else ""}",
                        color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp
                    )
                }
            }

            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Spacer(Modifier.height(16.dp))
                if (bookedRides.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎟️", fontSize = 56.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("No bookings yet", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HNavy)
                            Spacer(Modifier.height(6.dp))
                            Text("Book a ride to see it here", fontSize = 14.sp, color = HMuted)
                        }
                    }
                } else {
                    bookedRides.toList().forEach { ride ->
                        BookedRideCard(
                            ride     = ride,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            onRemove = { bookedRides.remove(ride) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            HomeBottomNavBar(selectedTab, onTabSelected)
        }
    }
}

// ── Search screen ────────────────────────────────────────────────────────────

@Composable
private fun SearchScreen(
    initialQuery: String = "",
    bookedRides: MutableList<RideItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    var query          by remember { mutableStateOf(initialQuery) }
    var activeFilter   by remember { mutableStateOf("All") }
    val filters        = listOf("All") + eventCategories.map { it.name }

    val results = allRides.filter { ride ->
        val matchesFilter = activeFilter == "All" || ride.eventType == activeFilter
        val q = query.trim().lowercase()
        val matchesQuery  = q.isEmpty() ||
            ride.from.lowercase().contains(q) ||
            ride.to.lowercase().contains(q) ||
            ride.eventType.lowercase().contains(q) ||
            ride.driverName.lowercase().contains(q)
        matchesFilter && matchesQuery
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA))) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header + search bar
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF1DB954), Color(0xFF2EAA5B))))
            ) {
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
                    Text("Search Rides", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    // Search input
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(Color.White).padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Search, null, tint = HMuted, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            if (query.isEmpty()) {
                                Text("City, venue or event type…", color = HMuted, fontSize = 15.sp)
                            }
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.fillMaxWidth().padding(start = 30.dp),
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = HNavy)
                        )
                    }
                }
            }

            // Filter chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    val active = filter == activeFilter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (active) HGreen else Color.White)
                            .border(1.dp, if (active) HGreen else Color(0xFFE4EBF3), RoundedCornerShape(20.dp))
                            .clickable { activeFilter = filter }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(filter, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            color = if (active) Color.White else HMuted)
                    }
                }
            }

            // Results
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                if (results.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 60.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔍", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("No rides found", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HNavy)
                            Spacer(Modifier.height(6.dp))
                            Text("Try a different search or filter", fontSize = 14.sp, color = HMuted)
                        }
                    }
                } else {
                    Text("${results.size} ride${if (results.size > 1) "s" else ""} found",
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = HMuted, letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(start = 20.dp, bottom = 4.dp))
                    results.forEach { ride ->
                        RideCard(
                            ride     = ride,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            isBooked = bookedRides.contains(ride),
                            onBook   = { if (!bookedRides.contains(ride)) bookedRides.add(ride) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            HomeBottomNavBar(selectedTab, onTabSelected)
        }
    }
}

// ── Profile screen ────────────────────────────────────────────────────────────

@Composable
private fun ProfileScreen(
    bookedRides: List<RideItem>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA))) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {

                // Green header with avatar
                Box(
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                        .background(Brush.verticalGradient(listOf(Color(0xFF1DB954), Color(0xFF2EAA5B))))
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(72.dp).clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape)
                                .background(Color.White.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("AL", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Asmus Lægteskov", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("asmus.l@hotmail.com", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard("🎟️", "${bookedRides.size}", "Bookings", Modifier.weight(1f))
                    StatCard("⭐", "5.0", "Rating",   Modifier.weight(1f))
                    StatCard("🚗", "12",  "Rides",    Modifier.weight(1f))
                }

                Spacer(Modifier.height(24.dp))

                // Settings section
                Text("ACCOUNT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HMuted,
                    letterSpacing = 1.sp, modifier = Modifier.padding(start = 20.dp, bottom = 8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        ProfileRow(Icons.Default.Person,       "Edit profile",      "Update your name and photo")
                        HorizontalDivider(color = Color(0xFFE4EBF3), modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileRow(Icons.Default.Notifications, "Notifications",    "Manage alerts and reminders")
                        HorizontalDivider(color = Color(0xFFE4EBF3), modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileRow(Icons.Default.Lock,          "Privacy & safety", "ID verification and data")
                        HorizontalDivider(color = Color(0xFFE4EBF3), modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileRow(Icons.Default.Language,      "Language",         "English")
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text("SUPPORT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HMuted,
                    letterSpacing = 1.sp, modifier = Modifier.padding(start = 20.dp, bottom = 8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        ProfileRow(Icons.Default.Help,        "Help center",   "FAQs and contact")
                        HorizontalDivider(color = Color(0xFFE4EBF3), modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileRow(Icons.Default.Info,        "About PicApp",  "Version 1.0.0")
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Log out button
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(50.dp),
                    shape  = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEEEE))
                ) {
                    Text("Log out", color = Color(0xFFD9534F), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Spacer(Modifier.height(24.dp))
            }

            HomeBottomNavBar(selectedTab, onTabSelected)
        }
    }
}

@Composable
private fun StatCard(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HNavy)
            Text(label, fontSize = 12.sp, color = HMuted)
        }
    }
}

@Composable
private fun ProfileRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable {}.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(HGreenLight),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = HGreen, modifier = Modifier.size(18.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = HNavy)
            Text(subtitle, fontSize = 12.sp, color = HMuted)
        }
        Icon(Icons.Default.ChevronRight, null, tint = HMuted, modifier = Modifier.size(20.dp))
    }
}

// ── Shared composables ────────────────────────────────────────────────────────

@Composable
private fun EventCard(event: EventCategory, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(110.dp).clickable { onClick() },
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(event.emoji, fontSize = 32.sp)
            Spacer(Modifier.height(6.dp))
            Text(event.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HNavy)
            Text(event.city, fontSize = 12.sp, color = HMuted)
            Spacer(Modifier.height(8.dp))
            Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(HGreenLight).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text("${event.seats} Events", fontSize = 12.sp, color = HGreen, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun RideCard(
    ride: RideItem,
    modifier: Modifier = Modifier,
    isBooked: Boolean = false,
    onBook: () -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("${ride.from}  →  ${ride.to}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HNavy)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ⓘ", fontSize = 13.sp, color = HMuted)
                Spacer(Modifier.width(6.dp))
                Text("${ride.dateTime} · ${ride.duration} · ${ride.eventType}", fontSize = 13.sp, color = HMuted)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(HGreen), contentAlignment = Alignment.Center) {
                        Text(ride.driverInitials, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(ride.driverName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = HNavy)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐", fontSize = 12.sp)
                            Text(" ${ride.rating} · ${ride.numRides} rides", fontSize = 12.sp, color = HMuted)
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${ride.price} SEK", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HGreen)
                    Text("${ride.seats} seats", fontSize = 12.sp, color = HMuted)
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick  = onBook,
                enabled  = !isBooked,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor        = if (isBooked) HGreenLight else HGreen,
                    disabledContainerColor = HGreenLight
                )
            ) {
                Text(
                    text       = if (isBooked) "✓  Booked" else "Book ride",
                    color      = if (isBooked) HGreen else Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun BookedRideCard(ride: RideItem, modifier: Modifier = Modifier, onRemove: () -> Unit = {}) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape  = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text("${ride.from}  →  ${ride.to}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HNavy)
                Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(HGreenLight).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("Booked", fontSize = 11.sp, color = HGreen, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ⓘ", fontSize = 13.sp, color = HMuted)
                Spacer(Modifier.width(6.dp))
                Text("${ride.dateTime} · ${ride.duration} · ${ride.eventType}", fontSize = 13.sp, color = HMuted)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(HGreen), contentAlignment = Alignment.Center) {
                    Text(ride.driverInitials, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(ride.driverName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = HNavy)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⭐", fontSize = 12.sp)
                        Text(" ${ride.rating} · ${ride.numRides} rides", fontSize = 12.sp, color = HMuted)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("${ride.price} SEK", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = HGreen)
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick  = onRemove,
                modifier = Modifier.fillMaxWidth().height(40.dp),
                shape    = RoundedCornerShape(12.dp),
                border   = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD9534F)),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD9534F))
            ) {
                Icon(Icons.Default.Close, null, modifier = Modifier.size(6.dp))
                Spacer(Modifier.width(4.dp))
                Text("Cancel booking", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun HomeBottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shadowElevation = 12.dp, color = Color.White) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceAround) {
            listOf(
                Triple(Icons.Default.Home,      "Home",     0),
                Triple(Icons.Default.Search,    "Search",   1),
                Triple(Icons.Default.DateRange, " My bookings", 2),
                Triple(Icons.Default.Person,    "Profile",  3),
            ).forEach { (icon, label, index) ->
                val active = selectedTab == index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable(remember { MutableInteractionSource() }, null) { onTabSelected(index) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(icon, label, tint = if (active) HGreen else HMuted, modifier = Modifier.size(24.dp))
                    Text(label, fontSize = 11.sp,
                        color      = if (active) HGreen else HMuted,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}