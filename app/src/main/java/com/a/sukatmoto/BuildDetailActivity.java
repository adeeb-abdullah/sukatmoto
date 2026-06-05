package com.a.sukatmoto;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BuildDetailActivity extends AppCompatActivity {

    public static final String EXTRA_BUILD_ID = "extra_build_id";
    
    private TextView tvName, tvDisplacement, tvStaticCR, tvDynamicCR, tvBore, tvStroke;
    private EngineBuild currentBuild;
    private int buildId;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_build_detail);

        tvName = findViewById(R.id.tv_detail_name);
        tvDisplacement = findViewById(R.id.tv_detail_displacement);
        tvStaticCR = findViewById(R.id.tv_detail_static_cr);
        tvDynamicCR = findViewById(R.id.tv_detail_dynamic_cr);
        tvBore = findViewById(R.id.tv_detail_bore);
        tvStroke = findViewById(R.id.tv_detail_stroke);

        buildId = getIntent().getIntExtra(EXTRA_BUILD_ID, -1);
        if (buildId == -1) {
            finish();
            return;
        }

        findViewById(R.id.btn_delete_build).setOnClickListener(v -> showDeleteConfirmation());
        findViewById(R.id.btn_edit_build).setOnClickListener(v -> {
            Intent intent = new Intent(BuildDetailActivity.this, DisplacementActivity.class);
            intent.putExtra(DisplacementActivity.EXTRA_EDIT_BUILD_ID, buildId);
            startActivity(intent);
        });

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBuild(buildId);
    }

    private void loadBuild(int id) {
        executorService.execute(() -> {
            currentBuild = AppDatabase.getInstance(this).engineBuildDao().getById(id);
            if (currentBuild != null) {
                runOnUiThread(() -> populateDetails());
            }
        });
    }

    private void populateDetails() {
        tvName.setText(currentBuild.name);
        tvDisplacement.setText(String.format(Locale.US, "%.1f CC", currentBuild.displacement));
        tvStaticCR.setText(String.format(Locale.US, "%.1f : 1", currentBuild.staticCR));
        tvDynamicCR.setText(currentBuild.dynamicCR > 0 ? String.format(Locale.US, "%.1f : 1", currentBuild.dynamicCR) : "---");
        tvBore.setText(String.format(Locale.US, "%.2f mm", currentBuild.bore));
        tvStroke.setText(String.format(Locale.US, "%.2f mm", currentBuild.stroke));
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this, R.style.Theme_Sukatmoto_Dialog)
                .setTitle("DELETE BUILD")
                .setMessage("Are you sure you want to delete this configuration?")
                .setPositiveButton("DELETE", (dialog, which) -> deleteBuild())
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void deleteBuild() {
        executorService.execute(() -> {
            AppDatabase.getInstance(this).engineBuildDao().delete(currentBuild);
            runOnUiThread(() -> {
                Toast.makeText(this, "Build deleted", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
