package com.kyant.backdrop.catalog

import androidx.compose.runtime.Composable

@Composable
expect fun PredictiveBack(enabled: Boolean, onProgress: (Float) -> Unit, onBack: () -> Unit)
