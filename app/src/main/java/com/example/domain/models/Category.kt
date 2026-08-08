package com.example.domain.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Category(
    val displayName: String,
    val icon: ImageVector,
    val color: Color
) {
    FOOD_DINING("Food & Dining", Icons.Default.Restaurant, Color(0xFF8B5CF6)),
    TRANSPORTATION("Transportation", Icons.Default.DirectionsCar, Color(0xFF22D3EE)),
    SHOPPING("Shopping", Icons.Default.ShoppingBag, Color(0xFF4F7CFF)),
    BILLS("Bills", Icons.Default.Receipt, Color(0xFFF59E0B)),
    ENTERTAINMENT("Entertainment", Icons.Default.LocalActivity, Color(0xFFEC4899)),
    HEALTHCARE("Healthcare", Icons.Default.MedicalServices, Color(0xFF10B981)),
    EDUCATION("Education", Icons.Default.School, Color(0xFF6366F1)),
    TRAVEL("Travel", Icons.Default.Flight, Color(0xFF06B6D4)),
    OTHER("Other", Icons.Default.MoreHoriz, Color(0xFF94A3B8))
}
