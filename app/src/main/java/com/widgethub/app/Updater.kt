package com.widgethub.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Checks GitHub Releases for a newer build. Works while the repo is public. */
object Updater {
    private const val API = "https://api.github.com/repos/nicolasboupn-blip/Whub/releases/latest"

    fun current(a: Activity): Long =
        try {
            a.packageManager.getPackageInfo(a.packageName, 0).longVersionCode
        } catch (e: Exception) {
            1L
        }

    fun check(a: Activity, manual: Boolean) {
        Thread {
            var err: String? = null
            var latest = 0L
            var apk: String? = null
            try {
                val con = URL(API).openConnection() as HttpURLConnection
                con.connectTimeout = 8000
                con.readTimeout = 8000
                con.setRequestProperty("Accept", "application/vnd.github+json")
                if (con.responseCode != 200) throw Exception("HTTP " + con.responseCode)
                val j = JSONObject(con.inputStream.bufferedReader().readText())
                latest = j.getString("tag_name").removePrefix("build-").toLong()
                val assets = j.getJSONArray("assets")
                for (i in 0 until assets.length()) {
                    val o = assets.getJSONObject(i)
                    if (o.getString("name").endsWith(".apk")) apk = o.getString("browser_download_url")
                }
            } catch (e: Exception) {
                err = e.message ?: "error"
            }
            a.runOnUiThread {
                if (a.isFinishing) return@runOnUiThread
                val cur = current(a)
                if (err != null) {
                    if (manual) Toast.makeText(a, "Update check failed ($err). The repo must be public.", Toast.LENGTH_LONG).show()
                } else if (latest > cur && apk != null) {
                    val url = apk
                    AlertDialog.Builder(a)
                        .setTitle("Update available")
                        .setMessage("Build $latest is out (you have build $cur). Download and install it?")
                        .setPositiveButton("Update") { _, _ ->
                            a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                        .setNegativeButton("Later", null)
                        .show()
                } else if (manual) {
                    Toast.makeText(a, "You are on the latest build ($cur).", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}
