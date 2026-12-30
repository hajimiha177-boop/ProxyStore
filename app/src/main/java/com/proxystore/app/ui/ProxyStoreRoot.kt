package com.proxystore.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.proxystore.app.ProxyStoreViewModel
import com.proxystore.app.StoreUiState
import com.proxystore.app.data.Airport
import com.proxystore.app.data.AirportCategory
import com.proxystore.app.data.AirportFilter
import com.proxystore.app.data.AuthorGroup
import com.proxystore.app.data.AuthorLinks
import com.proxystore.app.data.ClientFilter
import com.proxystore.app.data.DownloadStatus
import com.proxystore.app.data.DownloadTask
import com.proxystore.app.data.Platform
import com.proxystore.app.data.Popularity
import com.proxystore.app.data.ProxyCatalog
import com.proxystore.app.data.ProxyClient
import com.proxystore.app.data.SourceKind
import com.proxystore.app.ui.theme.AmberGlow
import com.proxystore.app.ui.theme.ClosedRose
import com.proxystore.app.ui.theme.CyanGlow
import com.proxystore.app.ui.theme.IndigoAccent
import com.proxystore.app.ui.theme.IndigoCard
import com.proxystore.app.ui.theme.IndigoDeep
import com.proxystore.app.ui.theme.NicheViolet
import com.proxystore.app.ui.theme.OpenGreen
import com.proxystore.app.ui.theme.TextMuted
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProxyStoreRoot(
    viewModel: ProxyStoreViewModel,
    onOpenUrl: (String) -> Unit,
    onInstallApk: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(state.snackbar) {
        state.snackbar?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeSnackbar()
        }
    }

    val selected = state.selectedClientId?.let { ProxyCatalog.byId(it) }

    Scaffold(
        containerColor = IndigoDeep,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ProxyStore", fontWeight = FontWeight.Bold)
                        Text("代理软件商店", style = MaterialTheme.typography.labelMedium, color = CyanGlow)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IndigoDeep, titleContentColor = Color.White),
            )
        },
        bottomBar = {
            if (selected == null) {
                NavigationBar(containerColor = Color(0xFF10162A)) {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        icon = { Icon(Icons.Filled.ShoppingBag, contentDescription = null) },
                        label = { Text("代理软件") },
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = { Icon(Icons.Filled.Public, contentDescription = null) },
                        label = { Text("主流机场") },
                    )
                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = { tab = 2 },
                        icon = { Icon(Icons.Filled.CloudDownload, contentDescription = null) },
                        label = { Text("下载收藏") },
                    )
                    NavigationBarItem(
                        selected = tab == 3,
                        onClick = { tab = 3 },
                        icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        label = { Text("作者专栏") },
                    )
                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Brush.verticalGradient(listOf(IndigoDeep, Color(0xFF10182C)))),
        ) {
            when {
                selected != null -> ClientDetailScreen(
                    client = selected,
                    state = state,
                    onBack = viewModel::closeClient,
                    onFavorite = { viewModel.toggleClientFavorite(selected.id) },
                    onOpenUrl = onOpenUrl,
                    onDownload = { url -> viewModel.startDownload(selected.name, url) },
                    onRetryRelease = { viewModel.refreshRelease(selected) },
                )
                tab == 0 -> StoreScreen(viewModel, state, onOpenClient = viewModel::openClient)
                tab == 1 -> AirportScreen(viewModel, state, onOpenUrl)
                tab == 2 -> DownloadsScreen(viewModel, state, onOpenUrl, onInstallApk)
                else -> AuthorColumnScreen(viewModel, state, onOpenUrl, onOpenClient = viewModel::openClient)
            }
        }
    }
}

@Composable
private fun StoreScreen(
    viewModel: ProxyStoreViewModel,
    state: StoreUiState,
    onOpenClient: (String) -> Unit,
) {
    val clients = viewModel.visibleClients()
    Column(Modifier.fillMaxSize()) {
        SearchField(state.query, viewModel::setQuery, "搜索名称、简介、协议或标签")
        ChipRow(ClientFilter.entries.map { it.label to (state.clientFilter == it) }) { index ->
            viewModel.setClientFilter(ClientFilter.entries[index])
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.clientFilter == ClientFilter.ALL && state.query.isBlank()) {
                item {
                    FeaturedAuthorBanner(onOpen = {
                        viewModel.setClientFilter(ClientFilter.AUTHOR)
                    })
                }
            }
            item {
                Text("共 ${clients.size} 款客户端", color = TextMuted, fontSize = 13.sp)
            }
            items(clients, key = { it.id }) { client ->
                ClientCard(
                    client = client,
                    favorite = state.favoriteClients.contains(client.id),
                    onClick = { onOpenClient(client.id) },
                    onFavorite = { viewModel.toggleClientFavorite(client.id) },
                )
            }
        }
    }
}

@Composable
private fun AuthorColumnScreen(
    viewModel: ProxyStoreViewModel,
    state: StoreUiState,
    onOpenUrl: (String) -> Unit,
    onOpenClient: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { AuthorHeaderCard(onOpenUrl) }
        item { SectionTitle("作者原创代理与网络工具") }
        items(ProxyCatalog.authorOriginals, key = { it.id }) { client ->
            ClientCard(
                client = client,
                favorite = state.favoriteClients.contains(client.id),
                onClick = { onOpenClient(client.id) },
                onFavorite = { viewModel.toggleClientFavorite(client.id) },
            )
        }
        item { SectionTitle("作者代理工具修改版") }
        items(ProxyCatalog.authorModified, key = { it.id }) { client ->
            ClientCard(
                client = client,
                favorite = state.favoriteClients.contains(client.id),
                onClick = { onOpenClient(client.id) },
                onFavorite = { viewModel.toggleClientFavorite(client.id) },
            )
        }
    }
}

@Composable
private fun AirportScreen(
    viewModel: ProxyStoreViewModel,
    state: StoreUiState,
    onOpenUrl: (String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val airports = viewModel.visibleAirports()
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            DisclaimerBanner()
            SearchField(state.airportQuery, viewModel::setAirportQuery, "搜索机场名称、线路或网址")
            ChipRow(AirportFilter.entries.map { it.label to (state.airportFilter == it) }) { index ->
                viewModel.setAirportFilter(AirportFilter.entries[index])
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(airports, key = { it.id }) { airport ->
                    AirportCard(
                        airport = airport,
                        favorite = state.favoriteAirports.contains(airport.id),
                        onFavorite = { viewModel.toggleAirportFavorite(airport.id) },
                        onCopy = {
                            copyText(context, airport.url)
                            viewModel.showMessage("已复制官网地址")
                        },
                        onOpen = { onOpenUrl(airport.url) },
                        onDelete = if (airport.custom) {
                            { viewModel.deleteCustomAirport(airport.id) }
                        } else null,
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = AmberGlow,
            contentColor = Color(0xFF422006),
        ) {
            Row(Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("添加机场")
            }
        }
    }
    if (showAdd) {
        AddAirportDialog(
            onDismiss = { showAdd = false },
            onConfirm = { name, category, url, note ->
                viewModel.addCustomAirport(name, category, url, note)
                showAdd = false
            },
        )
    }
}

@Composable
private fun DownloadsScreen(
    viewModel: ProxyStoreViewModel,
    state: StoreUiState,
    onOpenUrl: (String) -> Unit,
    onInstallApk: (String) -> Unit,
) {
    val favoriteClients = ProxyCatalog.clients.filter { state.favoriteClients.contains(it.id) }
    val favoriteAirports = viewModel.allAirports().filter { state.favoriteAirports.contains(it.id) }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionTitle("下载任务") }
        if (state.downloads.isEmpty()) {
            item { EmptyHint("还没有下载记录。在客户端详情页可一键下载 APK。") }
        }
        items(state.downloads, key = { it.id }) { task ->
            DownloadCard(
                task = task,
                onCancel = { viewModel.cancelDownload(task.id) },
                onRetry = { viewModel.retryDownload(task) },
                onInstall = { task.filePath?.let(onInstallApk) },
            )
        }
        item { SectionTitle("收藏的代理软件") }
        if (favoriteClients.isEmpty()) item { EmptyHint("尚未收藏客户端") }
        items(favoriteClients, key = { "fav-c-${it.id}" }) { client ->
            ClientCard(
                client = client,
                favorite = true,
                onClick = { viewModel.openClient(client.id) },
                onFavorite = { viewModel.toggleClientFavorite(client.id) },
            )
        }
        item { SectionTitle("收藏的机场") }
        if (favoriteAirports.isEmpty()) item { EmptyHint("尚未收藏机场") }
        items(favoriteAirports, key = { "fav-a-${it.id}" }) { airport ->
            AirportCard(
                airport = airport,
                favorite = true,
                onFavorite = { viewModel.toggleAirportFavorite(airport.id) },
                onCopy = {},
                onOpen = { onOpenUrl(airport.url) },
                onDelete = null,
            )
        }
    }
}

@Composable
private fun ClientDetailScreen(
    client: ProxyClient,
    state: StoreUiState,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDownload: (String) -> Unit,
    onRetryRelease: () -> Unit,
) {
    val favorite = state.favoriteClients.contains(client.id)
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
            }
            Text(client.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
            IconButton(onClick = onFavorite) {
                Icon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "收藏",
                    tint = if (favorite) AmberGlow else Color.White,
                )
            }
        }
        BadgeRow(client)
        Text(client.intro, color = Color(0xFFE2E8F0), lineHeight = 22.sp)
        client.githubSlug?.let { Text("仓库：$it", color = CyanGlow, fontSize = 13.sp) }
        if (client.supportsLiveGithubRelease) {
            Card(colors = CardDefaults.cardColors(containerColor = IndigoCard), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("GitHub 最新版本", fontWeight = FontWeight.SemiBold)
                    when {
                        state.releaseLoading -> Text("正在检测 releases/latest …", color = TextMuted)
                        state.release != null -> {
                            Text("版本 ${state.release.tagName}", color = CyanGlow, fontWeight = FontWeight.Bold)
                            Text("发布日期 ${state.release.publishedAt.ifBlank { "未知" }}", color = TextMuted, fontSize = 13.sp)
                            val apk = state.release.selectedApk
                            if (apk != null) {
                                Text("已匹配安装包：${apk.name}", fontSize = 13.sp)
                                Button(onClick = { onDownload(apk.downloadUrl) }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Filled.Download, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("一键下载 APK")
                                }
                            } else {
                                Text("该版本未提供可用 APK，将打开 Releases 页面。", color = TextMuted, fontSize = 13.sp)
                            }
                        }
                        else -> {
                            Text(state.releaseError ?: "未能获取最新版本，可能是网络或 API 限额。", color = ClosedRose, fontSize = 13.sp)
                            OutlinedButton(onClick = onRetryRelease) { Text("重试检测") }
                        }
                    }
                    client.releasesUrl?.let { url ->
                        TextButton(onClick = { onOpenUrl(url) }) { Text("打开 GitHub Releases") }
                    }
                }
            }
        }
        client.directApkUrl?.let { apk ->
            Button(onClick = { onDownload(apk) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("直链下载 APK")
            }
        }
        OutlinedButton(onClick = { onOpenUrl(client.homepage) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.OpenInBrowser, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("打开官网 / 项目页")
        }
        client.githubUrl?.let { url ->
            if (url != client.homepage) {
                TextButton(onClick = { onOpenUrl(url) }, modifier = Modifier.fillMaxWidth()) {
                    Text("打开 GitHub 仓库")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClientCard(
    client: ProxyClient,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = IndigoCard),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(client.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(client.intro, color = TextMuted, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
                }
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = if (favorite) AmberGlow else TextMuted,
                    )
                }
            }
            BadgeRow(client)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BadgeRow(client: ProxyClient) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Badge(if (client.source == SourceKind.OPEN) "开源" else "闭源", if (client.source == SourceKind.OPEN) OpenGreen else ClosedRose)
        Badge(if (client.popularity == Popularity.MAINSTREAM) "主流" else "冷门", if (client.popularity == Popularity.MAINSTREAM) IndigoAccent else NicheViolet)
        if (client.original) Badge("原创", AmberGlow)
        if (client.authorGroup == AuthorGroup.MODIFIED) Badge("修改版", CyanGlow)
        client.platforms.forEach { Badge(it.label, Color(0xFF64748B)) }
        client.protocols.take(4).forEach { Badge(it, Color(0xFF0EA5E9)) }
    }
}

@Composable
private fun AirportCard(
    airport: Airport,
    favorite: Boolean,
    onFavorite: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    Card(colors = CardDefaults.cardColors(containerColor = IndigoCard), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(airport.name, fontWeight = FontWeight.Bold)
                    Text(airport.lineType, color = CyanGlow, fontSize = 12.sp)
                }
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = if (favorite) AmberGlow else TextMuted,
                    )
                }
            }
            Badge(airport.category.label, AmberGlow)
            Text(airport.intro, color = TextMuted, fontSize = 13.sp)
            Text(airport.formats.joinToString(" / "), color = Color(0xFFCBD5E1), fontSize = 12.sp)
            Text(airport.url, color = CyanGlow, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (airport.subscriptionNote.isNotBlank()) {
                Text("订阅备注：${airport.subscriptionNote}", color = TextMuted, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCopy) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("复制")
                }
                Button(onClick = onOpen) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("打开")
                }
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text("删除", color = ClosedRose) }
                }
            }
        }
    }
}

@Composable
private fun DownloadCard(
    task: DownloadTask,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onInstall: () -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = IndigoCard), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(task.title, fontWeight = FontWeight.SemiBold)
            Text(statusLabel(task), color = TextMuted, fontSize = 12.sp)
            if (task.status == DownloadStatus.RUNNING || task.status == DownloadStatus.QUEUED) {
                LinearProgressIndicator(
                    progress = { task.progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = CyanGlow,
                )
                Text(
                    "${percent(task)}  ·  ${mb(task.downloadedBytes)} / ${if (task.totalBytes > 0) mb(task.totalBytes) else "--"}",
                    fontSize = 12.sp,
                    color = CyanGlow,
                )
                TextButton(onClick = onCancel) { Text("取消") }
            }
            if (task.status == DownloadStatus.SUCCESS) {
                Button(onClick = onInstall, modifier = Modifier.fillMaxWidth()) { Text("安装 APK") }
            }
            if (task.status == DownloadStatus.FAILED || task.status == DownloadStatus.CANCELLED) {
                Text(task.error ?: "", color = ClosedRose, fontSize = 12.sp)
                OutlinedButton(onClick = onRetry) { Text("重试") }
            }
        }
    }
}

@Composable
private fun AuthorHeaderCard(onOpenUrl: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Color(0xFF312E81), Color(0xFF0E7490), Color(0xFF854D0E))),
                RoundedCornerShape(20.dp),
            ),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = AmberGlow)
                Spacer(Modifier.width(8.dp))
                Text("作者专栏", fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
            Text("收录 ${AuthorLinks.HANDLE} 的原创代理 / 网络工具，以及基于主流客户端的修改定制版。", color = Color(0xFFE2E8F0))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onOpenUrl(AuthorLinks.HOMEPAGE) }) { Text("官方主页") }
                OutlinedButton(onClick = { onOpenUrl(AuthorLinks.GITHUB) }) { Text("GitHub") }
            }
        }
    }
}

@Composable
private fun FeaturedAuthorBanner(onOpen: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("作者专栏", color = AmberGlow, fontWeight = FontWeight.Bold)
            Text("查看 NiceVPN、Future、SFA 修改版等 8 款作者作品", color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun DisclaimerBanner() {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF3F2A12)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            "机场域名经常轮换。下列入口仅供备忘，若无法打开请自行核对最新官网，并可通过「添加机场」保存你的最新地址。本目录不构成购买建议。",
            modifier = Modifier.padding(12.dp),
            color = Color(0xFFFDE68A),
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
    )
}

@Composable
private fun ChipRow(items: List<Pair<String, Boolean>>, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.forEachIndexed { index, (label, selected) ->
            FilterChip(
                selected = selected,
                onClick = { onSelect(index) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CyanGlow,
                    selectedLabelColor = Color(0xFF082F49),
                ),
            )
        }
    }
}

@Composable
private fun Badge(text: String, color: Color) {
    Text(
        text = text,
        color = color,
        fontSize = 11.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun EmptyHint(text: String) {
    Text(text, color = TextMuted, fontSize = 13.sp)
}

@Composable
private fun AddAirportDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, AirportCategory, String, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("https://") }
    var note by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AirportCategory.CUSTOM) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加机场") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("名称") }, singleLine = true)
                OutlinedTextField(url, { url = it }, label = { Text("官网 / 订阅入口") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("订阅备注") })
                ChipRow(AirportCategory.entries.map { it.label to (category == it) }) { index ->
                    category = AirportCategory.entries[index]
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(name, category, url, note) }) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("url", text))
}

private fun mb(bytes: Long): String = String.format(Locale.US, "%.2f MB", bytes / 1024.0 / 1024.0)

private fun percent(task: DownloadTask): String {
    val value = (task.progress * 100).toInt()
    return "$value%"
}

private fun statusLabel(task: DownloadTask): String = when (task.status) {
    DownloadStatus.QUEUED -> "排队中"
    DownloadStatus.RUNNING -> "下载中"
    DownloadStatus.SUCCESS -> "已完成"
    DownloadStatus.FAILED -> "失败"
    DownloadStatus.CANCELLED -> "已取消"
}
