package ru.sotber.onetapsound.domain.usecase

import kotlin.math.roundToInt
import ru.sotber.onetapsound.domain.model.DisplaySettings
import ru.sotber.onetapsound.domain.model.VolumeLevels

object VolumePercentMapper {

    fun percentToStep(percent: Int, minStep: Int, maxStep: Int): Int {
        if (minStep >= maxStep) return minStep
        val safePercent = percent.coerceIn(VolumeLevels.MIN_PERCENT, VolumeLevels.MAX_PERCENT)
        val fraction = safePercent.toDouble() / VolumeLevels.MAX_PERCENT.toDouble()
        return (minStep + (maxStep - minStep) * fraction)
            .roundToInt()
            .coerceIn(minStep, maxStep)
    }

    fun stepToPercent(step: Int, minStep: Int, maxStep: Int): Int {
        if (minStep >= maxStep) return VolumeLevels.MAX_PERCENT
        val safeStep = step.coerceIn(minStep, maxStep)
        val fraction = (safeStep - minStep).toDouble() / (maxStep - minStep).toDouble()
        return (fraction * VolumeLevels.MAX_PERCENT)
            .roundToInt()
            .coerceIn(VolumeLevels.MIN_PERCENT, VolumeLevels.MAX_PERCENT)
    }

    fun brightnessPercentToRaw(percent: Int, minRaw: Int, maxRaw: Int): Int {
        if (minRaw >= maxRaw) return minRaw
        val safePercent = percent.coerceIn(
            DisplaySettings.MIN_SAFE_BRIGHTNESS_PERCENT,
            DisplaySettings.MAX_BRIGHTNESS_PERCENT,
        )
        val fraction = safePercent.toDouble() / DisplaySettings.MAX_BRIGHTNESS_PERCENT.toDouble()
        return (minRaw + (maxRaw - minRaw) * fraction)
            .roundToInt()
            .coerceIn(minRaw, maxRaw)
    }

    fun rawBrightnessToPercent(raw: Int, minRaw: Int, maxRaw: Int): Int {
        if (minRaw >= maxRaw) return DisplaySettings.MAX_BRIGHTNESS_PERCENT
        val safeRaw = raw.coerceIn(minRaw, maxRaw)
        val fraction = (safeRaw - minRaw).toDouble() / (maxRaw - minRaw).toDouble()
        return (fraction * DisplaySettings.MAX_BRIGHTNESS_PERCENT)
            .roundToInt()
            .coerceIn(
                DisplaySettings.MIN_SAFE_BRIGHTNESS_PERCENT,
                DisplaySettings.MAX_BRIGHTNESS_PERCENT,
            )
    }
}
