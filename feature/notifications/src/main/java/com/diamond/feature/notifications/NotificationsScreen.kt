package com.diamond.feature.notifications

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.diamond.core.data.db.NotificationEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.diamond.core.data.db.NotificationDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class NotificationsViewModel @Inject constructor(dao: NotificationDao) : ViewModel() {
    val items: StateFlow<List<NotificationEntity>> = dao.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

@Composable
fun NotificationsScreen(vm: NotificationsViewModel = hiltViewModel()) {
    val items by vm.items.collectAsState()
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("Notifications", modifier = Modifier.padding(8.dp))
        LazyColumn {
            items(items) { n ->
                Column(Modifier.padding(8.dp)) {
                    Text(n.title, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Text(n.text)
                    Text(n.packageName, fontSize = 11.sp)
                }
            }
        }
    }
}
