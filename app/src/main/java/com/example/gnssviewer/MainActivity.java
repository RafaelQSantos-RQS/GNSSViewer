package com.example.gnssviewer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private SkyView skyView;
    private LocationManager locationManager;
    private GnssStatus.Callback gnssStatusCallback;
    private LocationListener locationListener;

    private LinearLayout legendGps, legendGlonass, legendBeidou, legendGalileo;

    // --- NOVAS VARIÁVEIS PARA A CONTAGEM ---
    private TextView textVisibleCount, textUsedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            int bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            int left = insets.getInsets(WindowInsetsCompat.Type.systemBars()).left;
            int right = insets.getInsets(WindowInsetsCompat.Type.systemBars()).right;
            view.setPadding(left, top, right, bottom);
            return insets;
        });

        skyView = findViewById(R.id.skyView);
        legendGps = findViewById(R.id.legend_gps);
        legendGlonass = findViewById(R.id.legend_glonass);
        legendBeidou = findViewById(R.id.legend_beidou);
        legendGalileo = findViewById(R.id.legend_galileo);

        // --- PEGA A REFERÊNCIA DOS TEXTVIEWS DE CONTAGEM ---
        textVisibleCount = findViewById(R.id.text_visible_count);
        textUsedCount = findViewById(R.id.text_used_count);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        initializeGnss();
    }

    private void initializeGnss() {
        gnssStatusCallback = new GnssStatus.Callback() {
            @Override
            public void onSatelliteStatusChanged(@NonNull GnssStatus status) {
                super.onSatelliteStatusChanged(status);
                skyView.updateSatellites(status);
                updateLegendVisibility();
                // --- CHAMA O NOVO MÉTODO DE ATUALIZAÇÃO ---
                updateSatelliteCount();
            }
        };

        locationListener = location -> {};
    }

    // --- NOVO MÉTODO PARA ATUALIZAR A CONTAGEM ---
    private void updateSatelliteCount() {
        runOnUiThread(() -> {
            String visibleText = "Visíveis: " + skyView.getVisibleSatellitesCount();
            String usedText = "Em Uso: " + skyView.getUsedInFixSatellitesCount();
            textVisibleCount.setText(visibleText);
            textUsedCount.setText(usedText);
        });
    }

    private void updateLegendVisibility() {
        runOnUiThread(() -> {
            legendGps.setVisibility(skyView.isGpsCurrentlyVisible() ? View.VISIBLE : View.GONE);
            legendGlonass.setVisibility(skyView.isGlonassCurrentlyVisible() ? View.VISIBLE : View.GONE);
            legendBeidou.setVisibility(skyView.isBeidouCurrentlyVisible() ? View.VISIBLE : View.GONE);
            legendGalileo.setVisibility(skyView.isGalileoCurrentlyVisible() ? View.VISIBLE : View.GONE);
        });
    }

    private void checkAndRequestLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            promptEnableGps();
            return;
        }

        locationManager.registerGnssStatusCallback(gnssStatusCallback, null);
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 0, locationListener);
    }

    @Override
    protected void onStart() {
        super.onStart();
        checkAndRequestLocationUpdates();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (locationManager != null) {
            locationManager.unregisterGnssStatusCallback(gnssStatusCallback);
            locationManager.removeUpdates(locationListener);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permissão concedida!", Toast.LENGTH_SHORT).show();
                checkAndRequestLocationUpdates();
            } else {
                Toast.makeText(this, "Permissão negada. O app não pode funcionar sem acesso à localização.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void promptEnableGps() {
        new AlertDialog.Builder(this)
                .setMessage("O GPS está desativado. Deseja ativá-lo?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivity(intent);
                })
                .setNegativeButton("Não", (dialog, which) -> {
                    Toast.makeText(this, "O GPS é necessário para o funcionamento do app.", Toast.LENGTH_LONG).show();
                })
                .show();
    }
}

