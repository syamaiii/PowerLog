package com.example.powerlog;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    TextView viewMonth, viewUnits, viewRebate, viewTotalCharges, viewFinalCost;
    DataHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_bill);

        viewMonth = findViewById(R.id.viewMonth);
        viewUnits = findViewById(R.id.viewUnits);
        viewRebate = findViewById(R.id.viewRebate);
        viewTotalCharges = findViewById(R.id.viewTotalCharges);
        viewFinalCost = findViewById(R.id.viewFinalCost);

        dbHelper = new DataHelper(this);

        int billId = getIntent().getIntExtra("billId", -1);

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bill WHERE id = ?",
                new String[]{String.valueOf(billId)}
        );

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);
            int units = cursor.getInt(2);
            double rebate = cursor.getDouble(3);
            double totalCharges = cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            viewMonth.setText("Month: " + month);
            viewUnits.setText("Electricity Units: " + units + " kWh");

            viewRebate.setText("Rebate: " +
                    String.format(Locale.getDefault(), "%.2f", rebate) + "%");

            viewTotalCharges.setText("Total Charges: RM " +
                    String.format(Locale.getDefault(), "%.2f", totalCharges));

            viewFinalCost.setText("Final Cost: RM " +
                    String.format(Locale.getDefault(), "%.2f", finalCost));
        }

        cursor.close();
        db.close();
    }
}