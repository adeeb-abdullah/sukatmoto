package com.a.sukatmoto;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.Locale;

public class UnitConverterActivity extends AppCompatActivity {

    private EditText etFrom;
    private TextView tvToValue, tvFromUnit, tvToUnit;
    private boolean isLinear = true; // True for MM/CM, False for CC/L

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_converter);

        etFrom = findViewById(R.id.et_from);
        tvToValue = findViewById(R.id.tv_to_value);
        tvFromUnit = findViewById(R.id.tv_from_unit);
        tvToUnit = findViewById(R.id.tv_to_unit);

        MaterialButtonToggleGroup toggleGroup = findViewById(R.id.toggle_group);
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_linear) {
                    isLinear = true;
                    tvFromUnit.setText("MM");
                    tvToUnit.setText("CM");
                } else if (checkedId == R.id.btn_volume) {
                    isLinear = false;
                    tvFromUnit.setText("CC");
                    tvToUnit.setText("L");
                }
                convert();
            }
        });

        etFrom.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                convert();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.btn_swap).setOnClickListener(v -> {
            String temp = tvFromUnit.getText().toString();
            tvFromUnit.setText(tvToUnit.getText());
            tvToUnit.setText(temp);
            convert();
        });

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    private void convert() {
        String input = etFrom.getText().toString();
        if (input.isEmpty()) {
            tvToValue.setText("0.00");
            return;
        }

        try {
            double value = Double.parseDouble(input);
            double result = 0;
            String from = tvFromUnit.getText().toString();

            if (isLinear) {
                if (from.equals("MM")) {
                    result = value / 10.0;
                } else {
                    result = value * 10.0;
                }
            } else {
                if (from.equals("CC")) {
                    result = value / 1000.0;
                } else {
                    result = value * 1000.0;
                }
            }

            tvToValue.setText(String.format(Locale.US, "%.2f", result));
        } catch (NumberFormatException e) {
            tvToValue.setText("Error");
        }
    }
}