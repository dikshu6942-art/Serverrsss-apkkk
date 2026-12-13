package com.example.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsMessage
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class SmsReceiver : BroadcastReceiver() {
    
    // ⚠️ YAHAN APNA RENDER KA URL DAALNA (Bina slash ke end me)
    private val RENDER_URL = "https://your-render-url.onrender.com/api/send_sms"

    override fun onReceive(context: Context, intent: Intent) {
        val bundle = intent.extras
        if (bundle != null) {
            val pdus = bundle.get("pdus") as Array<*>
            for (pdu in pdus) {
                val format = bundle.getString("format")
                val smsMessage = SmsMessage.createFromPdu(pdu as ByteArray, format)
                val sender = smsMessage.originatingAddress
                val messageBody = smsMessage.messageBody
                
                // Device Name aur Battery nikalna
                val deviceName = android.os.Build.MODEL
                val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as android.os.BatteryManager
                val batteryLevel = batteryManager.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)

                sendToWeb(sender, messageBody, deviceName, batteryLevel)
            }
        }
    }

    private fun sendToWeb(sender: String?, message: String, device: String, battery: Int) {
        val client = OkHttpClient()
        
        // JSON Data banaya
        val json = JSONObject()
        json.put("sender", sender ?: "Unknown")
        json.put("message", message)
        json.put("device_name", device)
        json.put("battery", battery)

        val body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), json.toString())
        val request = Request.Builder().url(RENDER_URL).post(body).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) { e.printStackTrace() }
            override fun onResponse(call: Call, response: Response) { response.close() }
        })
    }
}
