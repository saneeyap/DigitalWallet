package com.example.digitalwalletmicro;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditTransactionActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private RadioButton rbIncome, rbExpense;
    private EditText etTitle, etAmount, etDate, etNotes;
    private Spinner spinnerCategory;
    private Button btnUpdate, btnCancel;

    private DatabaseHelper databaseHelper;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;

    private int transactionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_transaction);

        databaseHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        if (getIntent() != null && getIntent().hasExtra("TRANSACTION_ID")) {
            transactionId = getIntent().getIntExtra("TRANSACTION_ID", -1);
        }

        if (transactionId == -1) {
            Toast.makeText(this, "Invalid transaction ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupDatePicker();
        loadExistingData();
        setupListeners();
    }

    private void initViews() {
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        rgType = findViewById(R.id.rgType);
        rbIncome = findViewById(R.id.rbIncome);
        rbExpense = findViewById(R.id.rbExpense);
        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        etNotes = findViewById(R.id.etNotes);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void loadExistingData() {
        TransactionModel existingTransaction = databaseHelper.getTransactionById(transactionId);
        if (existingTransaction == null) {
            Toast.makeText(this, "Transaction not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        boolean isIncome = "Income".equalsIgnoreCase(existingTransaction.getType());
        if (isIncome) {
            rbIncome.setChecked(true);
        } else {
            rbExpense.setChecked(true);
        }

        etTitle.setText(existingTransaction.getTitle());
        etAmount.setText(String.format(Locale.getDefault(), "%.2f", existingTransaction.getAmount()));
        etDate.setText(existingTransaction.getDate());
        etNotes.setText(existingTransaction.getNotes());

        // Parse existing date into calendar
        try {
            if (!TextUtils.isEmpty(existingTransaction.getDate())) {
                java.util.Date parsedDate = dateFormat.parse(existingTransaction.getDate());
                if (parsedDate != null) {
                    calendar.setTime(parsedDate);
                }
            }
        } catch (ParseException ignored) {
        }

        setupCategorySpinner(existingTransaction.getCategory());
    }

    private void setupCategorySpinner(String selectedCategory) {
        int arrayRes = rbIncome.isChecked() ? R.array.income_categories : R.array.expense_categories;
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                arrayRes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        if (selectedCategory != null) {
            int position = adapter.getPosition(selectedCategory);
            if (position >= 0) {
                spinnerCategory.setSelection(position);
            }
        }

        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            int newArrayRes = (checkedId == R.id.rbIncome) ? R.array.income_categories : R.array.expense_categories;
            ArrayAdapter<CharSequence> newAdapter = ArrayAdapter.createFromResource(EditTransactionActivity.this,
                    newArrayRes, android.R.layout.simple_spinner_item);
            newAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerCategory.setAdapter(newAdapter);
        });
    }

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(EditTransactionActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        calendar.set(Calendar.YEAR, selectedYear);
                        calendar.set(Calendar.MONTH, selectedMonth);
                        calendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                        updateDateField();
                    }, year, month, day);

            datePickerDialog.show();
        });
    }

    private void updateDateField() {
        etDate.setText(dateFormat.format(calendar.getTime()));
    }

    private void setupListeners() {
        btnUpdate.setOnClickListener(v -> updateTransaction());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void updateTransaction() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        String type = rbIncome.isChecked() ? "Income" : "Expense";
        String category = spinnerCategory.getSelectedItem() != null ? spinnerCategory.getSelectedItem().toString() : "";

        // Validations
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError("Amount is required");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than zero");
                etAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("Enter a valid amount");
            etAmount.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(date)) {
            etDate.setError("Date is required");
            return;
        }

        if (TextUtils.isEmpty(category)) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        TransactionModel updatedModel = new TransactionModel(transactionId, type, title, amount, category, date, notes);
        int rowsAffected = databaseHelper.updateTransaction(updatedModel);

        if (rowsAffected > 0) {
            Toast.makeText(this, "Transaction updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update transaction", Toast.LENGTH_SHORT).show();
        }
    }
}
