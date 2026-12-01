package com.example.powerlog;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    DataHelper dbHelper;

    ArrayList<String> billList;
    ArrayList<Integer> billIds;

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);

        dbHelper = new DataHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);

        // Select a bill to View, Update or Delete
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {

            AlertDialog.Builder dialog =
                    new AlertDialog.Builder(HistoryActivity.this);

            dialog.setTitle("Manage Bill");

            dialog.setItems(
                    new String[]{"View", "Update", "Delete"},
                    new DialogInterface.OnClickListener() {

                        @Override
                        public void onClick(DialogInterface dialogInterface, int choice) {

                            int selectedBillId = billIds.get(position);

                            switch (choice) {

                                case 0:
                                    // View Bill
                                    Intent viewIntent = new Intent(
                                            HistoryActivity.this,
                                            ViewBillActivity.class
                                    );

                                    viewIntent.putExtra("billId", selectedBillId);
                                    startActivity(viewIntent);
                                    break;

                                case 1:
                                    // Update Bill
                                    Intent updateIntent = new Intent(
                                            HistoryActivity.this,
                                            UpdateBillActivity.class
                                    );

                                    updateIntent.putExtra("billId", selectedBillId);
                                    startActivity(updateIntent);
                                    break;

                                case 2:
                                    // Delete Bill
                                    new AlertDialog.Builder(HistoryActivity.this)
                                            .setTitle("Delete Bill")
                                            .setMessage("Are you sure you want to delete this bill?")
                                            .setPositiveButton("Yes",
                                                    new DialogInterface.OnClickListener() {
                                                        @Override
                                                        public void onClick(DialogInterface d, int which) {

                                                            SQLiteDatabase db =
                                                                    dbHelper.getWritableDatabase();

                                                            db.execSQL(
                                                                    "DELETE FROM bill WHERE id = ?",
                                                                    new Object[]{selectedBillId}
                                                            );

                                                            db.close();

                                                            Toast.makeText(
                                                                    HistoryActivity.this,
                                                                    "Bill deleted successfully",
                                                                    Toast.LENGTH_SHORT
                                                            ).show();

                                                            refreshList();
                                                        }
                                                    })
                                            .setNegativeButton("No", null)
                                            .show();

                                    break;
                            }
                        }
                    });

            dialog.show();
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        refreshList();
    }

    // Retrieve and refresh bill records
    public void refreshList() {

        billList.clear();
        billIds.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, month, finalCost FROM bill",
                null
        );

        while (cursor.moveToNext()) {

            int billId = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(2);

            billIds.add(billId);

            String bill = month + "                 RM " +
                    String.format(Locale.getDefault(), "%.2f", finalCost);

            billList.add(bill);
        }

        cursor.close();
        db.close();

        adapter.notifyDataSetChanged();
    }
}