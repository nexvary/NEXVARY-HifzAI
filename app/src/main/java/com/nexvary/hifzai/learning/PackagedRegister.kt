package com.nexvary.hifzai.learning

import java.time.LocalDate
import org.json.JSONObject

/** Only the APK's build-checked register can define identity. Picked files never supply metadata. */
internal object PackagedRegister {
    fun read(text: String, corpus: QuranCorpus): RecitationCatalog {
        val root = JSONObject(text)
        require(root.getInt("schema") == 1)
        val rows = root.getJSONArray("recordings")
        require(rows.length() <= 10000)
        val records = List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            fun digest(key: String) = row.getString(key).also {
                require(it.matches(Regex("[0-9a-f]{64}")) && it.toSet().size > 1)
            }
            val reviewer = row.getString("rightsReviewer")
            val reference = row.getString("referenceReviewer")
            require(reviewer.isNotBlank() && reference.isNotBlank() && !reviewer.equals(reference, true))
            require(digest("rightsApproval") != digest("referenceApproval"))
            if (row.getBoolean("bundled")) digest("distributionDigest")
            val rights = RecitationRights(row.getString("id"), row.getString("reader"),
                row.getString("source"), digest("sha256"), digest("licenseDigest"),
                digest("rightsApproval"), row.getString("riwayah"), row.getBoolean("playback"),
                row.getBoolean("offline"), row.getBoolean("timingVerified"),
                LocalDate.parse(row.getString("expires")).toEpochDay(), row.getBoolean("revoked"))
            CatalogRecording(rights, RecordingAddress(row.getInt("chapter"), row.getInt("verse")),
                row.getLong("bytes"), digest("referenceApproval"))
        }
        require(records.distinctBy { it.rights.sha256 }.size == records.size)
        return RecitationCatalog.create(records, corpus)
    }
}
