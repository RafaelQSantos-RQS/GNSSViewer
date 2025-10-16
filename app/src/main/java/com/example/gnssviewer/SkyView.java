package com.example.gnssviewer;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.location.GnssStatus;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SkyView extends View {

    private Paint gridPaint, textPaint, satellitePaint, satelliteUsedPaint, satelliteTextPaint;
    private int gridColor = Color.GREEN;
    private int textColor = Color.WHITE;
    private GnssStatus gnssStatus;

    private static final String PREFS_NAME = "GnssViewerPrefs";
    private static final String KEY_SHOW_GPS = "showGps";
    private static final String KEY_SHOW_GLONASS = "showGlonass";
    private static final String KEY_SHOW_BEIDOU = "showBeidou";
    private static final String KEY_SHOW_GALILEO = "showGalileo";
    private static final String KEY_SHOW_NOT_USED = "showNotUsed";

    private SharedPreferences sharedPreferences;
    private boolean showGps, showGlonass, showBeidou, showGalileo, showNotUsed;

    private boolean isGpsCurrentlyVisible, isGlonassCurrentlyVisible, isBeidouCurrentlyVisible, isGalileoCurrentlyVisible;

    // Variáveis para a contagem
    private int visibleCount = 0;
    private int usedInFixCount = 0;

    public SkyView(Context context) {
        super(context);
        init(null);
    }

    public SkyView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public SkyView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    private void init(@Nullable AttributeSet attrs) {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        satellitePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        satelliteUsedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        satelliteTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        if (attrs != null) {
            TypedArray ta = getContext().obtainStyledAttributes(attrs, R.styleable.SkyView);
            gridColor = ta.getColor(R.styleable.SkyView_gridColor, Color.GREEN);
            textColor = ta.getColor(R.styleable.SkyView_textColor, Color.WHITE);
            ta.recycle();
        }

        gridPaint.setColor(gridColor);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2.0f);

        textPaint.setColor(textColor);
        textPaint.setTextSize(40.0f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        satelliteUsedPaint.setStyle(Paint.Style.FILL);

        satelliteTextPaint.setColor(Color.BLACK);
        satelliteTextPaint.setTextSize(25.0f);
        satelliteTextPaint.setTextAlign(Paint.Align.CENTER);

        sharedPreferences = getContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadSettings();

        setOnClickListener(v -> showSettingsDialog());
    }

    // --- NOVOS MÉTODOS GETTER ---
    public int getVisibleSatellitesCount() { return visibleCount; }
    public int getUsedInFixSatellitesCount() { return usedInFixCount; }
    // ----------------------------

    public boolean isGpsCurrentlyVisible() { return isGpsCurrentlyVisible; }
    public boolean isGlonassCurrentlyVisible() { return isGlonassCurrentlyVisible; }
    public boolean isBeidouCurrentlyVisible() { return isBeidouCurrentlyVisible; }
    public boolean isGalileoCurrentlyVisible() { return isGalileoCurrentlyVisible; }

    private void loadSettings() {
        showGps = sharedPreferences.getBoolean(KEY_SHOW_GPS, true);
        showGlonass = sharedPreferences.getBoolean(KEY_SHOW_GLONASS, true);
        showBeidou = sharedPreferences.getBoolean(KEY_SHOW_BEIDOU, true);
        showGalileo = sharedPreferences.getBoolean(KEY_SHOW_GALILEO, true);
        showNotUsed = sharedPreferences.getBoolean(KEY_SHOW_NOT_USED, true);
        invalidate();
    }

    private void showSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_settings, null);
        builder.setView(dialogView);
        builder.setTitle(R.string.settings_title);

        final CheckBox cbGps = dialogView.findViewById(R.id.checkbox_gps);
        final CheckBox cbGlonass = dialogView.findViewById(R.id.checkbox_glonass);
        final CheckBox cbBeidou = dialogView.findViewById(R.id.checkbox_beidou);
        final CheckBox cbGalileo = dialogView.findViewById(R.id.checkbox_galileo);
        final SwitchMaterial swShowNotUsed = dialogView.findViewById(R.id.switch_show_not_used);

        cbGps.setChecked(showGps);
        cbGlonass.setChecked(showGlonass);
        cbBeidou.setChecked(showBeidou);
        cbGalileo.setChecked(showGalileo);
        swShowNotUsed.setChecked(showNotUsed);

        builder.setPositiveButton(R.string.settings_ok, (dialog, which) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(KEY_SHOW_GPS, cbGps.isChecked());
            editor.putBoolean(KEY_SHOW_GLONASS, cbGlonass.isChecked());
            editor.putBoolean(KEY_SHOW_BEIDOU, cbBeidou.isChecked());
            editor.putBoolean(KEY_SHOW_GALILEO, cbGalileo.isChecked());
            editor.putBoolean(KEY_SHOW_NOT_USED, swShowNotUsed.isChecked());
            editor.apply();
            loadSettings();
        });

        builder.setNegativeButton(R.string.settings_cancel, (dialog, which) -> dialog.cancel());

        builder.create().show();
    }

    public void updateSatellites(GnssStatus status) {
        this.gnssStatus = status;
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int size = Math.min(getMeasuredWidth(), getMeasuredHeight());
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        float centerX = width / 2.0f;
        float centerY = height / 2.0f;
        float radius = Math.min(centerX, centerY) * 0.9f;

        drawSkyGrid(canvas, centerX, centerY, radius);

        if (gnssStatus != null) {
            drawSatellites(canvas, centerX, centerY, radius);
        } else {
            canvas.drawText("Aguardando sinal GNSS...", centerX, centerY, textPaint);
        }
    }

    private void drawSkyGrid(Canvas canvas, float centerX, float centerY, float radius) {
        canvas.drawCircle(centerX, centerY, radius, gridPaint);
        canvas.drawCircle(centerX, centerY, radius * 2 / 3, gridPaint);
        canvas.drawCircle(centerX, centerY, radius / 3, gridPaint);

        canvas.drawLine(centerX, centerY - radius, centerX, centerY + radius, gridPaint);
        canvas.drawLine(centerX - radius, centerY, centerX + radius, centerY, gridPaint);
        canvas.drawLine(centerX - (float)(radius * Math.cos(Math.toRadians(45))), centerY - (float)(radius * Math.sin(Math.toRadians(45))), centerX + (float)(radius * Math.cos(Math.toRadians(45))), centerY + (float)(radius * Math.sin(Math.toRadians(45))), gridPaint);
        canvas.drawLine(centerX - (float)(radius * Math.cos(Math.toRadians(45))), centerY + (float)(radius * Math.sin(Math.toRadians(45))), centerX + (float)(radius * Math.cos(Math.toRadians(45))), centerY - (float)(radius * Math.sin(Math.toRadians(45))), gridPaint);

        float textOffset = textPaint.getTextSize() / 2;
        canvas.drawText("N", centerX, centerY - radius - textOffset, textPaint);
        canvas.drawText("S", centerX, centerY + radius + textOffset * 2, textPaint);
        canvas.drawText("L", centerX + radius + textOffset, centerY + textOffset, textPaint);
        canvas.drawText("O", centerX - radius - textOffset, centerY + textOffset, textPaint);
    }

    private void drawSatellites(Canvas canvas, float centerX, float centerY, float radius) {
        int satelliteCount = gnssStatus.getSatelliteCount();
        // Reseta as contagens antes de recalcular
        visibleCount = 0;
        usedInFixCount = 0;

        isGpsCurrentlyVisible = false;
        isGlonassCurrentlyVisible = false;
        isBeidouCurrentlyVisible = false;
        isGalileoCurrentlyVisible = false;

        for (int i = 0; i < satelliteCount; i++) {
            boolean usedInFix = gnssStatus.usedInFix(i);
            int constellationType = gnssStatus.getConstellationType(i);

            if (!showNotUsed && !usedInFix) {
                continue;
            }

            boolean constellationVisible = false;
            switch (constellationType) {
                case GnssStatus.CONSTELLATION_GPS:
                    if (showGps) {
                        constellationVisible = true;
                        isGpsCurrentlyVisible = true;
                    }
                    break;
                case GnssStatus.CONSTELLATION_GLONASS:
                    if (showGlonass) {
                        constellationVisible = true;
                        isGlonassCurrentlyVisible = true;
                    }
                    break;
                case GnssStatus.CONSTELLATION_BEIDOU:
                    if (showBeidou) {
                        constellationVisible = true;
                        isBeidouCurrentlyVisible = true;
                    }
                    break;
                case GnssStatus.CONSTELLATION_GALILEO:
                    if (showGalileo) {
                        constellationVisible = true;
                        isGalileoCurrentlyVisible = true;
                    }
                    break;
            }

            if (!constellationVisible) {
                continue;
            }

            visibleCount++;
            if (usedInFix) {
                usedInFixCount++;
            }

            float azimuth = gnssStatus.getAzimuthDegrees(i);
            float elevation = gnssStatus.getElevationDegrees(i);
            int svid = gnssStatus.getSvid(i);

            float distanceFromCenter = radius * (1.0f - (elevation / 90.0f));
            float x = centerX + (float) (distanceFromCenter * Math.sin(Math.toRadians(azimuth)));
            float y = centerY - (float) (distanceFromCenter * Math.cos(Math.toRadians(azimuth)));
            int satColor = getConstellationColor(constellationType);

            if (usedInFix) {
                satelliteUsedPaint.setColor(satColor);
                canvas.drawCircle(x, y, 20f, satelliteUsedPaint);
            } else {
                satellitePaint.setColor(satColor);
                satellitePaint.setStyle(Paint.Style.STROKE);
                satellitePaint.setStrokeWidth(3f);
                canvas.drawCircle(x, y, 20f, satellitePaint);
            }

            canvas.drawText(String.valueOf(svid), x, y + 8, satelliteTextPaint);
        }
    }

    private int getConstellationColor(int constellationType) {
        switch (constellationType) {
            case GnssStatus.CONSTELLATION_GPS:
                return Color.rgb(0, 128, 255);
            case GnssStatus.CONSTELLATION_GLONASS:
                return Color.rgb(255, 102, 102);
            case GnssStatus.CONSTELLATION_BEIDOU:
                return Color.rgb(255, 204, 51);
            case GnssStatus.CONSTELLATION_GALILEO:
                return Color.rgb(153, 204, 0);
            default:
                return Color.GRAY;
        }
    }
}

