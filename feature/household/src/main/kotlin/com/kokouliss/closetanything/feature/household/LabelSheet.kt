package com.kokouliss.closetanything.feature.household

import android.content.Context
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.kokouliss.closetanything.core.data.log.AppLog
import com.kokouliss.closetanything.core.ui.component.AppButton
import com.kokouliss.closetanything.core.ui.component.AppIcon
import com.kokouliss.closetanything.core.ui.component.AppIcons
import com.kokouliss.closetanything.core.ui.component.shareFile
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The label of a space or a box: its code on the screen, and the same on paper to print or send. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LabelSheet(name: String, path: List<String>, link: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val scope = rememberCoroutineScope()
    val footer = stringResource(R.string.feature_household_label_footer)
    val title = stringResource(R.string.feature_household_label)
    // Written off the main thread, then handed to the printer or to another app.
    val withPdf = { use: (File) -> Unit ->
        scope.launch {
            val file = withContext(Dispatchers.IO) { labelPdf(context, name, path.asPath(), footer, link) }
            if (file != null) use(file)
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceBright,
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle(name)
            if (path.isNotEmpty()) Hint(path.asPath(), maxLines = 2)
            QrCode(link, stringResource(R.string.feature_household_label_description, name), Modifier.size(200.dp))
            Text(
                stringResource(R.string.feature_household_label_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { withPdf { shareFile(context, it, "application/pdf", title) } }) {
                    AppIcon(AppIcons.Share, null, Modifier.padding(end = 8.dp))
                    Text(stringResource(R.string.feature_household_share))
                }
                // Printing needs the screen it was asked from, not just any context.
                if (activity != null) {
                    AppButton(
                        onClick = {
                            withPdf { file ->
                                activity.getSystemService(PrintManager::class.java)?.print(name, PdfFileAdapter(file, name), null)
                            }
                        },
                    ) {
                        AppIcon(AppIcons.Print, null, Modifier.padding(end = 8.dp))
                        Text(stringResource(R.string.feature_household_print))
                    }
                }
            }
        }
    }
}

// A4 in points (1/72 inch), and a label of 90 by 50 mm at its top left, with a cutting line around it.
private const val PAGE_WIDTH = 595
private const val PAGE_HEIGHT = 842
private const val LABEL_LEFT = 36f
private const val LABEL_TOP = 36f
private const val LABEL_WIDTH = 255f
private const val LABEL_HEIGHT = 142f
private const val CODE_SIZE = 118f
private const val GAP = 12f

/** One page with the label on it, in the app's own cache. Null when the page could not be written. */
private fun labelPdf(context: Context, name: String, path: String, footer: String, link: String): File? {
    val document = PdfDocument()
    val page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
    val canvas = page.canvas
    // Paper is black on white, whatever the theme.
    val black = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK }
    canvas.drawRect(
        LABEL_LEFT, LABEL_TOP, LABEL_LEFT + LABEL_WIDTH, LABEL_TOP + LABEL_HEIGHT,
        Paint(black).apply { style = Paint.Style.STROKE; strokeWidth = 0.5f },
    )
    // The code as one path: drawn square by square it gets hairline seams that scanners cannot read.
    val matrix = QRCodeWriter().encode(link, BarcodeFormat.QR_CODE, 0, 0)
    val cell = CODE_SIZE / matrix.width
    val code = Path()
    for (x in 0 until matrix.width) {
        for (y in 0 until matrix.height) {
            if (matrix[x, y]) code.addRect(x * cell, y * cell, (x + 1) * cell, (y + 1) * cell, Path.Direction.CW)
        }
    }
    code.offset(LABEL_LEFT + GAP, LABEL_TOP + GAP)
    canvas.drawPath(code, black)

    val textLeft = LABEL_LEFT + GAP + CODE_SIZE + GAP
    val textWidth = (LABEL_WIDTH - CODE_SIZE - 3 * GAP).toInt()
    var top = LABEL_TOP + GAP
    listOf(Triple(name, 15f, true), Triple(path, 9f, false), Triple(footer, 7f, false)).forEach { (text, size, bold) ->
        if (text.isEmpty()) return@forEach
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = size
            isFakeBoldText = bold
        }
        val lines = StaticLayout.Builder.obtain(text, 0, text.length, paint, textWidth)
            .setMaxLines(3).setEllipsize(TextUtils.TruncateAt.END).build()
        canvas.save()
        canvas.translate(textLeft, top)
        lines.draw(canvas)
        canvas.restore()
        top += lines.height + GAP / 2
    }
    document.finishPage(page)
    return try {
        File(context.cacheDir, "shared/closet-anything-label.pdf").apply {
            parentFile?.mkdirs()
            outputStream().use(document::writeTo)
        }
    } catch (e: IOException) {
        AppLog.w("Label", "Could not write the label page", e)
        null
    } finally {
        document.close()
    }
}

/** Hands a finished one-page PDF to the phone's print screen. */
private class PdfFileAdapter(private val file: File, private val name: String) : PrintDocumentAdapter() {
    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?,
    ) {
        if (cancellationSignal?.isCanceled == true) return callback.onLayoutCancelled()
        val info = PrintDocumentInfo.Builder(name).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build()
        callback.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback,
    ) {
        try {
            file.inputStream().use { input -> FileOutputStream(destination.fileDescriptor).use { input.copyTo(it) } }
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: IOException) {
            callback.onWriteFailed(e.message)
        }
    }
}
