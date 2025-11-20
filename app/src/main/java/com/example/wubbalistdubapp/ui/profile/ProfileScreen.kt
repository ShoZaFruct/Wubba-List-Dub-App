package com.example.wubbalistdubapp.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wubbalistdubapp.domain.model.Profile
import com.example.wubbalistdubapp.ui.components.Avatar

@Composable
fun ProfileRoute(
    onEdit: () -> Unit,
    vm: ProfileViewModel = viewModel()
) {
    val profile by vm.profile.collectAsState()
    val ctx = LocalContext.current

    ProfileScreen(
        profile = profile,
        onResumeClick = { vm.downloadResume(ctx) },
        onEdit = {
            vm.refresh()
            onEdit()
        }
    )
}

@Composable
fun ProfileScreen(
    profile: Profile,
    onResumeClick: () -> Unit,
    onEdit: () -> Unit
) {
    Surface {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Профиль",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Редактировать"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Avatar(
                uri = profile.avatarUri.orEmpty(),
                size = 120.dp,
                onClick = { }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = profile.fullName.orEmpty().ifBlank { "Имя не указано" },
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            val time = profile.favoritePairTime
            if (!time.isNullOrBlank()) {
                Text(
                    text = "Время любимой пары: $time",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onResumeClick,
                enabled = !profile.resumeUrl.isNullOrBlank()
            ) {
                Text(text = "Резюме")
            }
        }
    }
}
