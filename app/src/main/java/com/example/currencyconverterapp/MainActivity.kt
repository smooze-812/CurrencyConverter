package com.example.currencyconverterapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.currencyconverterapp.databinding.ActivityMainBinding
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val currencies = listOf("RUB", "USD", "EUR")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinners()

        binding.btnConvert.setOnClickListener {
            convertCurrency()
        }
    }

    private fun setupSpinners() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            currencies
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spinnerFrom.adapter = adapter
        binding.spinnerTo.adapter = adapter

        binding.spinnerFrom.setSelection(1) // USD
        binding.spinnerTo.setSelection(2)   // EUR
    }

    private fun convertCurrency() {
        val amountText = binding.editAmount.text.toString().trim()
        val usdRateText = binding.editUsdRate.text.toString().trim()
        val eurRateText = binding.editEurRate.text.toString().trim()

        val amount = amountText.toDoubleOrNull()
        val usdRate = usdRateText.toDoubleOrNull()
        val eurRate = eurRateText.toDoubleOrNull()

        if (amount == null || amount < 0) {
            showError("Введите корректную сумму")
            return
        }

        if (usdRate == null || usdRate <= 0) {
            showError("Введите корректный курс USD")
            return
        }

        if (eurRate == null || eurRate <= 0) {
            showError("Введите корректный курс EUR")
            return
        }

        val fromCurrency = binding.spinnerFrom.selectedItem.toString()
        val toCurrency = binding.spinnerTo.selectedItem.toString()

        val result = calculateConversion(
            amount = amount,
            fromCurrency = fromCurrency,
            toCurrency = toCurrency,
            usdRate = usdRate,
            eurRate = eurRate
        )

        val formatter = DecimalFormat("#,##0.00")

        binding.tvRates.text =
            "USD → RUB: $usdRate\nEUR → RUB: $eurRate"

        binding.tvResult.text =
            "Результат: ${formatter.format(amount)} $fromCurrency = ${formatter.format(result)} $toCurrency"
    }

    private fun calculateConversion(
        amount: Double,
        fromCurrency: String,
        toCurrency: String,
        usdRate: Double,
        eurRate: Double
    ): Double {
        if (fromCurrency == toCurrency) {
            return amount
        }

        val amountInRub = when (fromCurrency) {
            "RUB" -> amount
            "USD" -> amount * usdRate
            "EUR" -> amount * eurRate
            else -> amount
        }

        return when (toCurrency) {
            "RUB" -> amountInRub
            "USD" -> amountInRub / usdRate
            "EUR" -> amountInRub / eurRate
            else -> amountInRub
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        binding.tvResult.text = "Ошибка: $message"
    }
}