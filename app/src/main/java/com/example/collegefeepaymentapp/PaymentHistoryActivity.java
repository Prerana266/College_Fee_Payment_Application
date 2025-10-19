package com.example.collegefeepaymentapp;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

public class PaymentHistoryActivity extends AppCompatActivity implements PaymentHistoryAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private PaymentHistoryAdapter adapter;
    private List<Payment> paymentList;
    private DatabaseHelper databaseHelper;
    private TextView noPaymentsMessage;
    private long userId; // Field to store the current user's ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Payment History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setTitleTextColor(getResources().getColor(android.R.color.white));

            // Set the back arrow (navigation icon) color to white
            Drawable navIcon = toolbar.getNavigationIcon();
            if (navIcon != null) {
                navIcon.setColorFilter(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP));
            }
        }

        // Retrieve the userId from the Intent
        userId = getIntent().getLongExtra("USER_ID", -1L);

        databaseHelper = new DatabaseHelper(this);
        paymentList = new ArrayList<>();
        noPaymentsMessage = findViewById(R.id.no_payments_message);
        recyclerView = findViewById(R.id.recycler_view_payment_history);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PaymentHistoryAdapter(this, paymentList, this);
        recyclerView.setAdapter(adapter);

        if (userId != -1L) {
            loadPayments();
        } else {
            // Handle case where userId is not passed (e.g., show error, finish activity)
            noPaymentsMessage.setText("Error: User ID not found.");
            noPaymentsMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadPayments() {
        paymentList.clear();
        // Call the new method to get payments for the specific user
        Cursor cursor = databaseHelper.getPaymentsForUser(userId);
        if (cursor != null && cursor.moveToFirst()) {
            noPaymentsMessage.setVisibility(View.GONE);
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAYMENT_ID));
                String studentName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_NAME));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAYMENT_AMOUNT));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PAYMENT_DATE));
                paymentList.add(new Payment(id, studentName, amount, date));
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            noPaymentsMessage.setVisibility(View.VISIBLE);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDeleteClick(long paymentId) {
        databaseHelper.deletePayment(paymentId);
        loadPayments(); // Reload payments after deletion
    }

    // Payment data class (should be in its own file usually, but for simplicity, placing it here for now)
    public static class Payment {
        long id;
        String studentName;
        double amount;
        String date;

        public Payment(long id, String studentName, double amount, String date) {
            this.id = id;
            this.studentName = studentName;
            this.amount = amount;
            this.date = date;
        }

        public long getId() {
            return id;
        }

        public String getStudentName() {
            return studentName;
        }

        public double getAmount() {
            return amount;
        }

        public String getDate() {
            return date;
        }
    }
}
