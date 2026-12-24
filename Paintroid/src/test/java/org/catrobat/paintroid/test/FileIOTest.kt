/*
 * Paintroid: An image manipulation application for Android.
 * Copyright (C) 2010-2026 The Catrobat Team
 * (<http://developer.catrobat.org/credits>)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.catrobat.paintroid.test

import android.graphics.Bitmap
import android.graphics.Bitmap.CompressFormat
import org.catrobat.paintroid.FileIO
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.Mockito

private const val OPAQUE_WHITE = 0xFFFFFFFF.toInt()
private const val TRANSPARENT_COLOR = 0x00000000
private const val SEMI_TRANSPARENT_BLACK = 0x80000000.toInt()

class FileIOTest {

    @Before
    fun setUp() {
        FileIO.catroidFlag = false
        FileIO.compressFormat = CompressFormat.PNG
        FileIO.fileType = FileIO.FileType.PNG
    }

    @After
    fun tearDown() {
        FileIO.catroidFlag = false
        FileIO.compressFormat = CompressFormat.PNG
        FileIO.fileType = FileIO.FileType.PNG
    }

    @Test
    fun testHasTransparencyWhenBitmapIsNullReturnsFalse() {
        assertFalse(FileIO.hasTransparency(null))
    }

    @Test
    fun testHasTransparencyWhenBitmapIsRecycledReturnsFalse() {
        val bitmap = Mockito.mock(Bitmap::class.java)
        Mockito.`when`(bitmap.isRecycled).thenReturn(true)

        assertFalse(FileIO.hasTransparency(bitmap))
    }

    @Test
    fun testHasTransparencyWhenBitmapHasNoAlphaReturnsFalse() {
        val bitmap = Mockito.mock(Bitmap::class.java)
        Mockito.`when`(bitmap.isRecycled).thenReturn(false)
        Mockito.`when`(bitmap.hasAlpha()).thenReturn(false)

        assertFalse(FileIO.hasTransparency(bitmap))
    }

    @Test
    fun testHasTransparencyWhenAllPixelsAreOpaqueReturnsFalse() {
        val bitmap = createMockBitmap(
            width = 2,
            height = 2,
            rows = arrayOf(
                intArrayOf(OPAQUE_WHITE, OPAQUE_WHITE),
                intArrayOf(OPAQUE_WHITE, OPAQUE_WHITE)
            )
        )

        assertFalse(FileIO.hasTransparency(bitmap))
    }

    @Test
    fun testHasTransparencyWhenPixelIsFullyTransparentReturnsTrue() {
        val bitmap = createMockBitmap(
            width = 2,
            height = 2,
            rows = arrayOf(
                intArrayOf(OPAQUE_WHITE, OPAQUE_WHITE),
                intArrayOf(OPAQUE_WHITE, TRANSPARENT_COLOR)
            )
        )

        assertTrue(FileIO.hasTransparency(bitmap))
    }

    @Test
    fun testHasTransparencyWhenPixelIsSemiTransparentReturnsTrue() {
        val bitmap = createMockBitmap(
            width = 2,
            height = 1,
            rows = arrayOf(intArrayOf(OPAQUE_WHITE, SEMI_TRANSPARENT_BLACK))
        )

        assertTrue(FileIO.hasTransparency(bitmap))
    }

    @Test
    fun testSelectFormatForCatroidWhenFlagFalseReturnsFallbackWithoutMutatingGlobals() {
        val bitmap = createMockBitmap(
            width = 1,
            height = 1,
            rows = arrayOf(intArrayOf(OPAQUE_WHITE))
        )
        FileIO.catroidFlag = false
        FileIO.compressFormat = CompressFormat.PNG
        FileIO.fileType = FileIO.FileType.PNG

        val (selectedFormat, selectedType) = FileIO.selectFormatForCatroid(bitmap)

        assertEquals(CompressFormat.PNG, selectedFormat)
        assertEquals(FileIO.FileType.PNG, selectedType)
        assertEquals(CompressFormat.PNG, FileIO.compressFormat)
        assertEquals(FileIO.FileType.PNG, FileIO.fileType)
    }

    @Test
    fun testSelectFormatForCatroidWhenOpaqueReturnsJpegWithoutMutatingGlobals() {
        val bitmap = createMockBitmap(
            width = 2,
            height = 2,
            rows = arrayOf(
                intArrayOf(OPAQUE_WHITE, OPAQUE_WHITE),
                intArrayOf(OPAQUE_WHITE, OPAQUE_WHITE)
            )
        )
        FileIO.catroidFlag = true
        FileIO.compressFormat = CompressFormat.PNG
        FileIO.fileType = FileIO.FileType.PNG

        val (selectedFormat, selectedType) = FileIO.selectFormatForCatroid(bitmap)

        assertEquals(CompressFormat.JPEG, selectedFormat)
        assertEquals(FileIO.FileType.JPG, selectedType)
        assertEquals(CompressFormat.PNG, FileIO.compressFormat)
        assertEquals(FileIO.FileType.PNG, FileIO.fileType)
    }

    @Test
    fun testSelectFormatForCatroidWhenTransparentReturnsPngWithoutMutatingGlobals() {
        val bitmap = createMockBitmap(
            width = 2,
            height = 2,
            rows = arrayOf(
                intArrayOf(OPAQUE_WHITE, TRANSPARENT_COLOR),
                intArrayOf(OPAQUE_WHITE, OPAQUE_WHITE)
            )
        )
        FileIO.catroidFlag = true
        FileIO.compressFormat = CompressFormat.JPEG
        FileIO.fileType = FileIO.FileType.JPG

        val (selectedFormat, selectedType) = FileIO.selectFormatForCatroid(bitmap)

        assertEquals(CompressFormat.PNG, selectedFormat)
        assertEquals(FileIO.FileType.PNG, selectedType)
        assertEquals(CompressFormat.JPEG, FileIO.compressFormat)
        assertEquals(FileIO.FileType.JPG, FileIO.fileType)
    }

    @Test
    fun testSelectFormatForCatroidSwitchesBackFromJpgToPngOnPartialTransparency() {
        FileIO.catroidFlag = true
        FileIO.compressFormat = CompressFormat.JPEG
        FileIO.fileType = FileIO.FileType.JPG

        val partiallyTransparentBitmap = createMockBitmap(
            2,
            1,
            arrayOf(intArrayOf(0xFFFFFFFF.toInt(), 0xFEFFFFFF.toInt()))
        )

        val (selectedFormat, selectedType) = FileIO.selectFormatForCatroid(partiallyTransparentBitmap)

        assertEquals(CompressFormat.PNG, selectedFormat)
        assertEquals(FileIO.FileType.PNG, selectedType)
    }

    private fun createMockBitmap(width: Int, height: Int, rows: Array<IntArray>): Bitmap {
        val bitmap = Mockito.mock(Bitmap::class.java)
        Mockito.`when`(bitmap.isRecycled).thenReturn(false)
        Mockito.`when`(bitmap.hasAlpha()).thenReturn(true)
        Mockito.`when`(bitmap.width).thenReturn(width)
        Mockito.`when`(bitmap.height).thenReturn(height)
        Mockito.doAnswer { invocation ->
            val target = invocation.getArgument<IntArray>(0)
            val y = invocation.getArgument<Int>(4)
            rows[y].copyInto(target)
            null
        }.`when`(bitmap).getPixels(
            any(IntArray::class.java),
            anyInt(),
            anyInt(),
            anyInt(),
            anyInt(),
            anyInt(),
            anyInt()
        )
        return bitmap
    }
}
