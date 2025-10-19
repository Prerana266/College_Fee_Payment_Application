package com.example.collegefeepaymentapp;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText studentName, tuitionFees, miscCharges, scholarshipAmount;
    private Button calculateButton, payOnlineButton;
    private TextView totalFees;
    private MaterialToolbar toolbar;
    private FloatingActionButton fab;
    private DatabaseHelper databaseHelper; // Declare DatabaseHelper
    private long currentUserId; // Field to store the current user's ID

    // A NEW channel ID is used to ensure the settings are not cached from previous runs
    private static final String CHANNEL_ID = "college_fee_reminder_channel_high";
    private double totalAmount;

    private PendingIntent notificationPendingIntent; // To store the pending intent for cancellation

    // ActivityResultLauncher for handling notification permission request
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    // Permission is granted. Continue the action or workflow in your app.
                    scheduleNotification();
                } else {
                    // Explain to the user that the feature is unavailable because the
                    // features requires a permission that the user has denied. However,
                    // since you're already requesting it, this won't be shown usually
                    Snackbar.make(findViewById(R.id.main), "Notification permission denied", Snackbar.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set the subtitle here, as it's not in XML, and apply the desired opacity
        toolbar.setSubtitle("KJ College Of Engg. & Management Research");
        toolbar.setSubtitleTextColor(ContextCompat.getColor(this, R.color.subtitle_white));

        databaseHelper = new DatabaseHelper(this); // Initialize DatabaseHelper

        // Retrieve the userId from the Intent that started MainActivity
        currentUserId = getIntent().getLongExtra("USER_ID", -1L);
        if (currentUserId == -1L) {
            // Handle the case where USER_ID is not passed (e.g., redirect to login)
            Toast.makeText(this, "User not logged in or ID missing.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        studentName = findViewById(R.id.student_name);
        tuitionFees = findViewById(R.id.tuition_fees);
        miscCharges = findViewById(R.id.misc_charges);
        scholarshipAmount = findViewById(R.id.scholarship_amount);
        calculateButton = findViewById(R.id.calculate_button);
        payOnlineButton = findViewById(R.id.pay_online_button);
        totalFees = findViewById(R.id.total_fees);
        fab = findViewById(R.id.fab);

        createNotificationChannel();

        calculateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFees();
                // Make totalFees and payOnlineButton visible after calculation
                totalFees.setVisibility(View.VISIBLE);
                payOnlineButton.setVisibility(View.VISIBLE);

                // Introduce a slight delay before scheduling the notification
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    // Check for notification permission and schedule notification
                    if (ContextCompat.checkSelfPermission(
                            MainActivity.this, android.Manifest.permission.POST_NOTIFICATIONS) ==
                            PackageManager.PERMISSION_GRANTED) {
                        scheduleNotification();
                    } else {
                        requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
                    }
                }, 1500); // 1500 milliseconds (1.5 seconds) delay
            }
        });

        payOnlineButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (totalAmount > 0) {
                    showPaymentConfirmationDialog();
                } else {
                    Snackbar.make(v, "Please calculate fees first!", Snackbar.LENGTH_LONG).show();
                }
            }
        });

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Programmatically tint the overflow icon white
        Drawable overflowIcon = toolbar.getOverflowIcon();
        if (overflowIcon != null) {
            overflowIcon.setColorFilter(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP));
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_logout) {
            // Handle logout action
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        } else if (itemId == R.id.action_history) {
            // Handle history action
            Intent intent = new Intent(MainActivity.this, PaymentHistoryActivity.class);
            intent.putExtra("USER_ID", currentUserId); // Pass user ID to PaymentHistoryActivity
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void calculateFees() {
        String student = studentName.getText().toString();
        String tuition = tuitionFees.getText().toString();
        String misc = miscCharges.getText().toString();
        String scholarship = scholarshipAmount.getText().toString();

        if (tuition.isEmpty() || misc.isEmpty()) {
            totalFees.setText("Please enter tuition and miscellaneous charges");
            return;
        }

        double tuitionAmount;
        double miscAmount;
        double scholarshipA = 0;

        try {
            tuitionAmount = Double.parseDouble(tuition);
            miscAmount = Double.parseDouble(misc);
            if (!scholarship.isEmpty()) {
                scholarshipA = Double.parseDouble(scholarship);
            }
        } catch (NumberFormatException e) {
            totalFees.setText("Invalid number entered. Please enter valid numbers for fees.");
            return;
        }

        totalAmount = tuitionAmount + miscAmount - scholarshipA;
        totalFees.setText(String.format("Student: " + student + "\n" + "Final Payable Fees: ₹%.2f", totalAmount));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "College Fee Reminder";
            String description = "Channel for college fee payment reminders";
            int importance = NotificationManager.IMPORTANCE_HIGH; // This is the key for pop-up notifications
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void scheduleNotification() {
        if (totalAmount <= 0) {
            Snackbar.make(findViewById(R.id.main), "No fees to remind for.", Snackbar.LENGTH_LONG).show();
            return;
        }

        Intent notificationIntent = new Intent(this, NotificationReceiver.class);
        notificationIntent.setAction("com.example.collegefeepaymentapp.ACTION_REMINDER"); // Set the custom action
        notificationIntent.putExtra("student_name", studentName.getText().toString());
        notificationIntent.putExtra("total_fees", totalAmount);

        notificationPendingIntent = PendingIntent.getBroadcast(this, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.SECOND, 10);
        long triggerTime = calendar.getTimeInMillis();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // For API 31 (Android 12) and above
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, notificationPendingIntent);
            } else {
                // If permission is not granted, fall back to inexact alarm or inform the user
                Snackbar.make(findViewById(R.id.main), "Exact alarm permission denied. Reminder might be delayed.", Snackbar.LENGTH_LONG).show();
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, notificationPendingIntent);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, notificationPendingIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime, notificationPendingIntent);
        }

        Snackbar.make(findViewById(R.id.main), "Reminder set for 10 seconds from now.", Snackbar.LENGTH_LONG).show();
    }

    private void cancelNotification() {
        if (notificationPendingIntent != null) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            alarmManager.cancel(notificationPendingIntent);
            notificationPendingIntent.cancel();
            notificationPendingIntent = null; // Clear the reference
        }
    }

    private void showPaymentConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_confirm_payment, null);
        builder.setView(dialogView);

        TextView amountToPayTextView = dialogView.findViewById(R.id.dialog_amount_to_pay);
        amountToPayTextView.setText(String.format("Amount to Pay: ₹%.2f", totalAmount));

        Button payButton = dialogView.findViewById(R.id.dialog_pay_button);
        Button cancelButton = dialogView.findViewById(R.id.dialog_cancel_button);

        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // For rounded corners

        payButton.setOnClickListener(v -> {
            dialog.dismiss();
            cancelNotification();
            // Save payment to database
            String studentNameText = studentName.getText().toString();
            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime());
            databaseHelper.addPayment(currentUserId, studentNameText, totalAmount, currentDate); // Corrected call

            showCustomToast(getString(R.string.payment_successful, String.format("%.2f", totalAmount)), true);
            showCustomToast(getString(R.string.reminder_cancelled), false);
        });

        cancelButton.setOnClickListener(v -> {
            dialog.dismiss();
            showCustomToast(getString(R.string.payment_cancelled), false, true); // Added isPaymentCancelled parameter
        });

        dialog.show();
    }

    private void showCustomToast(String message, boolean isSuccess) {
        showCustomToast(message, isSuccess, false);
    }

    private void showCustomToast(String message, boolean isSuccess, boolean isPaymentCancelled) {
        LayoutInflater inflater = getLayoutInflater();
        View layout;
        ImageView icon;
        TextView text;

        if (isSuccess) {
            layout = inflater.inflate(R.layout.custom_toast_success, null);
            icon = layout.findViewById(R.id.toast_icon_success);
            text = layout.findViewById(R.id.toast_text_success);
            icon.setImageResource(R.drawable.ic_info);
        } else if (isPaymentCancelled) {
            layout = inflater.inflate(R.layout.custom_toast_payment_cancelled, null);
            icon = layout.findViewById(R.id.toast_icon_payment_cancelled);
            text = layout.findViewById(R.id.toast_text_payment_cancelled);
            icon.setImageResource(R.drawable.ic_info);
        } else {
            layout = inflater.inflate(R.layout.custom_toast_cancelled, null);
            icon = layout.findViewById(R.id.toast_icon_cancelled);
            text = layout.findViewById(R.id.toast_text_cancelled);
            icon.setImageResource(R.mipmap.ic_launcher_round);
        }
        
        text.setText(message);

        Toast toast = new Toast(getApplicationContext());
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 100);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(layout);
        toast.show();
    }
}
