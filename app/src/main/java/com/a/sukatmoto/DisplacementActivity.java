package com.a.sukatmoto;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DisplacementActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT_BUILD_ID = "extra_edit_build_id";

    private TextInputEditText etBore, etStroke, etDome, etChamber, etThickness, etDeck, etRodLength, etIntakeClose;
    private TextView tvDisplacementResult, tvCrResult, tvDynamicCrResult;
    private ProgressBar crProgress;
    
    private double currentDisplacement = 0;
    private double currentStaticCR = 0;
    private double currentDynamicCR = 0;
    private int editBuildId = -1;
    private String existingName = "";
    
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_displacement);

        etBore = findViewById(R.id.et_bore);
        etStroke = findViewById(R.id.et_stroke);
        etDome = findViewById(R.id.et_dome);
        etChamber = findViewById(R.id.et_chamber);
        etThickness = findViewById(R.id.et_thickness);
        etDeck = findViewById(R.id.et_deck);
        etRodLength = findViewById(R.id.et_rod_length);
        etIntakeClose = findViewById(R.id.et_intake_close_dyn);

        tvDisplacementResult = findViewById(R.id.tv_displacement_result);
        tvCrResult = findViewById(R.id.tv_cr_result);
        tvDynamicCrResult = findViewById(R.id.tv_dynamic_cr_result);
        crProgress = findViewById(R.id.cr_progress);

        editBuildId = getIntent().getIntExtra(EXTRA_EDIT_BUILD_ID, -1);
        if (editBuildId != -1) {
            loadBuildForEdit(editBuildId);
        }

        Button btnCalculate = findViewById(R.id.btn_calculate);
        btnCalculate.setOnClickListener(v -> calculate());

        Button btnSave = findViewById(R.id.btn_save_build);
        btnSave.setOnClickListener(v -> showSaveDialog());

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    private void loadBuildForEdit(int id) {
        executorService.execute(() -> {
            EngineBuild build = AppDatabase.getInstance(this).engineBuildDao().getById(id);
            if (build != null) {
                existingName = build.name;
                runOnUiThread(() -> {
                    etBore.setText(String.valueOf(build.bore));
                    etStroke.setText(String.valueOf(build.stroke));
                    etChamber.setText(String.valueOf(build.chamber));
                    etDome.setText(String.valueOf(build.dome));
                    etThickness.setText(String.valueOf(build.thickness));
                    etDeck.setText(String.valueOf(build.deck));
                    etRodLength.setText(String.valueOf(build.rodLength));
                    etIntakeClose.setText(String.valueOf(build.intakeClose));
                    calculate(); // Trigger initial calculation
                });
            }
        });
    }

    private void calculate() {
        try {
            double bore = getDouble(etBore);
            double stroke = getDouble(etStroke);
            double dome = getDouble(etDome);
            double chamber = getDouble(etChamber);
            double thickness = getDouble(etThickness);
            double deck = getDouble(etDeck);
            double rodLength = getDouble(etRodLength);
            double intakeClose = getDouble(etIntakeClose);

            if (bore <= 0 || stroke <= 0) {
                return;
            }

            currentDisplacement = (Math.PI * Math.pow(bore / 2, 2) * stroke) / 1000.0;
            double gasketVol = (Math.PI * Math.pow(bore / 2, 2) * thickness) / 1000.0;
            double deckVol = (Math.PI * Math.pow(bore / 2, 2) * deck) / 1000.0;
            double clearanceVol = chamber + gasketVol + deckVol - dome;

            if (clearanceVol <= 0) {
                tvCrResult.setText("ERR");
                return;
            }

            currentStaticCR = (currentDisplacement + clearanceVol) / clearanceVol;

            if (rodLength > 0 && intakeClose > 0) {
                double L = stroke / 2.0;
                double R = rodLength;
                double alphaRad = Math.toRadians(intakeClose);
                double x_ic = -L * Math.cos(alphaRad) + Math.sqrt(Math.pow(R, 2) - Math.pow(L * Math.sin(alphaRad), 2));
                double x_tdc = L + R;
                double effectiveStroke = x_tdc - x_ic;
                double effectiveDisplacement = (Math.PI * Math.pow(bore / 2, 2) * effectiveStroke) / 1000.0;
                currentDynamicCR = (effectiveDisplacement + clearanceVol) / clearanceVol;
                tvDynamicCrResult.setText(String.format(Locale.US, "%.1f:1", currentDynamicCR));
            } else {
                tvDynamicCrResult.setText("---");
            }

            tvDisplacementResult.setText(String.format(Locale.US, "%.1f cc", currentDisplacement));
            tvCrResult.setText(String.format(Locale.US, "%.1f:1", currentStaticCR));
            
            int progress = (int) ((currentStaticCR - 8) / (15 - 8) * 100);
            crProgress.setProgress(Math.max(0, Math.min(100, progress)));

        } catch (NumberFormatException ignored) {}
    }

    private double getDouble(EditText editText) {
        String text = editText.getText().toString();
        return text.isEmpty() ? 0 : Double.parseDouble(text);
    }

    private void showSaveDialog() {
        if (currentDisplacement == 0) {
            Toast.makeText(this, "Please calculate first", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_save_build, null);
        EditText etBuildName = dialogView.findViewById(R.id.et_build_name);
        
        if (!existingName.isEmpty()) {
            etBuildName.setText(existingName);
        }

        new AlertDialog.Builder(this, R.style.Theme_Sukatmoto_Dialog)
                .setTitle(editBuildId == -1 ? "SAVE ENGINE BUILD" : "UPDATE ENGINE BUILD")
                .setView(dialogView)
                .setPositiveButton(editBuildId == -1 ? "COMMIT BUILD" : "UPDATE BUILD", (dialog, which) -> {
                    String name = etBuildName.getText().toString().trim();
                    if (name.isEmpty()) name = "Unnamed Build";
                    saveOrUpdateBuild(name);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void saveOrUpdateBuild(String name) {
        EngineBuild build = new EngineBuild(
                name,
                getDouble(etBore),
                getDouble(etStroke),
                getDouble(etChamber),
                getDouble(etDome),
                getDouble(etThickness),
                getDouble(etDeck),
                getDouble(etRodLength),
                0, getDouble(etIntakeClose), 0, 0,
                currentDisplacement,
                currentStaticCR,
                currentDynamicCR
        );

        executorService.execute(() -> {
            if (editBuildId == -1) {
                AppDatabase.getInstance(this).engineBuildDao().insert(build);
            } else {
                build.id = editBuildId;
                AppDatabase.getInstance(this).engineBuildDao().update(build);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, editBuildId == -1 ? "Build saved" : "Build updated", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
