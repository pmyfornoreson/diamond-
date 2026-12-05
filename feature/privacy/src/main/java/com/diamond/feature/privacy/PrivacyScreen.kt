package com.diamond.feature.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class PrivacyViewModel @Inject constructor() : ViewModel() {
    var appLock by mutableStateOf(true)
    var hideNotifContent by mutableStateOf(true)
    var incognito by mutableStateOf(false)
}

@Composable
fun PrivacyScreen(vm: PrivacyViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Privacy", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        RowItem("App lock", if (vm.appLock) "ON" else "OFF") { vm.appLock = !vm.appLock }
        RowItem("Hide notif content", if (vm.hideNotifContent) "ON" else "OFF") { vm.hideNotifContent = !vm.hideNotifContent }
        RowItem("Incognito pill", if (vm.incognito) "ON" else "OFF") { vm.incognito = !vm.incognito }
        Spacer(Modifier.height(8.dp))
        Text("Permissions dashboard", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
private fun RowItem(label: String, value: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = Color(0xFF7C4DFF), fontSize = 12.sp, modifier = Modifier.clickable { onClick() })
    }
}
