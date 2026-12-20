package com.widgethub.app

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Typeface
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.concurrent.atomic.AtomicInteger

/**
 * Raw USB HID reader. Bypasses Android's input system, so every bit the controller sends
 * shows up, even buttons Android has no name for. Tiles appear when a bit changes.
 */
class RawUsb(private val ctx: Context) {
    val box = LinearLayout(ctx)
    private val status: TextView
    private val hex: TextView
    private val grid = GridLayout(ctx)
    private val listBox = LinearLayout(ctx)
    private val main = Handler(Looper.getMainLooper())
    private val usb = ctx.getSystemService(Context.USB_SERVICE) as UsbManager
    private val action = "com.widgethub.app.USB_PERM"

    @Volatile private var running = false
    private var pending: UsbDevice? = null
    private var registered = false

    private class Stream {
        var base: ByteArray? = null
        val tiles = HashMap<Int, TextView>()
        val on = HashMap<Int, Boolean>()
        val counts = HashMap<Int, Int>()
    }

    private val streams = HashMap<Int, Stream>()

    private val rcv = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            val d = pending ?: return
            if (i.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) start(d)
            else status.text = "USB permission was denied. Tap the device again and press Allow."
        }
    }

    init {
        box.orientation = LinearLayout.VERTICAL
        box.add(Ui.section(ctx, "RAW USB MODE (use this if buttons are missing above)"))
        box.add(Ui.text(ctx, "Reads the controller directly. Stops the normal input of that device while on. Flip a switch and a tile appears for it.", 12f, Ui.SUB), 4)
        box.add(Ui.button(ctx, "Find USB controllers", false) { find() }, 8)
        status = Ui.text(ctx, "", 12f, Ui.SUB)
        box.add(status, 6)
        listBox.orientation = LinearLayout.VERTICAL
        box.add(listBox, 4)
        hex = Ui.text(ctx, "", 11f, Ui.TEXT)
        hex.typeface = Typeface.MONOSPACE
        box.add(hex, 6)
        grid.columnCount = 4
        box.add(grid, 6)
    }

    private fun hidInterfaces(d: UsbDevice): List<UsbInterface> {
        val out = ArrayList<UsbInterface>()
        for (i in 0 until d.interfaceCount) {
            val inf = d.getInterface(i)
            if (inf.interfaceClass == UsbConstants.USB_CLASS_HID) out.add(inf)
        }
        return out
    }

    private fun find() {
        listBox.removeAllViews()
        val all = usb.deviceList.values.toList()
        if (all.isEmpty()) {
            status.text = "No USB devices seen. Check the OTG cable and that the TQS has power."
            return
        }
        status.text = "USB devices: " + all.size + ". Tap the TQS:"
        for (d in all) {
            val n = hidInterfaces(d).size
            val label = (d.productName ?: "USB device") + "  " + String.format("%04x:%04x", d.vendorId, d.productId) + "  (" + n + " HID)"
            if (n == 0) {
                listBox.add(Ui.text(ctx, label + " - not a controller", 12f, Ui.SUB), 6)
            } else {
                listBox.add(Ui.button(ctx, label, true) { request(d) }, 6)
            }
        }
    }

    private fun request(d: UsbDevice) {
        if (usb.hasPermission(d)) { start(d); return }
        pending = d
        if (!registered) {
            val f = IntentFilter(action)
            if (Build.VERSION.SDK_INT >= 33) ctx.registerReceiver(rcv, f, Context.RECEIVER_NOT_EXPORTED)
            else ctx.registerReceiver(rcv, f)
            registered = true
        }
        val pi = PendingIntent.getBroadcast(ctx, 0, Intent(action).setPackage(ctx.packageName), PendingIntent.FLAG_MUTABLE)
        usb.requestPermission(d, pi)
    }

    private fun start(d: UsbDevice) {
        stop()
        val conn = usb.openDevice(d)
        if (conn == null) {
            status.text = "Could not open the device."
            return
        }
        val list = hidInterfaces(d)
        val jobs = ArrayList<Pair<UsbInterface, UsbEndpoint>>()
        for (inf in list) {
            for (e in 0 until inf.endpointCount) {
                val ep = inf.getEndpoint(e)
                if (ep.direction == UsbConstants.USB_DIR_IN && ep.type == UsbConstants.USB_ENDPOINT_XFER_INT) {
                    jobs.add(Pair(inf, ep))
                    break
                }
            }
        }
        if (jobs.isEmpty()) {
            conn.close()
            status.text = "No readable HID input found on this device."
            return
        }
        streams.clear()
        grid.removeAllViews()
        running = true
        status.text = "Raw mode ON: " + (d.productName ?: "device") + ". Flip switches and press buttons."
        listBox.removeAllViews()
        listBox.add(Ui.button(ctx, "Stop raw mode", false) { stop() }, 4)
        val left = AtomicInteger(jobs.size)
        for (job in jobs) {
            val inf = job.first
            val ep = job.second
            val sid = inf.id
            conn.claimInterface(inf, true)
            Thread {
                val buf = ByteArray(maxOf(ep.maxPacketSize, 8))
                try {
                    while (running) {
                        val n = conn.bulkTransfer(ep, buf, buf.size, 200)
                        if (n > 0) {
                            val data = buf.copyOf(n)
                            main.post { report(sid, data) }
                        }
                    }
                } catch (e: Exception) {
                }
                try { conn.releaseInterface(inf) } catch (e: Exception) {}
                if (left.decrementAndGet() == 0) {
                    try { conn.close() } catch (e: Exception) {}
                }
            }.start()
        }
    }

    fun stop() {
        if (running) {
            running = false
            status.text = "Raw mode stopped."
        }
    }

    private fun report(sid: Int, data: ByteArray) {
        val sb = StringBuilder()
        sb.append("if").append(sid).append(": ")
        for (b in data) sb.append(String.format("%02x ", b.toInt() and 0xFF))
        hex.text = sb.toString()
        val s = streams.getOrPut(sid) { Stream() }
        val base = s.base
        if (base == null || base.size != data.size) {
            s.base = data.copyOf()
            return
        }
        for (j in data.indices) {
            val diff = (data[j].toInt() xor base[j].toInt()) and 0xFF
            for (b in 0 until 8) {
                val bit = j * 8 + b
                val cur = ((diff shr b) and 1) == 1
                val was = s.on[bit] ?: false
                if (cur == was) continue
                s.on[bit] = cur
                if (cur) s.counts[bit] = (s.counts[bit] ?: 0) + 1
                var tv = s.tiles[bit]
                if (tv == null) {
                    tv = TextView(ctx)
                    tv.gravity = Gravity.CENTER
                    tv.textSize = 12f
                    tv.setTextColor(Ui.TEXT)
                    val lp = GridLayout.LayoutParams()
                    lp.width = ctx.dp(76)
                    lp.height = ctx.dp(52)
                    lp.setMargins(ctx.dp(3), ctx.dp(3), ctx.dp(3), ctx.dp(3))
                    grid.addView(tv, lp)
                    s.tiles[bit] = tv
                }
                tv.background = Ui.round(ctx, if (cur) Ui.ACCENT else 0xFF1F6B45.toInt(), 10)
                tv.text = "B" + j + "." + b + "\nx" + (s.counts[bit] ?: 0)
            }
        }
    }
}
