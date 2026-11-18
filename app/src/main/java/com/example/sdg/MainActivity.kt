
package com.example.sdg

import android.os.Bundle
import android.graphics.Color
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var tvDate: TextView
    private lateinit var tvUsed: TextView
    private lateinit var tvRemaining: TextView
    private lateinit var tvPercentage: TextView
    private lateinit var tvSaved: TextView
    private lateinit var tvActivity: TextView
    private lateinit var waterProgress: ProgressBar

    // Demo household water usage
    private var usedLitres = 92.0

    // Illustrative daily household target
    private val goalLitres = 150.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Connect XML views
        tvDate = findViewById(R.id.tvDate)
        tvUsed = findViewById(R.id.tvUsed)
        tvRemaining = findViewById(R.id.tvRemaining)
        tvPercentage = findViewById(R.id.tvPercentage)
        tvSaved = findViewById(R.id.tvSaved)
        tvActivity = findViewById(R.id.tvActivity)
        waterProgress = findViewById(R.id.waterProgress)

        // Display current date
        val dateFormat = SimpleDateFormat(
            "EEEE, dd MMMM yyyy",
            Locale.getDefault()
        )

        tvDate.text = dateFormat.format(Date())
            .uppercase(Locale.getDefault())

        // Initial dashboard
        updateDashboard()

        // Add 10 litres
        findViewById<TextView>(R.id.btn250).setOnClickListener {
            addWater(10.0)
        }

        // Add 20 litres
        findViewById<TextView>(R.id.btn500).setOnClickListener {
            addWater(20.0)
        }

        // Add custom water amount
        findViewById<TextView>(R.id.btnCustom).setOnClickListener {
            showCustomAmountDialog()
        }

        // Bottom navigation
        findViewById<TextView>(R.id.navHome).setOnClickListener {
            Toast.makeText(this, "Home Dashboard", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.navUsage).setOnClickListener {
            Toast.makeText(this, "Track your daily water usage", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.navTips).setOnClickListener {
            Toast.makeText(this, "Check out our water-saving tip!", Toast.LENGTH_SHORT).show()
        }

        findViewById<TextView>(R.id.navAbout).setOnClickListener {
            showAboutDialog()
        }
    }

    // Format litres neatly
    private fun formatLitres(value: Double): String {
        return if (value % 1.0 == 0.0) {
            "${value.toInt()} L"
        } else {
            String.format(Locale.getDefault(), "%.1f L", value)
        }
    }

    // Add water usage
    private fun addWater(amount: Double) {

        if (amount <= 0) {
            Toast.makeText(
                this,
                "Enter a valid amount",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        usedLitres += amount

        // Update latest activity
        val time = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        ).format(Date())

        tvActivity.text =
            "💧  ${formatLitres(amount)} water usage recorded at $time"

        updateDashboard()

        Toast.makeText(
            this,
            "${formatLitres(amount)} added successfully!",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Update dashboard values
    private fun updateDashboard() {

        val percentage = ((usedLitres / goalLitres) * 100)
            .toInt()

        val remaining = goalLitres - usedLitres

        tvUsed.text = formatLitres(usedLitres)

        tvPercentage.text = "$percentage%"

        // Show daily target
        tvSaved.text = formatLitres(goalLitres)

        // Update progress bar
        waterProgress.progress = percentage.coerceIn(0, 100)

        if (remaining > 0) {
            tvRemaining.text =
                "${formatLitres(remaining)} remaining before your daily target"
        } else if (remaining == 0.0) {
            tvRemaining.text =
                "Daily target reached! Be mindful of further usage."
        } else {
            tvRemaining.text =
                "${formatLitres(-remaining)} above your daily target"
        }
    }

    // Custom water usage dialog
    private fun showCustomAmountDialog() {

        val input = EditText(this)

        input.hint = "Enter amount in litres"
        input.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

        val padding = (16 * resources.displayMetrics.density).toInt()

        input.setPadding(padding, padding, padding, padding)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Add Water Usage")
            .setMessage("Enter the water used in litres.")
            .setView(input)
            .setPositiveButton("Add", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val amount = input.text.toString().toDoubleOrNull()

                    if (amount == null || amount <= 0 || amount > 10000) {

                        input.error = "Enter a valid amount (up to 10,000 L)"

                    } else {

                        addWater(amount)
                        dialog.dismiss()
                    }
                }
        }

        dialog.show()
    }

    // Project information
    private fun showAboutDialog() {

        AlertDialog.Builder(this)
            .setTitle("About AquaSave 💧")
            .setMessage(
                "AquaSave is a water conservation awareness application.\n\n" +
                        "Our goal is to encourage responsible water consumption " +
                        "and help households monitor their daily water usage.\n\n" +
                        "Aligned with UN Sustainable Development Goal 6: " +
                        "Clean Water and Sanitation."
            )
            .setPositiveButton("Got it", null)
            .show()
    }
}
