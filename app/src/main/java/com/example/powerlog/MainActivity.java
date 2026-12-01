package com.example.powerlog;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.database.sqlite.SQLiteDatabase;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnits;
    SeekBar seekBarRebate;
    TextView textRebateValue, textTotalCharges, textFinalCost;
    Button buttonCalculate, buttonHistory, buttonAbout;
    DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebateValue = findViewById(R.id.textRebateValue);

        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonAbout = findViewById(R.id.buttonAbout);

        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        // Month dropdown
        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(monthAdapter);

        // Rebate slider
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar,
                                                  int progress, boolean fromUser) {

                        double rebate = progress / 10.0;

                        textRebateValue.setText("Rebate: " +
                                String.format(Locale.getDefault(), "%.1f", rebate) + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String month = spinnerMonth.getSelectedItem().toString();
                String unitsText = editUnits.getText().toString().trim();

                if (unitsText.isEmpty()) {
                    editUnits.setError("Please enter electricity units");
                    editUnits.requestFocus();
                    return;
                }

                int units;

                try {
                    units = Integer.parseInt(unitsText);
                } catch (NumberFormatException e) {
                    editUnits.setError("Please enter valid units");
                    editUnits.requestFocus();
                    return;
                }

                if (units < 1 || units > 1000) {
                    editUnits.setError("Units must be between 1 and 1000");
                    editUnits.requestFocus();
                    return;
                }

                double rebate = seekBarRebate.getProgress() / 10.0;

                double totalCharges = 0;
                int remainingUnits = units;

                // First 200 kWh
                int block1 = Math.min(remainingUnits, 200);
                totalCharges = totalCharges + (block1 * 0.218);
                remainingUnits = remainingUnits - block1;

                // Next 100 kWh
                int block2 = Math.min(remainingUnits, 100);
                totalCharges = totalCharges + (block2 * 0.334);
                remainingUnits = remainingUnits - block2;

                // Next 300 kWh
                int block3 = Math.min(remainingUnits, 300);
                totalCharges = totalCharges + (block3 * 0.516);
                remainingUnits = remainingUnits - block3;

                // Remaining units
                totalCharges = totalCharges + (remainingUnits * 0.546);

                double finalCost = totalCharges -
                        (totalCharges * rebate / 100);

                // Display calculation results
                textTotalCharges.setText("Total Charges: RM " +
                        String.format(Locale.getDefault(), "%.2f", totalCharges));

                textFinalCost.setText("Final Cost: RM " +
                        String.format(Locale.getDefault(), "%.2f", finalCost));

                // Save bill into SQLite database
                SQLiteDatabase db = dbHelper.getWritableDatabase();

                db.execSQL("INSERT INTO bill (month, units, rebate, totalCharges, finalCost) " +
                                "VALUES (?, ?, ?, ?, ?)",
                        new Object[]{
                                month,
                                units,
                                rebate,
                                totalCharges,
                                finalCost
                        });

                db.close();

                Toast.makeText(MainActivity.this,
                        "Bill calculated and saved successfully",
                        Toast.LENGTH_SHORT).show();
            }
        });

        buttonHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(MainActivity.this,
                        HistoryActivity.class);

                startActivity(intent);
            }
        });
    }
}