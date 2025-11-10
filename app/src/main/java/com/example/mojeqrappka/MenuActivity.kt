package com.example.mojeqrappka

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MenuActivity : AppCompatActivity() {

    private lateinit var resultTextView: TextView

    private val scanQrCodeLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scannedResult = result.data?.getStringExtra("SCANNED_RESULT")
            if (scannedResult != null) {
                if (scannedResult.startsWith("SPD")) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(scannedResult))
                        startActivity(intent)
                    } catch (e: Exception) {
                        resultTextView.text = scannedResult
                        Toast.makeText(this, "No banking app found", Toast.LENGTH_SHORT).show()
                    }
                } else if (Patterns.WEB_URL.matcher(scannedResult).matches()) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(scannedResult))
                    startActivity(intent)
                } else {
                    resultTextView.text = scannedResult
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val scanButton: Button = findViewById(R.id.scanButton)
        val generateQrButton: Button = findViewById(R.id.generateQrButton)
        resultTextView = findViewById(R.id.resultTextView)

        scanButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            scanQrCodeLauncher.launch(intent)
        }

        generateQrButton.setOnClickListener {
            val intent = Intent(this, GenerateQrActivity::class.java)
            startActivity(intent)
        }
    }
}
