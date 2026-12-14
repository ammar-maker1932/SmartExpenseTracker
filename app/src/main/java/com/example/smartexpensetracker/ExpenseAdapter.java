package com.example.smartexpensetracker;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ExpenseAdapter extends
        RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    private ArrayList<Expense> expenseList;

    public interface OnDeleteClickListener {
        void onDeleteClick(Expense expense);
    }

    private OnDeleteClickListener listener;

    public ExpenseAdapter(
            ArrayList<Expense> expenseList,
            OnDeleteClickListener listener) {

        this.expenseList = expenseList;
        this.listener = listener;
    }

    public static class ExpenseViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtCategory;
        TextView txtDescription;
        TextView txtDate;
        TextView txtAmount;
        Button btnDeleteExpense;

        public ExpenseViewHolder(@NonNull View itemView) {

            super(itemView);

            txtCategory = itemView.findViewById(R.id.txtCategory);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtAmount = itemView.findViewById(R.id.txtAmount);

            btnDeleteExpense =
                    itemView.findViewById(R.id.btnDeleteExpense);
        }
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);

        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ExpenseViewHolder holder, int position) {

        Expense expense = expenseList.get(position);

        holder.txtCategory.setText(expense.getCategory());

        holder.txtDescription.setText(
                expense.getDescription()
        );

        holder.txtDate.setText(expense.getDate());

        holder.txtAmount.setText(
                "Rs. " + expense.getAmount()
        );

        holder.btnDeleteExpense.setOnClickListener(v -> {

            if (listener != null) {
                listener.onDeleteClick(expense);
            }

        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }
}
