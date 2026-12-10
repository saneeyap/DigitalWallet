package com.example.digitalwalletmicro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvWalletBalance, tvTotalIncome, tvTotalExpense, tvEmptyState;
    private Button btnToAddTransaction, btnToMonthlyReport;
    private RecyclerView rvTransactions;

    private DatabaseHelper databaseHelper;
    private TransactionAdapter transactionAdapter;
    private List<TransactionModel> transactionList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupRecyclerView();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void initViews() {
        tvWalletBalance = findViewById(R.id.tvWalletBalance);
        tvTotalIncome = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnToAddTransaction = findViewById(R.id.btnToAddTransaction);
        btnToMonthlyReport = findViewById(R.id.btnToMonthlyReport);
        rvTransactions = findViewById(R.id.rvTransactions);
    }

    private void setupRecyclerView() {
        transactionList = new ArrayList<>();
        transactionAdapter = new TransactionAdapter(this, transactionList, transaction -> {
            Intent intent = new Intent(MainActivity.this, TransactionDetailActivity.class);
            intent.putExtra("TRANSACTION_ID", transaction.getId());
            startActivity(intent);
        });

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(transactionAdapter);
    }

    private void setupClickListeners() {
        btnToAddTransaction.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            startActivity(intent);
        });

        btnToMonthlyReport.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MonthlyReportActivity.class);
            startActivity(intent);
        });
    }

    private void loadDashboardData() {
        // Calculate Wallet Balance = Total Income - Total Expenses
        double totalIncome = databaseHelper.getTotalIncome();
        double totalExpenses = databaseHelper.getTotalExpenses();
        double walletBalance = databaseHelper.getWalletBalance();

        tvTotalIncome.setText(String.format(Locale.getDefault(), "₹%.2f", totalIncome));
        tvTotalExpense.setText(String.format(Locale.getDefault(), "₹%.2f", totalExpenses));
        tvWalletBalance.setText(String.format(Locale.getDefault(), "₹%.2f", walletBalance));

        // Load Transactions from SQLite
        transactionList = databaseHelper.getAllTransactions();

        if (transactionList.isEmpty()) {
            rvTransactions.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvTransactions.setVisibility(View.VISIBLE);
            transactionAdapter.updateList(transactionList);
        }
    }
}
