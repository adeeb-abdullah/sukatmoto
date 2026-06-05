package com.a.sukatmoto;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private BuildAdapter adapter;
    private TextView tvActiveBuildsCount;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvActiveBuildsCount = findViewById(R.id.active_builds_count);
        RecyclerView recyclerView = findViewById(R.id.rv_recent_builds);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BuildAdapter();
        recyclerView.setAdapter(adapter);

        // Handle item click to open details
        adapter.setOnItemClickListener(build -> {
            Intent intent = new Intent(MainActivity.this, BuildDetailActivity.class);
            intent.putExtra(BuildDetailActivity.EXTRA_BUILD_ID, build.id);
            startActivity(intent);
        });

        // Settings Button
        ImageView btnSettings = findViewById(R.id.btn_settings);
        btnSettings.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        // Link Displacement Button
        MaterialCardView btnDisplacement = findViewById(R.id.btn_displacement);
        btnDisplacement.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DisplacementActivity.class);
            startActivity(intent);
        });

        // Link Compression Button
        MaterialCardView btnCompression = findViewById(R.id.btn_compression);
        btnCompression.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DisplacementActivity.class);
            startActivity(intent);
        });

        // Link Camshaft Button
        MaterialCardView btnCamshaft = findViewById(R.id.btn_camshaft);
        btnCamshaft.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TimingActivity.class);
            startActivity(intent);
        });

        // Porting button
        MaterialCardView btnPorting = findViewById(R.id.btn_porting);
        btnPorting.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UnitConverterActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.fab_new_build).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DisplacementActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBuilds();
    }

    private void loadBuilds() {
        executorService.execute(() -> {
            List<EngineBuild> builds = AppDatabase.getInstance(this).engineBuildDao().getAll();
            runOnUiThread(() -> {
                adapter.setBuilds(builds);
                tvActiveBuildsCount.setText(String.valueOf(builds.size()));
            });
        });
    }
}
