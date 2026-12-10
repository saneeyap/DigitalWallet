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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private RadioButton rbIncome;
    private EditText etTitle, etAmount, etDate, etNotes;
    private Spinner spinnerCategory;
    private Button btnSave, btnClear;

    private DatabaseHelper databaseHelper;
    private Calendar calendar;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        databaseHelper = new DatabaseHelper(this);
        calendar = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        initViews();
        setupCategorySpinner();
        setupDatePicker();
        setupListeners();

        // Set default date to today
        updateDateField();
    }

    private void initViews() {
        ImageView btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        rgType = findViewById(R.id.rgType);
        rbIncome = findViewById(R.id.rbIncome);
        etTitle = findViewById(R.id.etTitle);
        etAmount = findViewById(R.id.etAmount);
        etDate = findViewById(R.id.etDate);
        etNotes = findViewById(R.id.etNotes);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);
        btnClear = findViewById(R.id.btnClear);
    }

    private void setupCategorySpinner() {
        int arrayRes = rbIncome.isChecked() ? R.array.income_categories : R.array.expense_categories;
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                arrayRes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        rgType.setOnCheckedChangeListener((group, checkedId) -> {
            int newArrayRes = (checkedId == R.id.rbIncome) ? R.array.income_categories : R.array.expense_categories;
            ArrayAdapter<CharSequence> newAdapter = ArrayAdapter.createFromResource(AddTransactionActivity.this,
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

            DatePickerDialog datePickerDialog = new DatePickerDialog(AddTransactionActivity.this,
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
        btnSave.setOnClickListener(v -> saveTransaction());
        btnClear.setOnClickListener(v -> clearFields());
    }

    private void saveTransaction() {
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

        TransactionModel newTransaction = new TransactionModel(type, title, amount, category, date, notes);
        long result = databaseHelper.insertTransaction(newTransaction);

        if (result != -1) {
            Toast.makeText(this, "Transaction added successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add transaction", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etTitle.setText("");
        etAmount.setText("");
        etNotes.setText("");
        etTitle.setError(null);
        etAmount.setError(null);
        rbIncome.setChecked(true);
        if (spinnerCategory.getAdapter() != null && spinnerCategory.getAdapter().getCount() > 0) {
            spinnerCategory.setSelection(0);
        }
        calendar = Calendar.getInstance();
        updateDateField();
    }
}
