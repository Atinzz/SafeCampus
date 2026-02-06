package com.example.safecampus;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ReportIncidentActivity extends AppCompatActivity {

    private Spinner spType;
    private EditText etDesc;
    private TextView tvLat, tvLng, tvTime;
    private Button btnBack, btnAttach, btnSend;
    private ImageView imgPreview;

    private FusedLocationProviderClient fusedLocationClient;

    private double lat = 0.0, lng = 0.0;
    private Uri photoUri = null;

    private IncidentDbHelper db;
    private String userName = "User";

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean fine = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                if (fine) fetchLocationOnce();
                else Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            });

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    photoUri = uri;
                    imgPreview.setImageURI(uri);
                    imgPreview.setVisibility(ImageView.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_incident);

        db = new IncidentDbHelper(this);

        String u = getIntent().getStringExtra("user");
        if (u != null && !u.trim().isEmpty()) userName = u;

        btnBack = findViewById(R.id.btnBack);
        spType = findViewById(R.id.spType);
        etDesc = findViewById(R.id.etDesc);
        tvLat = findViewById(R.id.tvLat);
        tvLng = findViewById(R.id.tvLng);
        tvTime = findViewById(R.id.tvTime);
        btnAttach = findViewById(R.id.btnAttach);
        btnSend = findViewById(R.id.btnSend);
        imgPreview = findViewById(R.id.imgPreview);

        btnBack.setOnClickListener(v -> finish());

        String[] types = {"Accident", "Crime", "Damage"};
        spType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        tvTime.setText("Time/Date: " + now);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fetchLocationOnce();
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }

        btnAttach.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        btnSend.setOnClickListener(v -> {
            String type = spType.getSelectedItem().toString();
            String desc = etDesc.getText().toString().trim();

            if (desc.isEmpty()) {
                Toast.makeText(this, "Please enter description", Toast.LENGTH_SHORT).show();
                return;
            }

            String timeText = tvTime.getText().toString().replace("Time/Date: ", "").trim();
            String photoStr = (photoUri == null) ? null : photoUri.toString();

            long rowId = db.insertIncident(type, desc, lat, lng, timeText, userName, photoStr);

            if (rowId != -1) {
                sendReportToServer(userName, type, desc, lat, lng, timeText);
                Toast.makeText(this, "Report saved (local) ✅", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save report", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchLocationOnce() {
        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
                .setMinUpdateIntervalMillis(1000)
                .setMaxUpdates(1)
                .build();

        fusedLocationClient.requestLocationUpdates(request, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location == null) return;

                lat = location.getLatitude();
                lng = location.getLongitude();

                tvLat.setText("Lat: " + lat);
                tvLng.setText("Long: " + lng);

                fusedLocationClient.removeLocationUpdates(this);
            }
        }, Looper.getMainLooper());
    }

    private void sendReportToServer(String username,
                                    String type,
                                    String description,
                                    double lat,
                                    double lng,
                                    String reportedAt) {

        new Thread(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("username", username);
                json.put("type", type);
                json.put("description", description);
                json.put("lat", lat);
                json.put("lng", lng);
                json.put("reported_at", reportedAt);

                Api.ApiResponse res = Api.postJson("reports_create.php", json);

                runOnUiThread(() -> {
                    if (res.code >= 200 && res.code < 300) {
                        Toast.makeText(this, "Sent to server ✅", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Server error " + res.code + ": " + res.body, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Cannot connect: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }
}
