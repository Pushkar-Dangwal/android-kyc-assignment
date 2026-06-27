package com.example.android_kyc_assignment.presentation.accounts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.android_kyc_assignment.domain.model.AccountType
import com.example.android_kyc_assignment.domain.model.CustomerAccount
import com.example.android_kyc_assignment.domain.model.KycStatus
import com.example.android_kyc_assignment.presentation.common.EmptyState
import com.example.android_kyc_assignment.presentation.common.ErrorState
import com.example.android_kyc_assignment.presentation.common.LoadingState
import com.example.android_kyc_assignment.presentation.model.ScreenState
import com.example.android_kyc_assignment.presentation.util.asMoney
import org.koin.androidx.compose.koinViewModel

@Composable
fun AccountsRoute(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenAccount: (Int) -> Unit,
    viewModel: AccountsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    AccountsScreen(
        state = state,
        darkTheme = darkTheme,
        onToggleTheme = onToggleTheme,
        onRetry = viewModel::refresh,
        onSearch = viewModel::onQueryChange,
        onStatusSelected = viewModel::onStatusSelected,
        onTypeSelected = viewModel::onTypeSelected,
        onOpenAccount = onOpenAccount
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccountsScreen(
    state: ScreenState<AccountsUiState>,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onRetry: () -> Unit,
    onSearch: (String) -> Unit,
    onStatusSelected: (KycStatus) -> Unit,
    onTypeSelected: (AccountType?) -> Unit,
    onOpenAccount: (Int) -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Digital Bank", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Relationship manager KYC", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onToggleTheme) {
                    Icon(if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode, contentDescription = "Toggle theme")
                }
            }

            Spacer(Modifier.height(16.dp))

            when (state) {
                ScreenState.Loading -> LoadingState(Modifier.weight(1f))
                is ScreenState.Error -> ErrorState(state.message, onRetry, Modifier.weight(1f))
                is ScreenState.Data -> {
                    val data = state.value
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = data.query,
                        onValueChange = onSearch,
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        placeholder = { Text("Search name or account number") },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = data.selectedType == null, onClick = { onTypeSelected(null) }, label = { Text("All") })
                        AccountType.entries.forEach { type ->
                            FilterChip(selected = data.selectedType == type, onClick = { onTypeSelected(type) }, label = { Text(type.label) })
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    TabRow(selectedTabIndex = if (data.selectedStatus == KycStatus.Verified) 0 else 1) {
                        Tab(
                            selected = data.selectedStatus == KycStatus.Verified,
                            onClick = { onStatusSelected(KycStatus.Verified) },
                            text = { Text("VERIFIED") }
                        )
                        Tab(
                            selected = data.selectedStatus == KycStatus.Pending,
                            onClick = { onStatusSelected(KycStatus.Pending) },
                            text = { Text("PENDING") }
                        )
                    }

                    data.offlineMessage?.let {
                        Text(
                            text = "Showing cached accounts",
                            modifier = Modifier.padding(top = 8.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (data.accounts.isEmpty()) {
                        EmptyState("No accounts found", Modifier.weight(1f))
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(164.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(data.accounts, key = { it.id }) { account ->
                                AccountCard(account = account, onClick = { onOpenAccount(account.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountCard(account: CustomerAccount, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                AccountPhoto(account, 42)
                Spacer(Modifier.weight(1f))
                StatusBadge(account.kycStatus)
            }
            Spacer(Modifier.height(10.dp))
            Text(account.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(account.maskedAccountNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            Text(account.balance.asMoney(account.currency), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Text(account.accountType.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun AccountPhoto(account: CustomerAccount, size: Int) {
    val model = account.selfiePath ?: account.avatarUrl
    AsyncImage(
        model = model,
        contentDescription = null,
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun StatusBadge(status: KycStatus) {
    val verified = status == KycStatus.Verified
    Surface(
        shape = RoundedCornerShape(50),
        color = if (verified) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (verified) {
                Icon(Icons.Outlined.Verified, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = if (verified) "VERIFIED" else "PENDING",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (verified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}
