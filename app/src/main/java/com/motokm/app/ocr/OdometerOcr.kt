package com.motokm.app.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

import kotlin.math.roundToLong

data class OcrMileageResult(
    val rawText: String,
    val mileageKm: Long,
)

object OdometerOcr {

    private val kmRegex = Regex(
        pattern = """(?i)(\d{1,8}(?:\.\d{1,2})?)\s*(?:km|公里)""",
    )

    /**
     * 从图片 OCR 文本中提取“当前里程（累计总里程）”：
     * - 优先选择“数字 + km/公里”的候选
     * - 优先选择位数更长的整数（例如 000662 km 这种里程表）
     * - 避免把行程小计（通常带小数，如 662.1 km）误当累计里程
     * - 最终结果四舍五入为整数
     */
    fun extractMileageKm(text: String): Long? {
        val candidates = kmRegex.findAll(text).mapNotNull { match ->
            val numberText = match.groupValues.getOrNull(1)?.trim().orEmpty()
            val value = numberText.toDoubleOrNull() ?: return@mapNotNull null

            val integerPart = numberText.substringBefore('.')
            val hasDecimal = numberText.contains('.')
            val digitCount = integerPart.count { it.isDigit() }

            Candidate(
                value = value,
                raw = numberText,
                digitCount = digitCount,
                hasDecimal = hasDecimal,
            )
        }.toList()

        if (candidates.isEmpty()) return null

        // 规则：优先更长的整数、其次无小数、最后数值更大
        val best = candidates.maxWith(
            compareBy<Candidate> { it.digitCount }
                .thenBy { it.hasDecimal } // false < true
                .thenBy { it.value },
        )
        return best.value.roundToLong()
    }

    suspend fun recognizeMileageFromImage(
        context: Context,
        uri: Uri,
    ): OcrMileageResult? {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val result = recognizer.process(image).await()
        val rawText = result.text.orEmpty()
        val mileage = extractMileageKm(rawText) ?: return null
        return OcrMileageResult(rawText = rawText, mileageKm = mileage)
    }

    private data class Candidate(
        val value: Double,
        val raw: String,
        val digitCount: Int,
        val hasDecimal: Boolean,
    )
}

