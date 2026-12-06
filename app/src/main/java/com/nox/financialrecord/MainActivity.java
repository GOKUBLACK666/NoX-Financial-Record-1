
package com.nox.financialrecord;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private TextView txtBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        txtBalance = findViewById(R.id.txtBalance);

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnSpend = findViewById(R.id.btnSpend);

        btnAdd.setOnClickListener(v -> showTransactionDialog("ADD"));

        btnSpend.setOnClickListener(v -> showTransactionDialog("SPEND"));

        updateBalance();
    }

    private void updateBalance() {

        long balancePaise = databaseHelper.getBalancePaise();

        BigDecimal balance = BigDecimal.valueOf(balancePaise)
                .movePointLeft(2);

        NumberFormat formatter =
                NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

        txtBalance.setText(formatter.format(balance));
    }

    private void showTransactionDialog(String type) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(45, 20, 45, 10);

        EditText amountInput = new EditText(this);
        amountInput.setHint("Amount (₹)");
        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        EditText descriptionInput = new EditText(this);

        descriptionInput.setHint(
                type.equals("ADD")
                        ? "Money kahan se aaya?"
                        : "Money kahan gaya?"
        );

        descriptionInput.setInputType(
                InputType.TYPE_CLASS_TEXT |
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );

        layout.addView(amountInput);
        layout.addView(descriptionInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(type.equals("ADD")
                        ? "Add Money"
                        : "Spend Money")
                .setView(layout)
                .setPositiveButton("SAVE", null)
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.setOnShowListener(d -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                String amountText =
                        amountInput.getText().toString().trim();

                String description =
                        descriptionInput.getText().toString().trim();

                if (amountText.isEmpty()) {
                    amountInput.setError("Amount required");
                    return;
                }

                if (description.isEmpty()) {
                    descriptionInput.setError("Description required");
                    return;
                }

                long amountPaise;

                try {
                    BigDecimal amount =
                            new BigDecimal(amountText)
                                    .setScale(2, RoundingMode.UNNECESSARY);

                    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                        amountInput.setError("Enter a valid amount");
                        return;
                    }

                    amountPaise = amount
                            .movePointRight(2)
                            .longValueExact();

                } catch (NumberFormatException |
                         ArithmeticException e) {

                    amountInput.setError("Invalid amount");
                    return;
                }

                long result = databaseHelper.addTransaction(
                        type,
                        amountPaise,
                        description,
                        System.currentTimeMillis()
                );

                if (result != -1) {

                    updateBalance();

                    Toast.makeText(
                            this,
                            "Transaction saved successfully!",
                            Toast.LENGTH_SHORT
                    ).show();

                    dialog.dismiss();

                } else {

                    Toast.makeText(
                            this,
                            "Transaction could not be saved",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
