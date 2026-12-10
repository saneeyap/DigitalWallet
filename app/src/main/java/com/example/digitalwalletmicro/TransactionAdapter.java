package com.example.digitalwalletmicro;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(TransactionModel transaction);
    }

    private Context context;
    private List<TransactionModel> transactionList;
    private OnItemClickListener listener;

    public TransactionAdapter(Context context, List<TransactionModel> transactionList, OnItemClickListener listener) {
        this.context = context;
        this.transactionList = transactionList;
        this.listener = listener;
    }

    public void updateList(List<TransactionModel> newList) {
        this.transactionList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransactionModel item = transactionList.get(position);

        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategory());
        holder.tvDate.setText(item.getDate());

        boolean isIncome = "Income".equalsIgnoreCase(item.getType());

        if (isIncome) {
            holder.tvAmount.setText(String.format(Locale.getDefault(), "+ ₹%.2f", item.getAmount()));
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.income_green));

            holder.tvTypeBadge.setText("Income");
            holder.tvTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.income_green));
            holder.tvTypeBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.income_bg));

            holder.viewTypeIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.income_green));
        } else {
            holder.tvAmount.setText(String.format(Locale.getDefault(), "- ₹%.2f", item.getAmount()));
            holder.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.expense_red));

            holder.tvTypeBadge.setText("Expense");
            holder.tvTypeBadge.setTextColor(ContextCompat.getColor(context, R.color.expense_red));
            holder.tvTypeBadge.setBackgroundColor(ContextCompat.getColor(context, R.color.expense_bg));

            holder.viewTypeIndicator.setBackgroundColor(ContextCompat.getColor(context, R.color.expense_red));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return transactionList != null ? transactionList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDate, tvAmount, tvTypeBadge;
        View viewTypeIndicator;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvTypeBadge = itemView.findViewById(R.id.tvTypeBadge);
            viewTypeIndicator = itemView.findViewById(R.id.viewTypeIndicator);
        }
    }
}
