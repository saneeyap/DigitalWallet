package com.example.digitalwalletmicro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class TransactionDetailActivity extends AppCompatActivity {

    private TextView tvTypeBadge, tvAmount, tvTitle, tvCategory, tvDate, tvNotes;
    private Button btnEdit, btnDelete;

    private DatabaseHelper databaseHelper;
    private int transactionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_detail);

        databaseHelper = new DatabaseHelper(this);

        if (getIntent() != null && getIntent().hasExtra("TRANSACTION_ID")) {
            transactionId = getIntent().getIntExtra("TRANSACTION_ID", -1);
        }

        if (transactionId == -1) {
            Toast.makeText(this, "Invalid transaction ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTransactionDetails();
    }

    private void initViews() {
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        tvTypeBadge = findViewById(R.id.tvTypeBadge);
        tvAmount = findViewById(R.id.tvAmount);
        tvTitle = findViewById(R.id.tvTitle);
        tvCategory = findViewById(R.id.tvCategory);
        tvDate = findViewById(R.id.tvDate);
        tvNotes = findViewById(R.id.tvNotes);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void loadTransactionDetails() {
        TransactionModel transactionModel = databaseHelper.getTransactionById(transactionId);

        if (transactionModel == null) {
            Toast.makeText(this, "Transaction not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTitle.setText(transactionModel.getTitle());
        tvCategory.setText(transactionModel.getCategory());
        tvDate.setText(transactionModel.getDate());

        String notes = transactionModel.getNotes();
        if (TextUtils.isEmpty(notes)) {
            tvNotes.setText(R.string.no_notes);
        } else {
            tvNotes.setText(notes);
        }

        boolean isIncome = "Income".equalsIgnoreCase(transactionModel.getType());
        if (isIncome) {
            tvTypeBadge.setText("INCOME");
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.income_green));
            tvTypeBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.income_bg));

            tvAmount.setText(String.format(Locale.getDefault(), "+ ₹%.2f", transactionModel.getAmount()));
            tvAmount.setTextColor(ContextCompat.getColor(this, R.color.income_green));
        } else {
            tvTypeBadge.setText("EXPENSE");
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.expense_red));
            tvTypeBadge.setBackgroundColor(ContextCompat.getColor(this, R.color.expense_bg));

            tvAmount.setText(String.format(Locale.getDefault(), "- ₹%.2f", transactionModel.getAmount()));
            tvAmount.setTextColor(ContextCompat.getColor(this, R.color.expense_red));
        }
    }

    private void setupListeners() {
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(TransactionDetailActivity.this, EditTransactionActivity.class);
            intent.putExtra("TRANSACTION_ID", transactionId);
            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> confirmAndDeleteTransaction());
    }

    private void confirmAndDeleteTransaction() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_msg)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    int rowsDeleted = databaseHelper.deleteTransaction(transactionId);
                    if (rowsDeleted > 0) {
                        Toast.makeText(TransactionDetailActivity.this, "Transaction deleted successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(TransactionDetailActivity.this, "Failed to delete transaction", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }
}
