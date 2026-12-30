package com.kokouliss.closetanything.feature.household

import android.content.Context
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

/**
 * Opens the camera on a QR code and hands back its text. The camera screen comes from Google Play
 * services, so the app needs no camera permission. Closing it is a cancel and reports nothing.
 */
internal fun scanQr(context: Context, onFailure: () -> Unit, onText: (String?) -> Unit) {
    val options = GmsBarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
    GmsBarcodeScanning.getClient(context, options).startScan()
        .addOnSuccessListener { onText(it.rawValue) }
        .addOnFailureListener { onFailure() }
}
