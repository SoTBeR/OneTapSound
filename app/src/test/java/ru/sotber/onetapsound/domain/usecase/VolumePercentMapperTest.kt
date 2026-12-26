package ru.sotber.onetapsound.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

class VolumePercentMapperTest {

    @Test
    fun `maps volume percent to step for zero based stream`() {
        assertEquals(0, VolumePercentMapper.percentToStep(0, minStep = 0, maxStep = 15))
        assertEquals(8, VolumePercentMapper.percentToStep(50, minStep = 0, maxStep = 15))
        assertEquals(15, VolumePercentMapper.percentToStep(100, minStep = 0, maxStep = 15))
    }

    @Test
    fun `maps volume percent to step for non zero min stream`() {
        assertEquals(1, VolumePercentMapper.percentToStep(0, minStep = 1, maxStep = 7))
        assertEquals(4, VolumePercentMapper.percentToStep(50, minStep = 1, maxStep = 7))
        assertEquals(7, VolumePercentMapper.percentToStep(100, minStep = 1, maxStep = 7))
    }

    @Test
    fun `clamps out of bounds percent and guards inverted range`() {
        assertEquals(0, VolumePercentMapper.percentToStep(-25, minStep = 0, maxStep = 15))
        assertEquals(15, VolumePercentMapper.percentToStep(140, minStep = 0, maxStep = 15))
        assertEquals(5, VolumePercentMapper.percentToStep(50, minStep = 5, maxStep = 5))
        assertEquals(100, VolumePercentMapper.stepToPercent(5, minStep = 5, maxStep = 5))
    }

    @Test
    fun `maps step back to percent accurately`() {
        assertEquals(0, VolumePercentMapper.stepToPercent(0, minStep = 0, maxStep = 15))
        assertEquals(53, VolumePercentMapper.stepToPercent(8, minStep = 0, maxStep = 15))
        assertEquals(100, VolumePercentMapper.stepToPercent(15, minStep = 0, maxStep = 15))
        assertEquals(0, VolumePercentMapper.stepToPercent(1, minStep = 1, maxStep = 7))
    }

    @Test
    fun `maps brightness percent for standard 255 and ColorOS 4095 ranges`() {
        assertEquals(13, VolumePercentMapper.brightnessPercentToRaw(0, minRaw = 0, maxRaw = 255))
        assertEquals(255, VolumePercentMapper.brightnessPercentToRaw(100, minRaw = 0, maxRaw = 255))
        assertEquals(2048, VolumePercentMapper.brightnessPercentToRaw(50, minRaw = 0, maxRaw = 4095))
        assertEquals(4095, VolumePercentMapper.brightnessPercentToRaw(100, minRaw = 0, maxRaw = 4095))
        assertEquals(5, VolumePercentMapper.rawBrightnessToPercent(0, minRaw = 0, maxRaw = 4095))
        assertEquals(50, VolumePercentMapper.rawBrightnessToPercent(2048, minRaw = 0, maxRaw = 4095))
    }
}
