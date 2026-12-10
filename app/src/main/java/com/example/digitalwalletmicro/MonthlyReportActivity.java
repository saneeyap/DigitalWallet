package com.example.digitalwalletmicro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MonthlyReportActivity extends AppCompatActivity {

    private Spinner spinnerMonth, spinnerYear;
    private TextView tvReportHeader, tvMonthlyIncome, tvMonthlyExpense, tvMonthlyBalance, tvMonthlyEmpty;
    private RecyclerView rvMonthlyTransactions;

    private DatabaseHelper databaseHelper;
    private TransactionAdapter adapter;
    private List<TransactionModel> monthlyTransactions;

    private String[] monthNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_monthly_report);

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupSpinners();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateMonthlyReport();
    }

    private void initViews() {
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        spinnerMonth = findViewById(R.id.spinnerMonth);
        spinnerYear = findViewById(R.id.spinnerYear);
        tvReportHeader = findViewById(R.id.tvReportHeader);
        tvMonthlyIncome = findViewById(R.id.tvMonthlyIncome);
        tvMonthlyExpense = findViewById(R.id.tvMonthlyExpense);
        tvMonthlyBalance = findViewById(R.id.tvMonthlyBalance);
        tvMonthlyEmpty = findViewById(R.id.tvMonthlyEmpty);
        rvMonthlyTransactions = findViewById(R.id.rvMonthlyTransactions);
    }

    private void setupSpinners() {
        monthNames = getResources().getStringArray(R.array.months_array);
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, monthNames);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        // Populate Years (e.g. 2020 - 2030)
        List<String> yearList = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);

        for (int y = 2020; y <= 2030; y++) {
            yearList.add(String.valueOf(y));
        }

        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, yearList);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(yearAdapter);

        AdapterView.OnItemSelectedListener spinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateMonthlyReport();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };

        spinnerMonth.setOnItemSelectedListener(spinnerListener);
        spinnerYear.setOnItemSelectedListener(spinnerListener);

        // Select current month and year by default
        spinnerMonth.setSelection(currentMonth);
        int yearPosition = yearList.indexOf(String.valueOf(currentYear));
        if (yearPosition >= 0) {
            spinnerYear.setSelection(yearPosition);
        }
    }

    private void setupRecyclerView() {
        monthlyTransactions = new ArrayList<>();
        adapter = new TransactionAdapter(this, monthlyTransactions, transaction -> {
            Intent intent = new Intent(MonthlyReportActivity.this, TransactionDetailActivity.class);
            intent.putExtra("TRANSACTION_ID", transaction.getId());
            startActivity(intent);
        });

        rvMonthlyTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvMonthlyTransactions.setAdapter(adapter);
    }

    private void updateMonthlyReport() {
        int selectedMonthIndex = spinnerMonth.getSelectedItemPosition();
        String selectedYear = spinnerYear.getSelectedItem() != null ? spinnerYear.getSelectedItem().toString() : "";

        if (selectedMonthIndex == -1 || selectedYear.isEmpty()) {
            return;
        }

        String monthFormatted = String.format(Locale.getDefault(), "%02d", selectedMonthIndex + 1);
        String yearMonthKey = selectedYear + "-" + monthFormatted;

        String selectedMonthName = monthNames[selectedMonthIndex];
        tvReportHeader.setText(String.format("%s %s Summary", selectedMonthName, selectedYear));

        double monthlyIncome = databaseHelper.getMonthlyIncome(yearMonthKey);
        double monthlyExpense = databaseHelper.getMonthlyExpense(yearMonthKey);
        double monthlyBalance = monthlyIncome - monthlyExpense;

        tvMonthlyIncome.setText(String.format(Locale.getDefault(), "₹%.2f", monthlyIncome));
        tvMonthlyExpense.setText(String.format(Locale.getDefault(), "₹%.2f", monthlyExpense));
        tvMonthlyBalance.setText(String.format(Locale.getDefault(), "₹%.2f", monthlyBalance));

        monthlyTransactions = databaseHelper.getMonthlyTransactions(yearMonthKey);

        if (monthlyTransactions.isEmpty()) {
            rvMonthlyTransactions.setVisibility(View.GONE);
            tvMonthlyEmpty.setVisibility(View.VISIBLE);
        } else {
            tvMonthlyEmpty.setVisibility(View.GONE);
            rvMonthlyTransactions.setVisibility(View.VISIBLE);
            adapter.updateList(monthlyTransactions);
        }
    }
}
