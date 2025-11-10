package com.example.mojeqrappka

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.util.Date

class GenerateQrActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_generate_qr)

        val ibanEditText: EditText = findViewById(R.id.ibanEditText)
        val defaultIbanCheckBox: CheckBox = findViewById(R.id.defaultIbanCheckBox)
        val amountEditText: EditText = findViewById(R.id.amountEditText)
        val currencySpinner: Spinner = findViewById(R.id.currencySpinner)
        val variableSymbolEditText: EditText = findViewById(R.id.variableSymbolEditText)
        val constantSymbolEditText: EditText = findViewById(R.id.constantSymbolEditText)
        val generateButton: Button = findViewById(R.id.generateButton)
        val qrCodeImageView: ImageView = findViewById(R.id.qrCodeImageView)

        // Setup currency spinner
        val currencies = arrayOf("CZK")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        currencySpinner.adapter = adapter

        // Checkbox logic
        val defaultIban = "CZ1901000000270334070287"
        defaultIbanCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ibanEditText.setText(defaultIban)
            } else {
                ibanEditText.setText("")
            }
        }

        generateButton.setOnClickListener {
            val iban = ibanEditText.text.toString()
            var amount = amountEditText.text.toString()
            val currency = currencySpinner.selectedItem.toString()
            val variableSymbol = variableSymbolEditText.text.toString()
            val constantSymbol = constantSymbolEditText.text.toString()

            if (iban.isNotEmpty() && amount.isNotEmpty()) {
                // Append .00 to amount if it's a whole number
                if (!amount.contains(".")) {
                    amount += ".00"
                }

                val timestamp = Date().time.toString()
                val message = "MIMOŘÁDNÝ VKLAD"

                // Build the payment string in the correct order
                var paymentString = "SPD*1.0*ACC:$iban*AM:$amount*CC:$currency*PT:IP*MSG:$message"

                if (variableSymbol.isNotEmpty()) {
                    paymentString += "*X-VS:$variableSymbol"
                }
                if (constantSymbol.isNotEmpty()) {
                    paymentString += "*X-KS:$constantSymbol"
                }

                // Add the specific symbol (timestamp)
                paymentString += "*X-SS:$timestamp"

                // Add trailing star as requested
                paymentString += "*"

                try {
                    val hints = mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")
                    val barcodeEncoder = BarcodeEncoder()
                    val bitmap = barcodeEncoder.encodeBitmap(paymentString, BarcodeFormat.QR_CODE, 400, 400, hints)
                    qrCodeImageView.setImageBitmap(bitmap)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
