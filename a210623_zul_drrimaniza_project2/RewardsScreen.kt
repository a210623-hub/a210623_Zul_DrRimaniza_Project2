package com.example.a210623_zul_drrimaniza_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class VoucherItem(
    val id: Int,
    val shop: String,
    val emoji: String,
    val discount: String,
    val pointsRequired: Int,
    val isRedeemed: Boolean = false
)

@Composable
fun RewardsScreen(navController: NavController, vm: HygieneViewModel) {

    val vouchers = remember {
        listOf(
            VoucherItem(1, "Tealive", "🧋", "10% OFF", 50),
            VoucherItem(2, "Coffee Bean & Tea Leaf", "☕", "15% OFF", 100),
            VoucherItem(3, "Chatime", "🍵", "10% OFF", 50),
            VoucherItem(4, "Boost Juice", "🥤", "20% OFF", 150),
            VoucherItem(5, "Starbucks", "⭐", "15% OFF", 100)
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(bottomStart = 45.dp, bottomEnd = 45.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎁", fontSize = 36.sp)
                Text("Your Reward Points", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text("${vm.points} pts", color = Color.Yellow, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text("AVAILABLE VOUCHERS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(vouchers) { voucher ->
                VoucherCard(voucher = voucher, userPoints = vm.points)
            }
        }
    }
}

@Composable
fun VoucherCard(voucher: VoucherItem, userPoints: Int) {
    val canAfford = userPoints >= voucher.pointsRequired
    val bgColor = if (canAfford) MaterialTheme.colorScheme.primaryContainer else Color(0xFFFFF3E0)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = bgColor)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(voucher.emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(voucher.shop, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(voucher.discount, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("Requires ${voucher.pointsRequired} pts", fontSize = 11.sp, color = Color.Gray)
            }
            if (canAfford) {
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFD4EDDA)) {
                    Text("Eligible", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            } else {
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFFE0B2)) {
                    Text("Not enough\npts", modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100), textAlign = TextAlign.Center)
                }
            }
        }
    }
}
