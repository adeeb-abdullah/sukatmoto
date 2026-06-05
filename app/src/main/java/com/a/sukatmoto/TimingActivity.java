package com.a.sukatmoto;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;

public class TimingActivity extends AppCompatActivity {

    private TextInputEditText etIntakeOpen, etIntakeClose, etExhaustOpen, etExhaustClose;
    private TextView tvLsaResult, tvOverlapResult, tvIntakeDuration, tvExhaustDuration, tvIntakeCenterline, tvExhaustCenterline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timing);

        etIntakeOpen = findViewById(R.id.et_intake_open);
        etIntakeClose = findViewById(R.id.et_intake_close);
        etExhaustOpen = findViewById(R.id.et_exhaust_open);
        etExhaustClose = findViewById(R.id.et_exhaust_close);

        tvLsaResult = findViewById(R.id.tv_lsa_result);
        tvOverlapResult = findViewById(R.id.tv_overlap_result);
        tvIntakeDuration = findViewById(R.id.tv_intake_duration);
        tvExhaustDuration = findViewById(R.id.tv_exhaust_duration);
        tvIntakeCenterline = findViewById(R.id.tv_intake_centerline);
        tvExhaustCenterline = findViewById(R.id.tv_exhaust_centerline);

        Button btnCalculate = findViewById(R.id.btn_calculate_timing);
        btnCalculate.setOnClickListener(v -> calculate());

        Button btnClear = findViewById(R.id.btn_clear);
        btnClear.setOnClickListener(v -> clearInputs());

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    private void clearInputs() {
        etIntakeOpen.setText("");
        etIntakeClose.setText("");
        etExhaustOpen.setText("");
        etExhaustClose.setText("");
    }

    private void calculate() {
        try {
            double io = etIntakeOpen.getText().toString().isEmpty() ? 0 : Double.parseDouble(etIntakeOpen.getText().toString());
            double ic = etIntakeClose.getText().toString().isEmpty() ? 0 : Double.parseDouble(etIntakeClose.getText().toString());
            double eo = etExhaustOpen.getText().toString().isEmpty() ? 0 : Double.parseDouble(etExhaustOpen.getText().toString());
            double ec = etExhaustClose.getText().toString().isEmpty() ? 0 : Double.parseDouble(etExhaustClose.getText().toString());

            double intakeDuration = io + ic + 180;
            double exhaustDuration = eo + ec + 180;

            double intakeCL = (intakeDuration / 2) - io;
            double exhaustCL = (exhaustDuration / 2) - ec;

            double lsa = (intakeCL + exhaustCL) / 2;
            double overlap = io + ec;

            tvIntakeDuration.setText(String.format(Locale.US, "%.0f°", intakeDuration));
            tvExhaustDuration.setText(String.format(Locale.US, "%.0f°", exhaustDuration));
            tvIntakeCenterline.setText(String.format(Locale.US, "%.1f° ATDC", intakeCL));
            tvExhaustCenterline.setText(String.format(Locale.US, "%.1f° BTDC", exhaustCL));
            tvLsaResult.setText(String.format(Locale.US, "%.1f °LSA", lsa));
            tvOverlapResult.setText(String.format(Locale.US, "%.1f °", overlap));

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid timing values", Toast.LENGTH_SHORT).show();
        }
    }
}