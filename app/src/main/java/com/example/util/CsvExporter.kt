package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.model.FarmerRegistration
import com.example.data.model.formatPhoneDisplay
import java.io.File
import java.io.FileOutputStream

object CsvExporter {

    private fun escapeCsv(value: String): String {
        val sanitized = value.replace("\"", "\"\"")
        return "\"$sanitized\""
    }

    /**
     * Generates an Excel-friendly CSV string with UTF-8 BOM (`\uFEFF`) so Indonesian
     * characters and `m²` render accurately when opened in Microsoft Excel / Google Sheets.
     */
    fun buildCsvContent(farmers: List<FarmerRegistration>): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.append(
            listOf(
                "No",
                "Tanggal & Jam Daftar",
                "Nama Lengkap",
                "Nomor WhatsApp",
                "Desa/Kelurahan",
                "Kecamatan",
                "Kabupaten/Kota",
                "Provinsi",
                "Komoditas",
                "Komoditas Lainnya",
                "Luas Lahan",
                "Satuan Lahan",
                "Persetujuan Data",
            ).joinToString(",") { escapeCsv(it) }
        )
        sb.append("\r\n")

        farmers.forEachIndexed { index, farmer ->
            val phoneFormatted = formatPhoneDisplay(farmer.whatsapp)
            val row = listOf(
                (index + 1).toString(),
                farmer.formattedDateTime(),
                farmer.fullName,
                "'$phoneFormatted", // Leading apostrophe keeps leading zero in Excel
                farmer.village,
                farmer.district,
                farmer.regency,
                farmer.province,
                farmer.commodities.joinToString("; "),
                farmer.otherCommodity,
                farmer.landArea.toString(),
                farmer.landUnit,
                if (farmer.consentAccepted) "Ya" else "Tidak",
            )
            sb.append(row.joinToString(",") { escapeCsv(it) })
            sb.append("\r\n")
        }
        return sb.toString()
    }

    fun shareCsv(context: Context, farmers: List<FarmerRegistration>): Result<Unit> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "Data_Petani_HD_TANI.csv")
            val csvText = buildCsvContent(farmers)
            FileOutputStream(file).use { stream ->
                stream.write(csvText.toByteArray(Charsets.UTF_8))
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Data Pendaftaran Petani HD TANI")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Ekspor CSV / Excel HD TANI"))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
