package com.example.unitconverterapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import java.text.DecimalFormat;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerCategory, spinnerFrom, spinnerTo;
    private EditText etInput;
    private TextView tvResult;
    private Button btnConvert;
    private ImageButton btnSwap;

    private final DecimalFormat df = new DecimalFormat("#.######");
    private final String[] categories = {"Length", "Weight", "Temperature"};
    private final HashMap<String, String[]> units = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        etInput = findViewById(R.id.etInput);
        tvResult = findViewById(R.id.tvResult);
        btnConvert = findViewById(R.id.btnConvert);
        btnSwap = findViewById(R.id.btnSwap);

        setupCategories();
        setupCategorySpinner();
        setupListeners();
    }

    private void setupCategories() {
        units.put("Length", new String[]{"Meter", "Kilometer", "Centimeter", "Millimeter", "Mile", "Yard", "Foot", "Inch"});
        units.put("Weight", new String[]{"Gram", "Kilogram", "Milligram", "Pound", "Ounce"});
        units.put("Temperature", new String[]{"Celsius", "Fahrenheit", "Kelvin"});
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                updateUnitSpinners(categories[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void updateUnitSpinners(String category) {
        String[] unitList = units.get(category);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, unitList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);
    }

    private void setupListeners() {
        btnConvert.setOnClickListener(v -> performConversion());

        btnSwap.setOnClickListener(v -> {
            int fromPos = spinnerFrom.getSelectedItemPosition();
            int toPos = spinnerTo.getSelectedItemPosition();
            spinnerFrom.setSelection(toPos);
            spinnerTo.setSelection(fromPos);
        });
    }

    private void performConversion() {
        String category = spinnerCategory.getSelectedItem().toString();
        String from = spinnerFrom.getSelectedItem().toString();
        String to = spinnerTo.getSelectedItem().toString();
        String inputStr = etInput.getText().toString().trim();

        if (TextUtils.isEmpty(inputStr)) {
            tvResult.setText("Please enter a value!");
            return;
        }

        double inputValue = Double.parseDouble(inputStr);
        double result = convert(category, from, to, inputValue);
        tvResult.setText(df.format(result) + " " + to);
    }

    private double convert(String category, String from, String to, double value) {
        switch (category) {
            case "Length":
                return convertLength(from, to, value);
            case "Weight":
                return convertWeight(from, to, value);
            case "Temperature":
                return convertTemp(from, to, value);
            default:
                return 0;
        }
    }

    private double convertLength(String from, String to, double value) {
        HashMap<String, Double> map = new HashMap<>();
        map.put("Meter", 1.0);
        map.put("Kilometer", 1000.0);
        map.put("Centimeter", 0.01);
        map.put("Millimeter", 0.001);
        map.put("Mile", 1609.34);
        map.put("Yard", 0.9144);
        map.put("Foot", 0.3048);
        map.put("Inch", 0.0254);
        return value * map.get(from) / map.get(to);
    }

    private double convertWeight(String from, String to, double value) {
        HashMap<String, Double> map = new HashMap<>();
        map.put("Gram", 1.0);
        map.put("Kilogram", 1000.0);
        map.put("Milligram", 0.001);
        map.put("Pound", 453.592);
        map.put("Ounce", 28.3495);
        return value * map.get(from) / map.get(to);
    }

    private double convertTemp(String from, String to, double value) {
        if (from.equals(to)) return value;
        double celsius;
        switch (from) {
            case "Fahrenheit":
                celsius = (value - 32) * 5 / 9;
                break;
            case "Kelvin":
                celsius = value - 273.15;
                break;
            default:
                celsius = value;
        }

        switch (to) {
            case "Fahrenheit":
                return celsius * 9 / 5 + 32;
            case "Kelvin":
                return celsius + 273.15;
            default:
                return celsius;
        }
    }
}
