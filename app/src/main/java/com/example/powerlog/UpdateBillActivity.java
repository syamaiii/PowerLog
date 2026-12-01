package com.example.powerlog;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class UpdateBillActivity extends AppCompatActivity {

    Spinner updateSpinnerMonth;
    EditText updateEditUnits;
    SeekBar updateSeekBarRebate;
    TextView updateTextRebateValue;
    Button buttonUpdateBill;

    DataHelper dbHelper;
    int billId;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_bill);

        updateSpinnerMonth = findViewById(R.id.updateSpinnerMonth);
        updateEditUnits = findViewById(R.id.updateEditUnits);
        updateSeekBarRebate = findViewById(R.id.updateSeekBarRebate);
        updateTextRebateValue = findViewById(R.id.updateTextRebateValue);
        buttonUpdateBill = findViewById(R.id.buttonUpdateBill);

        dbHelper = new DataHelper(this);

        // Set up month dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        updateSpinnerMonth.setAdapter(adapter);

        // Get selected bill ID
        billId = getIntent().getIntExtra("billId", -1);

        // Retrieve existing bill details
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bill WHERE id = ?",
                new String[]{String.valueOf(billId)}
        );

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);
            int units = cursor.getInt(2);
            double rebate = cursor.getDouble(3);

            updateEditUnits.setText(String.valueOf(units));

            for (int i = 0; i < months.length; i++) {
                if (months[i].equalsIgnoreCase(month)) {
                    updateSpinnerMonth.setSelection(i);
                    break;
                }
            }

            updateSeekBarRebate.setProgress((int) Math.round(rebate * 10));
        }

        cursor.close();
        db.close();

        // Display selected rebate
        updateTextRebateValue.setText("Rebate: " +
                String.format(Locale.getDefault(), "%.1f",
                        updateSeekBarRebate.getProgress() / 10.0) + "%");

        // Rebate slider listener
        updateSeekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar,
                                                  int progress, boolean fromUser) {

                        double rebate = progress / 10.0;

                        updateTextRebateValue.setText("Rebate: " +
                                String.format(Locale.getDefault(), "%.1f", rebate) + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Save updated bill
        buttonUpdateBill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String month = updateSpinnerMonth.getSelectedItem().toString();
                String unitsText = updateEditUnits.getText().toString().trim();

                if (unitsText.isEmpty()) {
                    updateEditUnits.setError("Please enter electricity units");
                    updateEditUnits.requestFocus();
                    return;
                }

                int units;

                try {
                    units = Integer.parseInt(unitsText);
                } catch (NumberFormatException e) {
                    updateEditUnits.setError("Please enter valid units");
                    updateEditUnits.requestFocus();
                    return;
                }

                if (units < 1 || units > 1000) {
                    updateEditUnits.setError("Units must be between 1 and 1000");
                    updateEditUnits.requestFocus();
                    return;
                }

                double rebate = updateSeekBarRebate.getProgress() / 10.0;

                // Calculate updated charges
                double totalCharges = 0;
                int remainingUnits = units;

                int block1 = Math.min(remainingUnits, 200);
                totalCharges = totalCharges + (block1 * 0.218);
                remainingUnits = remainingUnits - block1;

                int block2 = Math.min(remainingUnits, 100);
                totalCharges = totalCharges + (block2 * 0.334);
                remainingUnits = remainingUnits - block2;

                int block3 = Math.min(remainingUnits, 300);
                totalCharges = totalCharges + (block3 * 0.516);
                remainingUnits = remainingUnits - block3;

                totalCharges = totalCharges + (remainingUnits * 0.546);

                double finalCost = totalCharges -
                        (totalCharges * rebate / 100);

                // Update database record
                SQLiteDatabase updateDb = dbHelper.getWritableDatabase();

                updateDb.execSQL(
                        "UPDATE bill SET month = ?, units = ?, rebate = ?, " +
                                "totalCharges = ?, finalCost = ? WHERE id = ?",
                        new Object[]{
                                month,
                                units,
                                rebate,
                                totalCharges,
                                finalCost,
                                billId
                        }
                );

                updateDb.close();

                Toast.makeText(UpdateBillActivity.this,
                        "Bill updated successfully",
                        Toast.LENGTH_SHORT).show();

                finish();
            }
        });
    }
}