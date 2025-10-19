package com.example.collegefeepaymentapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PaymentHistoryAdapter extends RecyclerView.Adapter<PaymentHistoryAdapter.PaymentViewHolder> {

    private final Context context;
    private final List<PaymentHistoryActivity.Payment> paymentList;
    private final OnItemClickListener listener;

    public PaymentHistoryAdapter(Context context, List<PaymentHistoryActivity.Payment> paymentList, OnItemClickListener listener) {
        this.context = context;
        this.paymentList = paymentList;
        this.listener = listener;
    }

    public interface OnItemClickListener {
        void onDeleteClick(long paymentId);
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_history, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        PaymentHistoryActivity.Payment payment = paymentList.get(position);
        holder.studentNameTextView.setText(payment.getStudentName());
        holder.amountTextView.setText(String.format("Amount: ₹%.2f", payment.getAmount()));
        holder.dateTextView.setText(String.format("Date: %s", payment.getDate()));

        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(payment.getId());
            }
        });
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView studentNameTextView;
        TextView amountTextView;
        TextView dateTextView;
        Button deleteButton;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            studentNameTextView = itemView.findViewById(R.id.text_view_student_name);
            amountTextView = itemView.findViewById(R.id.text_view_payment_amount);
            dateTextView = itemView.findViewById(R.id.text_view_payment_date);
            deleteButton = itemView.findViewById(R.id.button_delete_payment);
        }
    }
}
