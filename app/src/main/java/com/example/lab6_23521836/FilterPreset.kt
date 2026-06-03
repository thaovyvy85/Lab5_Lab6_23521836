package com.example.lab6_23521836

import com.example.lab6_23521836.processing.ShadowFilterConfig

enum class FilterPreset(val label: String) {
    G1("g1"),
    G2("g2"),
    G3("g3"),
    G4("g4"),
    G5("g5");

    fun toConfig(): ShadowFilterConfig = when (this) {
        G1 -> ShadowFilterConfig(medianKernel = 15, normalizeAlpha = 10.0, normalizeBeta = 245.0)
        G2 -> ShadowFilterConfig(medianKernel = 17, normalizeAlpha = 0.0, normalizeBeta = 255.0)
        G3 -> ShadowFilterConfig(medianKernel = 19, normalizeAlpha = 0.0, normalizeBeta = 255.0)
        G4 -> ShadowFilterConfig(medianKernel = 21, normalizeAlpha = 0.0, normalizeBeta = 255.0)
        G5 -> ShadowFilterConfig(medianKernel = 21, normalizeAlpha = 0.0, normalizeBeta = 255.0)
    }
}
