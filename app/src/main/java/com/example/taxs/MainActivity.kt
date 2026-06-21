package com.example.taxs

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etBillAmount: EditText
    private lateinit var etTipPercent: EditText
    private lateinit var etPeopleCount: EditText
    private lateinit var rgRounding: RadioGroup
    private lateinit var btnCalculate: Button
    private lateinit var tvTipAmount: TextView
    private lateinit var tvTotalAmount: TextView
    private lateinit var tvPerPerson: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etBillAmount = findViewById(R.id.etBillAmount)
        etTipPercent = findViewById(R.id.etTipPercent)
        etPeopleCount = findViewById(R.id.etPeopleCount)
        rgRounding = findViewById(R.id.rgRounding)
        btnCalculate = findViewById(R.id.btnCalculate)
        tvTipAmount = findViewById(R.id.tvTipAmount)
        tvTotalAmount = findViewById(R.id.tvTotalAmount)
        tvPerPerson = findViewById(R.id.tvPerPerson)

        etTipPercent.setText("15")
        etPeopleCount.setText("1")

        btnCalculate.setOnClickListener {
            calculateTip()
        }
    }

    private fun calculateTip() {
        try {
            val billString = etBillAmount.text.toString().trim()
            if (billString.isEmpty()) {
                showError("Введите сумму счета")
                return
            }
            val billAmount = billString.replace(',', '.').toDoubleOrNull()
            if (billAmount == null || billAmount < 0) {
                showError("Введите корректную сумму счета (положительное число)")
                return
            }

            val tipPercentString = etTipPercent.text.toString().trim()
            val tipPercent = if (tipPercentString.isEmpty()) {
                15
            } else {
                tipPercentString.toIntOrNull()
            }

            if (tipPercent == null || tipPercent < 5 || tipPercent > 30) {
                showError("Процент чаевых должен быть от 5 до 30")
                return
            }

            val peopleString = etPeopleCount.text.toString().trim()
            val peopleCount = if (peopleString.isEmpty()) {
                1
            } else {
                peopleString.toIntOrNull()
            }

            if (peopleCount == null || peopleCount < 1 || peopleCount > 20) {
                showError("Количество человек должно быть от 1 до 20")
                return
            }

            var tipAmount = billAmount * tipPercent / 100.0

            val selectedRoundingId = rgRounding.checkedRadioButtonId
            tipAmount = when (selectedRoundingId) {
                R.id.rbRoundDown -> kotlin.math.floor(tipAmount)
                R.id.rbRoundUp -> kotlin.math.ceil(tipAmount)
                R.id.rbRoundNearest -> kotlin.math.round(tipAmount)
                else -> tipAmount
            }

            val totalAmount = billAmount + tipAmount
            val perPerson = totalAmount / peopleCount

            tvTipAmount.text = String.format("%.2f", tipAmount)
            tvTotalAmount.text = String.format("%.2f", totalAmount)
            tvPerPerson.text = String.format("%.2f", perPerson)

        } catch (e: NumberFormatException) {
            showError("Введите корректные числовые значения")
        } catch (e: Exception) {
            showError("Произошла ошибка при расчете")
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        tvTipAmount.text = "0.00"
        tvTotalAmount.text = "0.00"
        tvPerPerson.text = "0.00"
    }
}