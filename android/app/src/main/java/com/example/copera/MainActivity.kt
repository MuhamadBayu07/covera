
package com.example.copera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Warehouse
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.copera.data.model.UserData
import com.example.copera.data.repository.AuthRepository
import com.example.copera.ui.screens.DashboardScreen
import com.example.copera.ui.screens.SplashScreen
import com.example.copera.ui.screens.login.LoginScreen
import com.example.copera.ui.screens.products.ProductsScreen
import com.example.copera.ui.screens.qc.QCInspectionScreen
import com.example.copera.ui.screens.stockins.StockInsScreen
import com.example.copera.ui.screens.stockins.StockInDetailScreen
import com.example.copera.ui.screens.stockouts.StockOutsScreen
import com.example.copera.ui.screens.stockouts.StockOutDetailScreen
import com.example.copera.ui.screens.stockadjustments.StockAdjustmentsScreen
import com.example.copera.ui.screens.stockadjustments.StockAdjustmentDetailScreen
import com.example.copera.ui.screens.warehouses.WarehousesScreen
import com.example.copera.ui.screens.setting.SettingsScreen
import com.example.copera.ui.theme.COPERATheme
import com.example.copera.ui.theme.ThemePreference
import com.example.copera.ui.theme.CoperaThemeMode
import kotlinx.coroutines.delay

// =====================================================
// COPERA - PASTEL GALAXY DESIGN SYSTEM
// =====================================================

private val GalaxyBackgroundBrush = Brush.linearGradient(
    listOf(
        Color(0xFFFFF9F7),
        Color(0xFFF7EFF7),
        Color(0xFFFFF4EF),
        Color(0xFFF3EDF8)
    )
)

private val GalaxyCardBrush = Brush.linearGradient(
    listOf(
        Color(0xFFFFF0F5),
        Color(0xFFF0E5F7),
        Color(0xFFFFEDE3)
    )
)

private val GalaxyIconBrush = Brush.linearGradient(
    listOf(
        Color(0xFFF5D9E5),
        Color(0xFFE1D3EF),
        Color(0xFFFFE3D5)
    )
)

// =====================================================
// MAIN ACTIVITY
// =====================================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val themePreference = ThemePreference(applicationContext)

        setContent {

            var themeMode by remember {
                mutableStateOf(themePreference.getThemeMode())
            }

            val systemDark = isSystemInDarkTheme()

            val darkTheme = when (themeMode) {
                CoperaThemeMode.SYSTEM -> systemDark
                CoperaThemeMode.LIGHT -> false
                CoperaThemeMode.DARK -> true
            }

            COPERATheme(
                darkTheme = darkTheme
            ) {
                COPERAScreen(
                    themeMode = themeMode,
                    isDarkTheme = darkTheme,
                    onThemeModeChange = { newMode ->
                        themeMode = newMode
                        themePreference.saveThemeMode(newMode)
                    }
                )
            }
        }
    }
}

// =====================================================
// APP TAB
// =====================================================

private data class AppTab(
    val title: String,
    val icon: ImageVector
)

// =====================================================
// MAIN APP SCREEN
// =====================================================

@Composable
fun COPERAScreen(
    themeMode: CoperaThemeMode,
    isDarkTheme: Boolean,
    onThemeModeChange: (CoperaThemeMode) -> Unit
) {

    var showSplash by remember { mutableStateOf(true) }
    var loggedInUser by remember { mutableStateOf<UserData?>(null) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedTransactionTab by remember { mutableIntStateOf(0) }

    var showSettings by remember {
        mutableStateOf(false)
    }

    var transactionSearch by remember {
        mutableStateOf("")
    }

    var showTransactionSearch by remember {
        mutableStateOf(true)
    }

    var transactionSearchBounds by remember {
        mutableStateOf<Rect?>(null)
    }

    var transactionRootCoordinates by remember {
        mutableStateOf<LayoutCoordinates?>(null)
    }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val clearTransactionSearchFocus = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    val latestClearFocus by rememberUpdatedState(
        clearTransactionSearchFocus
    )

    var selectedStockInId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedStockOutId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedStockAdjustmentId by remember {
        mutableStateOf<Int?>(null)
    }

    val isTransactionDetailOpen =
        selectedStockInId != null ||
                selectedStockOutId != null ||
                selectedStockAdjustmentId != null

    val colorScheme = MaterialTheme.colorScheme

    val tabs = listOf(
        AppTab("Beranda", Icons.Rounded.Home),
        AppTab("Produk", Icons.Rounded.Inventory2),
        AppTab("Transaksi", Icons.AutoMirrored.Rounded.ReceiptLong),
        AppTab("QC", Icons.AutoMirrored.Rounded.FactCheck),
        AppTab("Gudang", Icons.Rounded.Warehouse)
    )

    BackHandler(
        enabled = showSettings
    ) {
        showSettings = false
    }

    BackHandler(
        enabled = isTransactionDetailOpen && !showSettings
    ) {
        selectedStockInId = null
        selectedStockOutId = null
        selectedStockAdjustmentId = null

        showTransactionSearch = true
        clearTransactionSearchFocus()
    }

    LaunchedEffect(Unit) {
        delay(3000)
        showSplash = false
    }

    when {

        showSplash -> {
            SplashScreen()
        }

        loggedInUser == null -> {
            LoginScreen(
                onLoginSuccess = { user ->
                    loggedInUser = user
                    selectedTab = 0
                    selectedTransactionTab = 0
                    showSettings = false

                    selectedStockInId = null
                    selectedStockOutId = null
                    selectedStockAdjustmentId = null

                    transactionSearch = ""
                    showTransactionSearch = true
                    transactionSearchBounds = null

                    clearTransactionSearchFocus()
                }
            )
        }

        else -> {

            Scaffold(
                containerColor = colorScheme.background,

                bottomBar = {

                    if (!isTransactionDetailOpen && !showSettings) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = if (isDarkTheme) {
                                        Brush.linearGradient(
                                            listOf(
                                                colorScheme.surface,
                                                colorScheme.surface
                                            )
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            listOf(
                                                Color(0xFFFFF9FA),
                                                Color(0xFFF7EFF8),
                                                Color(0xFFFFF5F0)
                                            )
                                        )
                                    }
                                )
                        ) {

                            NavigationBar(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = Color.Transparent,
                                tonalElevation = 0.dp
                            ) {

                                tabs.forEachIndexed { index, tab ->

                                    val isSelected = selectedTab == index

                                    NavigationBarItem(
                                        selected = isSelected,

                                        onClick = {
                                            clearTransactionSearchFocus()
                                            selectedTab = index

                                            if (index == 2) {
                                                showTransactionSearch = true
                                            }
                                        },

                                        icon = {

                                            Box(
                                                modifier = Modifier
                                                    .size(
                                                        width = 48.dp,
                                                        height = 36.dp
                                                    )
                                                    .background(
                                                        brush = if (isSelected) {
                                                            if (isDarkTheme) {
                                                                Brush.linearGradient(
                                                                    listOf(
                                                                        colorScheme.secondaryContainer,
                                                                        colorScheme.surfaceVariant
                                                                    )
                                                                )
                                                            } else {
                                                                GalaxyIconBrush
                                                            }
                                                        } else {
                                                            Brush.linearGradient(
                                                                listOf(
                                                                    Color.Transparent,
                                                                    Color.Transparent
                                                                )
                                                            )
                                                        },
                                                        shape = RoundedCornerShape(14.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {

                                                Icon(
                                                    imageVector = tab.icon,
                                                    contentDescription = tab.title,
                                                    modifier = Modifier.size(24.dp),
                                                    tint = if (isSelected) {
                                                        colorScheme.primary
                                                    } else {
                                                        colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        },

                                        label = {
                                            Text(
                                                text = tab.title,
                                                fontSize = 10.sp,
                                                fontWeight = if (isSelected) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Medium
                                                }
                                            )
                                        },

                                        alwaysShowLabel = true,

                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colorScheme.primary,
                                            selectedTextColor = colorScheme.primary,
                                            indicatorColor = Color.Transparent,
                                            unselectedIconColor = colorScheme.onSurfaceVariant,
                                            unselectedTextColor = colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

            ) { innerPadding ->

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {

                    GalaxyBackground(
                        modifier = Modifier.matchParentSize(),
                        isDarkTheme = isDarkTheme
                    )

                    if (showSettings) {

                        SettingsScreen(
                            userName = loggedInUser!!.name,
                            email = loggedInUser!!.email,
                            roleName = loggedInUser!!.role?.name ?: "Pengguna",
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange,

                            onBack = {
                                showSettings = false
                            },

                            onLogout = {
                                AuthRepository().logout()

                                loggedInUser = null

                                selectedTab = 0
                                selectedTransactionTab = 0
                                showSettings = false

                                selectedStockInId = null
                                selectedStockOutId = null
                                selectedStockAdjustmentId = null

                                transactionSearch = ""
                                showTransactionSearch = true
                                transactionSearchBounds = null

                                clearTransactionSearchFocus()
                            }
                        )

                    } else {

                        when (selectedTab) {

                            0 -> DashboardScreen(
                                user = loggedInUser!!,

                                onProductClick = {
                                    clearTransactionSearchFocus()
                                    selectedTab = 1
                                },

                                onWarehouseClick = {
                                    clearTransactionSearchFocus()
                                    selectedTab = 4
                                },

                                onStockInClick = {
                                    clearTransactionSearchFocus()

                                    selectedStockInId = null
                                    selectedStockOutId = null
                                    selectedStockAdjustmentId = null

                                    selectedTransactionTab = 0
                                    showTransactionSearch = true
                                    selectedTab = 2
                                },

                                onStockOutClick = {
                                    clearTransactionSearchFocus()

                                    selectedStockInId = null
                                    selectedStockOutId = null
                                    selectedStockAdjustmentId = null

                                    selectedTransactionTab = 1
                                    showTransactionSearch = true
                                    selectedTab = 2
                                },

                                onSettingsClick = {
                                    clearTransactionSearchFocus()
                                    showSettings = true
                                }
                            )

                            1 -> ProductsScreen()

                            2 -> {

                                when {

                                    selectedStockInId != null -> {

                                        StockInDetailScreen(
                                            transactionId = selectedStockInId!!,
                                            onBack = {
                                                selectedStockInId = null
                                                showTransactionSearch = true
                                            }
                                        )
                                    }

                                    selectedStockOutId != null -> {

                                        StockOutDetailScreen(
                                            transactionId = selectedStockOutId!!,
                                            onBack = {
                                                selectedStockOutId = null
                                                showTransactionSearch = true
                                            }
                                        )
                                    }

                                    selectedStockAdjustmentId != null -> {

                                        StockAdjustmentDetailScreen(
                                            transactionId = selectedStockAdjustmentId!!,
                                            onBack = {
                                                selectedStockAdjustmentId = null
                                                showTransactionSearch = true
                                            }
                                        )
                                    }

                                    else -> {

                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .onGloballyPositioned {
                                                    transactionRootCoordinates = it
                                                }
                                                .pointerInput(
                                                    transactionSearchBounds,
                                                    transactionRootCoordinates,
                                                    showTransactionSearch
                                                ) {

                                                    awaitEachGesture {

                                                        val down = awaitFirstDown(
                                                            requireUnconsumed = false,
                                                            pass = PointerEventPass.Initial
                                                        )

                                                        var upPosition = down.position
                                                        var finished = false

                                                        while (!finished) {

                                                            val event = awaitPointerEvent(
                                                                PointerEventPass.Initial
                                                            )

                                                            val change = event.changes
                                                                .firstOrNull {
                                                                    it.id == down.id
                                                                }

                                                            if (change == null) {
                                                                finished = true
                                                            } else {

                                                                upPosition = change.position

                                                                if (!change.pressed) {
                                                                    finished = true
                                                                }
                                                            }
                                                        }

                                                        val positionInRoot =
                                                            transactionRootCoordinates
                                                                ?.localToRoot(upPosition)

                                                        val tappedInsideSearch =
                                                            showTransactionSearch &&
                                                                    positionInRoot != null &&
                                                                    transactionSearchBounds
                                                                        ?.contains(positionInRoot) == true

                                                        if (!tappedInsideSearch) {
                                                            latestClearFocus()
                                                        }
                                                    }
                                                }
                                        ) {

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Transparent)
                                            ) {

                                                if (showTransactionSearch) {

                                                    TransactionSearchBar(
                                                        query = transactionSearch,
                                                        isDarkTheme = isDarkTheme,

                                                        onQueryChange = {
                                                            transactionSearch = it
                                                        },

                                                        onClearSearch = {
                                                            transactionSearch = ""
                                                            clearTransactionSearchFocus()
                                                        },

                                                        onSearchBoundsChanged = {
                                                            transactionSearchBounds = it
                                                        }
                                                    )
                                                }

                                                when (selectedTransactionTab) {

                                                    0 -> StockInsScreen(
                                                        searchQuery = transactionSearch,
                                                        selectedCategory = selectedTransactionTab,

                                                        onCategorySelected = {
                                                            clearTransactionSearchFocus()
                                                            selectedTransactionTab = it
                                                            showTransactionSearch = true
                                                        },

                                                        onTransactionClick = { id ->
                                                            clearTransactionSearchFocus()
                                                            selectedStockInId = id
                                                        },

                                                        onCreateFormVisibilityChanged = { isVisible ->
                                                            showTransactionSearch = !isVisible

                                                            if (isVisible) {
                                                                clearTransactionSearchFocus()
                                                            }
                                                        }
                                                    )

                                                    1 -> StockOutsScreen(
                                                        searchQuery = transactionSearch,
                                                        selectedCategory = selectedTransactionTab,

                                                        onCategorySelected = {
                                                            clearTransactionSearchFocus()
                                                            selectedTransactionTab = it
                                                            showTransactionSearch = true
                                                        },

                                                        onTransactionClick = { id ->
                                                            clearTransactionSearchFocus()
                                                            selectedStockOutId = id
                                                        },

                                                        onCreateFormVisibilityChanged = { isVisible ->
                                                            showTransactionSearch = !isVisible

                                                            if (isVisible) {
                                                                clearTransactionSearchFocus()
                                                            }
                                                        }
                                                    )

                                                    2 -> StockAdjustmentsScreen(
                                                        searchQuery = transactionSearch,
                                                        selectedCategory = selectedTransactionTab,

                                                        onCategorySelected = {
                                                            clearTransactionSearchFocus()
                                                            selectedTransactionTab = it
                                                            showTransactionSearch = true
                                                        },

                                                        onTransactionClick = { id ->
                                                            clearTransactionSearchFocus()
                                                            selectedStockAdjustmentId = id
                                                        },

                                                        onFormVisibilityChanged = { isVisible ->
                                                            showTransactionSearch = !isVisible

                                                            if (isVisible) {
                                                                clearTransactionSearchFocus()
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            3 -> QCInspectionScreen()

                            4 -> WarehousesScreen()
                        }
                    }
                }
            }
        }
    }
}

// =====================================================
// PASTEL GALAXY BACKGROUND
// =====================================================

@Composable
private fun GalaxyBackground(
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean
) {

    Canvas(modifier) {

        if (isDarkTheme) {

            drawRect(
                color = Color(0xFF17131C)
            )

            val darkGlows = listOf(
                Triple(
                    Offset(size.width * 0.08f, size.height * 0.16f),
                    size.width * 0.72f,
                    Color(0xFF49334D)
                ),
                Triple(
                    Offset(size.width * 0.95f, size.height * 0.52f),
                    size.width * 0.68f,
                    Color(0xFF49313D)
                ),
                Triple(
                    Offset(size.width * 0.3f, size.height * 0.95f),
                    size.width * 0.65f,
                    Color(0xFF34304F)
                )
            )

            darkGlows.forEach { (center, radius, color) ->

                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            color.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }

        } else {

            drawRect(
                brush = GalaxyBackgroundBrush
            )

            val glows = listOf(
                Triple(
                    Offset(size.width * 0.08f, size.height * 0.16f),
                    size.width * 0.72f,
                    Color(0xFFE9D4EA)
                ),
                Triple(
                    Offset(size.width * 0.95f, size.height * 0.52f),
                    size.width * 0.68f,
                    Color(0xFFF2D5D9)
                ),
                Triple(
                    Offset(size.width * 0.3f, size.height * 0.95f),
                    size.width * 0.65f,
                    Color(0xFFE4D9F0)
                )
            )

            glows.forEach { (center, radius, color) ->

                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            color.copy(alpha = 0.38f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }
        }
    }
}

// =====================================================
// TRANSACTION SEARCH BAR
// =====================================================

@Composable
private fun TransactionSearchBar(
    query: String,
    isDarkTheme: Boolean,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSearchBoundsChanged: (Rect) -> Unit
) {

    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colorScheme.surface,
        shadowElevation = 1.dp
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = if (isDarkTheme) {
                        Brush.linearGradient(
                            listOf(
                                colorScheme.surface,
                                colorScheme.surface
                            )
                        )
                    } else {
                        GalaxyCardBrush
                    }
                )
                .padding(
                    horizontal = 18.dp,
                    vertical = 13.dp
                )
        ) {

            Text(
                text = "Transaksi",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(11.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .onGloballyPositioned {
                        onSearchBoundsChanged(it.boundsInRoot())
                    },

                placeholder = {
                    Text(
                        text = "Cari nama barang, nomor, atau tanggal...",
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                },

                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Cari transaksi",
                        tint = colorScheme.primary
                    )
                },

                trailingIcon = {
                    if (query.isNotEmpty()) {

                        IconButton(
                            onClick = onClearSearch
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Hapus pencarian",
                                tint = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },

                singleLine = true,
                shape = RoundedCornerShape(15.dp),

                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.outline,
                    focusedContainerColor = colorScheme.surface,
                    unfocusedContainerColor = colorScheme.surface,
                    focusedTextColor = colorScheme.onSurface,
                    unfocusedTextColor = colorScheme.onSurface,
                    cursorColor = colorScheme.primary
                )
            )
        }
    }
}

// =====================================================
// TRANSACTION CATEGORY SELECTOR
// =====================================================

@Composable
fun TransactionCategorySelector(
    selectedCategory: Int,
    onCategorySelected: (Int) -> Unit,
    isDarkTheme: Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),

        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        TransactionCategoryCard(
            modifier = Modifier.weight(1f),
            title = "Barang Masuk",
            subtitle = "Penerimaan stok",
            icon = Icons.Rounded.Inventory2,
            selected = selectedCategory == 0,
            isDarkTheme = isDarkTheme,
            onClick = { onCategorySelected(0) }
        )

        TransactionCategoryCard(
            modifier = Modifier.weight(1f),
            title = "Barang Keluar",
            subtitle = "Pengeluaran stok",
            icon = Icons.Outlined.ArrowUpward,
            selected = selectedCategory == 1,
            isDarkTheme = isDarkTheme,
            onClick = { onCategorySelected(1) }
        )

        TransactionCategoryCard(
            modifier = Modifier.weight(1f),
            title = "Penyesuaian",
            subtitle = "Stock Adjustment",
            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
            selected = selectedCategory == 2,
            isDarkTheme = isDarkTheme,
            onClick = { onCategorySelected(2) }
        )
    }
}

// =====================================================
// TRANSACTION CATEGORY CARD
// =====================================================

@Composable
private fun TransactionCategoryCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit
) {

    val cardColor = when {
        isDarkTheme && selected -> Color(0xFF49364F)
        isDarkTheme -> Color(0xFF29232F)
        selected -> Color(0xFFFFEAF2)
        else -> Color(0xFFFFFAFC)
    }

    val borderColor = when {
        isDarkTheme && selected -> Color(0xFFC99AD9)
        isDarkTheme -> Color(0xFF51465A)
        selected -> Color(0xFFD99AB8)
        else -> Color(0xFFE9DCE8)
    }

    val iconBackground = when {
        isDarkTheme && selected -> Color(0xFF60466B)
        isDarkTheme -> Color(0xFF393044)
        selected -> Color(0xFFF5D9E8)
        else -> Color(0xFFF0E8F3)
    }

    val iconTint = when {
        isDarkTheme && selected -> Color(0xFFE8C4F5)
        isDarkTheme -> Color(0xFFD0BBD9)
        selected -> Color(0xFFAD648B)
        else -> Color(0xFF806B91)
    }

    val titleColor = if (isDarkTheme) {
        Color(0xFFF5EAF8)
    } else {
        Color(0xFF493B50)
    }

    val subtitleColor = if (isDarkTheme) {
        Color(0xFFBDAFC5)
    } else {
        Color(0xFF8B7B91)
    }

    Card(
        modifier = modifier
            .height(112.dp)
            .clickable(onClick = onClick),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),

        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = borderColor
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = if (selected) 2.dp else 0.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(cardColor)
                .padding(
                    horizontal = 9.dp,
                    vertical = 12.dp
                ),

            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = iconBackground,
                        shape = RoundedCornerShape(11.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column {

                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    fontSize = 9.sp,
                    color = subtitleColor,
                    maxLines = 2
                )
            }
        }
    }
}
