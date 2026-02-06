package com.example.safecampus;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private TextView tvHello, tvLocation;
    private Button btnReport, btnList, btnRefresh;
    private FusedLocationProviderClient fusedLocationClient;

    // ✅ Android Emulator -> PC localhost
    private static final String LOCATIONS_URL =
            "http://10.0.2.2:8888/safecampus/api/locations_list.php";

    private String user = "User";

    // Markers
    private Marker myMarker; // "You are here"
    private final ArrayList<Marker> adminMarkers = new ArrayList<>();

    // Auto refresh locations every 7 sec
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override public void run() {
            loadAdminLocations();
            handler.postDelayed(this, 7000);
        }
    };

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean fine = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                        if (fine) {
                            enableMyLocation();
                            Toast.makeText(this, "Permission granted. Tap Refresh Location.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        tvHello = findViewById(R.id.tvHello);
        tvLocation = findViewById(R.id.tvLocation);
        btnReport = findViewById(R.id.btnReport);
        btnList = findViewById(R.id.btnList);
        btnRefresh = findViewById(R.id.btnRefresh);

        user = getIntent().getStringExtra("user");
        if (user == null || user.trim().isEmpty()) user = "User";
        tvHello.setText("Hello, " + user + "!");

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) mapFragment.getMapAsync(this);

        btnRefresh.setOnClickListener(v -> refreshLocation());

        btnReport.setOnClickListener(v -> {
            Intent i = new Intent(MapActivity.this, ReportIncidentActivity.class);
            i.putExtra("user", user);
            startActivity(i);
        });

        btnList.setOnClickListener(v -> {
            Intent i = new Intent(MapActivity.this, IncidentListActivity.class);
            startActivity(i);
        });

        Button logoutBtn = findViewById(R.id.logout_btn);
        logoutBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(MapActivity.this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        Intent i = new Intent(MapActivity.this, MainActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                        finish();
                    })
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        checkPermissionOnly();

        // ✅ load admin markers once map ready
        loadAdminLocations();
    }

    private void checkPermissionOnly() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void enableMyLocation() {
        if (mMap == null) return;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }
    }

    // ✅ refresh only YOUR location marker (don’t delete admin markers)
    private void refreshLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Please allow location permission first", Toast.LENGTH_SHORT).show();
            return;
        }

        LocationRequest request = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
                .setMinUpdateIntervalMillis(1000)
                .setMaxUpdates(1)
                .build();

        fusedLocationClient.requestLocationUpdates(
                request,
                new LocationCallback() {
                    @Override
                    public void onLocationResult(@NonNull LocationResult locationResult) {
                        Location location = locationResult.getLastLocation();

                        if (location == null || mMap == null) {
                            tvLocation.setText("Your current location: (not available)");
                            return;
                        }

                        double lat = location.getLatitude();
                        double lng = location.getLongitude();
                        tvLocation.setText("Your current location: " + lat + ", " + lng);

                        LatLng me = new LatLng(lat, lng);

                        if (myMarker != null) myMarker.remove();
                        myMarker = mMap.addMarker(new MarkerOptions().position(me).title("You are here"));

                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(me, 16f));

                        fusedLocationClient.removeLocationUpdates(this);

                        // ✅ reload admin markers after refresh
                        loadAdminLocations();
                    }
                },
                Looper.getMainLooper()
        );
    }

    // ✅ Fetch admin DB locations and show markers (NO JSONException compile error)
    private void loadAdminLocations() {
        if (mMap == null) return;

        new Thread(() -> {
            try {
                URL url = new URL(LOCATIONS_URL + "?ts=" + System.currentTimeMillis());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int code = conn.getResponseCode();
                if (code != 200) throw new RuntimeException("HTTP " + code);

                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                conn.disconnect();

                JSONObject root = new JSONObject(sb.toString());
                JSONArray data = root.optJSONArray("data");
                if (data == null) data = new JSONArray();

                JSONArray finalData = data;

                runOnUiThread(() -> {
                    if (mMap == null) return;

                    // ✅ remove only admin markers (don’t clear whole map)
                    for (Marker m : adminMarkers) {
                        if (m != null) m.remove();
                    }
                    adminMarkers.clear();

                    // ✅ add markers from admin DB
                    for (int i = 0; i < finalData.length(); i++) {

                        // ✅ IMPORTANT FIX: optJSONObject (no JSONException)
                        JSONObject obj = finalData.optJSONObject(i);
                        if (obj == null) continue;

                        String name = obj.optString("name", "Location");
                        String type = obj.optString("type", "unknown");

                        // API returns strings, parse safely
                        double lat;
                        double lng;
                        try {
                            lat = Double.parseDouble(obj.optString("lat", "0"));
                            lng = Double.parseDouble(obj.optString("lng", "0"));
                        } catch (Exception ex) {
                            continue; // skip bad row
                        }

                        Marker m = mMap.addMarker(new MarkerOptions()
                                .position(new LatLng(lat, lng))
                                .title(name)
                                .snippet("Type: " + type));

                        if (m != null) adminMarkers.add(m);
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Load locations failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(refreshRunnable); // ✅ auto refresh admin markers
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(refreshRunnable);
    }
}
