
package com.example.copera.ui.screens.setting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.copera.ui.theme.CoperaThemeMode

@Composable
fun SettingsScreen(
    userName: String,
    roleName: String,
    email: String = "",
    themeMode: CoperaThemeMode,
    onThemeModeChange: (CoperaThemeMode) -> Unit,
    onBack: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()

    val isDark = when (themeMode) {
        CoperaThemeMode.SYSTEM -> systemDark
        CoperaThemeMode.LIGHT -> false
        CoperaThemeMode.DARK -> true
    }

    var showLogoutDialog by remember { mutableStateOf(false) }

    val cardBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF493441),
                Color(0xFF3A3047),
                Color(0xFF40312F)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFFFF0F5),
                Color(0xFFF0E5F7),
                Color(0xFFFFEDE3)
            )
        )
    }

    val iconBrush = if (isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF493441),
                Color(0xFF40364F),
                Color(0xFF493A38)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(0xFFF5D9E5),
                Color(0xFFE1D3EF),
                Color(0xFFFFE3D5)
            )
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(43.dp)
                        .background(
                            iconBrush,
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = colors.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .background(
                            iconBrush,
                            RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Pengaturan",
                        tint = colors.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // SCROLLABLE CONTENT
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                // INFORMASI AKUN
                SettingsSectionTitle(
                    title = "Informasi Akun",
                    subtitle = "Informasi pengguna yang sedang masuk"
                )

                Spacer(modifier = Modifier.height(11.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(21.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),
                    border = BorderStroke(1.dp, colors.outline),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(cardBrush)
                            .padding(17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(55.dp)
                                .background(
                                    colors.surface.copy(alpha = 0.8f),
                                    RoundedCornerShape(17.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userName
                                    .trim()
                                    .firstOrNull()
                                    ?.uppercase() ?: "C",
                                color = colors.primary,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(13.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = userName.ifBlank { "Pengguna COPERA" },
                                color = colors.onSurface,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(5.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(14.dp)
                                )

                                Spacer(modifier = Modifier.width(5.dp))

                                Text(
                                    text = roleName.ifBlank { "Pengguna" },
                                    color = colors.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (email.isNotBlank()) {
                                Spacer(modifier = Modifier.height(5.dp))

                                Text(
                                    text = email,
                                    color = colors.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.height(5.dp))

                            Text(
                                text = "Akun sedang aktif",
                                color = colors.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // TAMPILAN APLIKASI
                SettingsSectionTitle(
                    title = "Tampilan Aplikasi",
                    subtitle = "Pilih tema tampilan COPERA"
                )

                Spacer(modifier = Modifier.height(11.dp))

                SettingsThemeCard(
                    icon = Icons.Rounded.LightMode,
                    title = "Light Mode",
                    description = "Tampilan terang Pastel Galaxy",
                    selected = themeMode == CoperaThemeMode.LIGHT,
                    iconColor = colors.primary,
                    backgroundColor = if (
                        themeMode == CoperaThemeMode.LIGHT
                    ) {
                        colors.primary.copy(alpha = 0.16f)
                    } else {
                        colors.surfaceVariant
                    },
                    onClick = {
                        onThemeModeChange(CoperaThemeMode.LIGHT)
                    }
                )

                Spacer(modifier = Modifier.height(9.dp))

                SettingsThemeCard(
                    icon = Icons.Rounded.DarkMode,
                    title = "Dark Mode",
                    description = "Tampilan gelap yang nyaman digunakan",
                    selected = themeMode == CoperaThemeMode.DARK,
                    iconColor = colors.tertiary,
                    backgroundColor = if (
                        themeMode == CoperaThemeMode.DARK
                    ) {
                        colors.tertiary.copy(alpha = 0.18f)
                    } else {
                        colors.surfaceVariant
                    },
                    onClick = {
                        onThemeModeChange(CoperaThemeMode.DARK)
                    }
                )

                Spacer(modifier = Modifier.height(9.dp))

                SettingsThemeCard(
                    icon = Icons.Rounded.Palette,
                    title = "System Default",
                    description = "Mengikuti pengaturan tema perangkat",
                    selected = themeMode == CoperaThemeMode.SYSTEM,
                    iconColor = colors.primary,
                    backgroundColor = if (
                        themeMode == CoperaThemeMode.SYSTEM
                    ) {
                        colors.primary.copy(alpha = 0.16f)
                    } else {
                        colors.surfaceVariant
                    },
                    onClick = {
                        onThemeModeChange(CoperaThemeMode.SYSTEM)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // TENTANG APLIKASI
                SettingsSectionTitle(
                    title = "Tentang Aplikasi",
                    subtitle = "Informasi mengenai COPERA"
                )

                Spacer(modifier = Modifier.height(11.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),
                    border = BorderStroke(1.dp, colors.outline),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    colors.surfaceVariant,
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = colors.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "COPERA",
                                color = colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Inventory Management System",
                                color = colors.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }

                        Text(
                            text = "Versi 1.0",
                            color = colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // LOGOUT
                SettingsSectionTitle(
                    title = "Keluar Akun",
                    subtitle = "Akhiri sesi penggunaan aplikasi COPERA"
                )

                Spacer(modifier = Modifier.height(11.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showLogoutDialog = true
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.45f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    colors.error.copy(alpha = 0.12f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Logout,
                                contentDescription = null,
                                tint = colors.error
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Logout",
                                color = colors.error,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = "Keluar dari akun yang sedang digunakan",
                                color = colors.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                        }

                        Text(
                            text = "Keluar",
                            color = colors.error,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = "COPERA • Inventory Management System",
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // LOGOUT CONFIRMATION DIALOG
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Logout,
                    contentDescription = null,
                    tint = colors.error,
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = "Konfirmasi Logout",
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin keluar dari akun COPERA?",
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Ya, Logout",
                        color = colors.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text(
                        text = "Batal",
                        color = colors.primary
                    )
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(22.dp)
        )
    }
}

@Composable
private fun SettingsSectionTitle(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SettingsThemeCard(
    icon: ImageVector,
    title: String,
    description: String,
    selected: Boolean,
    iconColor: Color,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outline
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(41.dp)
                    .background(
                        backgroundColor,
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = description,
                    color = colors.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }

            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = colors.primary
                )
            )
        }
    }
}
