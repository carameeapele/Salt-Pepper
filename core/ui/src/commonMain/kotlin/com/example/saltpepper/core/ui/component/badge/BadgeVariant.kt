package com.example.saltpepper.core.ui.component.badge

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BadgeVariant(
    val textSize: TextUnit,
    val iconSize: Dp,
    val cornerRadius: Dp,
    val verticalPadding: Dp,
    val horizontalPadding: Dp
) {
    LARGE(
        textSize = 18.sp,
        iconSize = 20.dp,
        cornerRadius = 12.dp,
        verticalPadding = 8.dp,
        horizontalPadding = 16.dp

    ),
    MEDIUM(
        textSize = 16.sp,
        iconSize = 18.dp,
        cornerRadius = 10.dp,
        verticalPadding = 6.dp,
        horizontalPadding = 12.dp
    ),
    SMALL(
        textSize = 14.sp,
        iconSize = 16.dp,
        cornerRadius = 8.dp,
        verticalPadding = 4.dp,
        horizontalPadding = 8.dp
    ),
    TINY(
        textSize = 12.sp,
        iconSize = 14.dp,
        cornerRadius = 6.dp,
        verticalPadding = 2.dp,
        horizontalPadding = 4.dp
    )
}