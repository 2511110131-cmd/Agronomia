package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AgroGreenContainer
import com.example.ui.theme.AgroGreenDark
import com.example.ui.theme.AgroGreenPrimary
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.TextSecondary

enum class AgroTab(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val tag: String
) {
    HOME("home", "Inicio", Icons.Default.Home, "tab_home"),
    MARKETPLACE("marketplace", "Mercado", Icons.Default.Storefront, "tab_marketplace"),
    TRANSPORT("transport", "Transporte", Icons.Default.LocalShipping, "tab_transport"),
    AI_ASSISTANT("ai_assistant", "Asistente IA", Icons.Default.Psychology, "tab_ai"),
    PROFILE("profile", "Perfil", Icons.Default.Person, "tab_profile")
}

@Composable
fun AgroBottomBar(
    currentTab: AgroTab,
    onTabSelected: (AgroTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        tonalElevation = 6.dp,
        shadowElevation = 8.dp,
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder)
    ) {
        NavigationBar(
            modifier = modifier,
            containerColor = Color.White,
            contentColor = AgroGreenPrimary,
            tonalElevation = 0.dp
        ) {
            AgroTab.entries.forEach { tab ->
                val isSelected = currentTab == tab
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title
                        )
                    },
                    label = {
                        Text(
                            text = tab.title,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AgroGreenDark,
                        selectedTextColor = AgroGreenDark,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = AgroGreenContainer
                    ),
                    modifier = Modifier.testTag(tab.tag)
                )
            }
        }
    }
}

