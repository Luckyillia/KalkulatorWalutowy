package com.example.contactlistsqliteapp;
import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private Spinner fromCurrencySpinner;
    private Spinner toCurrencySpinner;
    private EditText amountInput;
    private TextView resultText;
    private Button convertButton;
    private ImageView fromCurrencyFlag;
    private ImageView toCurrencyFlag;

    private final String[] currencies = {"PLN", "EUR", "USD", "GBP"};

    private static final double EUR_TO_PLN = 4.30;
    private static final double USD_TO_PLN = 4.00;
    private static final double GBP_TO_PLN = 5.10;
    private static final double PLN_TO_PLN = 1.00;


    private static final String PREFS_NAME = "CurrencyPrefs";
    private static final String KEY_FROM_CURRENCY = "fromCurrency";
    private static final String KEY_TO_CURRENCY = "toCurrency";

    private boolean isUserInput = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fromCurrencySpinner = findViewById(R.id.fromCurrencySpinner);
        toCurrencySpinner = findViewById(R.id.toCurrencySpinner);
        amountInput = findViewById(R.id.amountInput);
        resultText = findViewById(R.id.resultText);
        convertButton = findViewById(R.id.convertButton);
        fromCurrencyFlag = findViewById(R.id.fromCurrencyFlag);
        toCurrencyFlag = findViewById(R.id.toCurrencyFlag);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        fromCurrencySpinner.setAdapter(adapter);
        toCurrencySpinner.setAdapter(adapter);

        loadSavedCurrencies();

        updateFlag(fromCurrencyFlag, fromCurrencySpinner.getSelectedItem().toString());
        updateFlag(toCurrencyFlag, toCurrencySpinner.getSelectedItem().toString());

        convertButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertCurrency();

                saveCurrencySelection();
            }
        });

        fromCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                updateFlag(fromCurrencyFlag, currencies[position]);

                if (isUserInput) {
                    convertCurrency();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        toCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                updateFlag(toCurrencyFlag, currencies[position]);

                if (isUserInput) {
                    convertCurrency();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        amountInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isUserInput && !s.toString().isEmpty()) {
                    convertCurrency();
                }
            }
        });
    }


    private void convertCurrency() {
        String amountStr = amountInput.getText().toString();

        if (amountStr.isEmpty()) {
            resultText.setText("0.00");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);

            String fromCurrency = fromCurrencySpinner.getSelectedItem().toString();
            String toCurrency = toCurrencySpinner.getSelectedItem().toString();

            if (fromCurrency.equals(toCurrency)) {
                resultText.setText(String.format("%.2f %s", amount, toCurrency));
                return;
            }

            double amountInPLN = convertToPLN(amount, fromCurrency);

            double result = convertFromPLN(amountInPLN, toCurrency);

            resultText.setText(String.format("%.2f %s", result, toCurrency));

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Nieprawidłowy format kwoty", Toast.LENGTH_SHORT).show();
        }
    }

    private double convertToPLN(double amount, String currency) {
        switch (currency) {
            case "PLN":
                return amount * PLN_TO_PLN;
            case "EUR":
                return amount * EUR_TO_PLN;
            case "USD":
                return amount * USD_TO_PLN;
            case "GBP":
                return amount * GBP_TO_PLN;
            default:
                return amount;
        }
    }

    private double convertFromPLN(double amountInPLN, String currency) {
        switch (currency) {
            case "PLN":
                return amountInPLN / PLN_TO_PLN;
            case "EUR":
                return amountInPLN / EUR_TO_PLN;
            case "USD":
                return amountInPLN / USD_TO_PLN;
            case "GBP":
                return amountInPLN / GBP_TO_PLN;
            default:
                return amountInPLN;
        }
    }

    private void saveCurrencySelection() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putInt(KEY_FROM_CURRENCY, fromCurrencySpinner.getSelectedItemPosition());
        editor.putInt(KEY_TO_CURRENCY, toCurrencySpinner.getSelectedItemPosition());
        editor.apply();
    }

    private void loadSavedCurrencies() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        int fromPosition = prefs.getInt(KEY_FROM_CURRENCY, 0);
        int toPosition = prefs.getInt(KEY_TO_CURRENCY, 1);

        isUserInput = false;
        fromCurrencySpinner.setSelection(fromPosition);
        toCurrencySpinner.setSelection(toPosition);
        isUserInput = true;
    }

    private void updateFlag(ImageView flagView, String currency) {
        int flagResource;

        switch (currency) {
            case "PLN":
                flagResource = R.drawable.flag_pl;
                break;
            case "EUR":
                flagResource = R.drawable.flag_eu;
                break;
            case "USD":
                flagResource = R.drawable.flag_us;
                break;
            case "GBP":
                flagResource = R.drawable.flag_gb;
                break;
            default:
                flagResource = R.drawable.flag_pl;
        }

        flagView.setImageResource(flagResource);
    }
}