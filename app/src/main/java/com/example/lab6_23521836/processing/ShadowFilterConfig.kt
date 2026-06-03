package com.example.lab6_23521836.processing

data class ShadowFilterConfig(
    val dilationKernelSize: Int = 7,
    val medianKernel: Int = 21,
    val normalizeAlpha: Double = 0.0,
    val normalizeBeta: Double = 255.0
)
