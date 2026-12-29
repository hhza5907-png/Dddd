package com.securefiles.app

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.nio.ByteBuffer

class LocalVpnService : VpnService() {

    companion object {
        @Volatile
        var isRunning = false
        var onPacketCaptured: ((String) -> Unit)? = null
    }

    private var vpnInterface: ParcelFileDescriptor? = null
    private var captureThread: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopVpn()
            return START_NOT_STICKY
        }
        startVpn()
        return START_STICKY
    }

    private fun startVpn() {
        if (isRunning) return
        try {
            val builder = Builder()
                .setSession("SecureFilesCapture")
                .addAddress("10.0.0.2", 32)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("8.8.8.8")

            // استثناء التطبيق نفسه حتى لا يدخل في حلقة مفرغة
            builder.addDisallowedApplication(packageName)

            vpnInterface = builder.establish()
            isRunning = true
            onPacketCaptured?.invoke(">> VPN Sniffer Started (No-Root Mode)")

            captureThread = Thread {
                val input = FileInputStream(vpnInterface!!.fileDescriptor)
                val packet = ByteBuffer.allocate(32767)

                while (isRunning && !Thread.currentThread().isInterrupted) {
                    try {
                        val length = input.read(packet.array())
                        if (length > 0) {
                            parsePacket(packet.array(), length)
                            packet.clear()
                        }
                    } catch (e: Exception) {
                        break
                    }
                }
            }
            captureThread?.start()
        } catch (e: Exception) {
            onPacketCaptured?.invoke(">> VPN Error: ${e.message}")
            stopVpn()
        }
    }

    private fun parsePacket(data: ByteArray, length: Int) {
        if (length < 20) return
        val version = (data[0].toInt() shr 4) and 0x0F
        if (version != 4) return // IPv4 فقط للتبسيط

        val protocol = data[9].toInt() and 0xFF
        val protoName = when (protocol) {
            6 -> "TCP"
            17 -> "UDP"
            1 -> "ICMP"
            else -> "OTHER($protocol)"
        }

        val srcIp = "${data[12].toInt() and 0xFF}.${data[13].toInt() and 0xFF}.${data[14].toInt() and 0xFF}.${data[15].toInt() and 0xFF}"
        val dstIp = "${data[16].toInt() and 0xFF}.${data[17].toInt() and 0xFF}.${data[18].toInt() and 0xFF}.${data[19].toInt() and 0xFF}"

        val ihl = (data[0].toInt() and 0x0F) * 4
        var portsInfo = ""
        if ((protocol == 6 || protocol == 17) && length >= ihl + 4) {
            val srcPort = ((data[ihl].toInt() and 0xFF) shl 8) or (data[ihl + 1].toInt() and 0xFF)
            val dstPort = ((data[ihl + 2].toInt() and 0xFF) shl 8) or (data[ihl + 3].toInt() and 0xFF)
            portsInfo = ":$srcPort -> :$dstPort"
        }

        val summary = "[$protoName] $srcIp -> $dstIp $portsInfo ($length bytes)"
        onPacketCaptured?.invoke(summary)
    }

    private fun stopVpn() {
        isRunning = false
        captureThread?.interrupt()
        try {
            vpnInterface?.close()
        } catch (_: Exception) {}
        vpnInterface = null
        onPacketCaptured?.invoke(">> VPN Sniffer Stopped.")
        stopSelf()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }
}
