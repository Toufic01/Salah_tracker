package com.example.salahtracker.Fragments;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.salahtracker.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class PrayersFragment extends Fragment implements OnMapReadyCallback {

    private FusedLocationProviderClient fused;
    private ActivityResultLauncher<String[]> locPerm;
    private TextView tvCity, tvDate;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Executor bg = Executors.newSingleThreadExecutor();

    private final BroadcastReceiver gpsReceiver = new BroadcastReceiver() {
        @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
        @Override public void onReceive(Context ctx, Intent intent) {
            if (intent == null || !LocationManager.PROVIDERS_CHANGED_ACTION.equals(intent.getAction())) return;
            if (hasLocationPerm() && isLocationEnabled()) fetchCity(); // update immediately when user turns it ON
        }
    };

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    @Override
    public void onCreate(@Nullable Bundle b) {
        super.onCreate(b);
        fused = LocationServices.getFusedLocationProviderClient(requireActivity());
        locPerm = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    boolean ok = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION))
                            || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION));
                    if (ok) fetchCity();
                });
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_prayers, container, false);
        tvCity = v.findViewById(R.id.tv_city);
        tvDate = v.findViewById(R.id.tv_date);
        tvDate.setText("Today " + new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).format(new Date()));

        if (hasLocationPerm()) fetchCity();
        else locPerm.launch(new String[]{ Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION });

        return v;
    }

    @Override public void onStart() {
        super.onStart();
        requireContext().registerReceiver(gpsReceiver, new IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION));
    }
    @Override public void onStop() {
        super.onStop();
        requireContext().unregisterReceiver(gpsReceiver);
    }

    private boolean hasLocationPerm() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean isLocationEnabled() {
        LocationManager lm = (LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) return lm.isLocationEnabled();
        boolean gps = false, net = false;
        try { gps = lm.isProviderEnabled(LocationManager.GPS_PROVIDER); } catch (Exception ignored) {}
        try { net = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER); } catch (Exception ignored) {}
        return gps || net;
    }

    private void promptEnableLocationIfNeeded() {
        if (isLocationEnabled()) return; // do not show dialog if already ON
        new AlertDialog.Builder(requireContext())
                .setMessage("Location is off. Turn it on to get your area name.")
                .setCancelable(false)
                .setPositiveButton("Turn On", (d, id) ->
                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Cancel", (d, id) -> d.dismiss())
                .show();
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    private void fetchCity() {
        if (!hasLocationPerm()) return;

        // Only prompt when OFF
        if (!isLocationEnabled()) {
            promptEnableLocationIfNeeded();
            return;
        }

        fused.getLastLocation().addOnSuccessListener(loc -> {
            if (loc != null) {
                fetchSubDistrictFromNominatim(loc.getLatitude(), loc.getLongitude());
            } else {
                fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                        .addOnSuccessListener(now -> {
                            if (now != null) fetchSubDistrictFromNominatim(now.getLatitude(), now.getLongitude());
                            else tvCity.setText("Location unavailable");
                        });
            }
        });
    }

    // Nominatim with forced English results
    private void fetchSubDistrictFromNominatim(double lat, double lon) {
        bg.execute(() -> {
            String name = "Unknown";
            try {
                String urlStr =
                        "https://nominatim.openstreetmap.org/reverse"
                                + "?format=jsonv2"
                                + "&lat=" + lat
                                + "&lon=" + lon
                                + "&zoom=16"
                                + "&addressdetails=1"
                                + "&accept-language=en"; // <-- force English labels

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "SalahTracker/1.0 (support@salahtracker.example)");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);

                try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                    StringBuilder sb = new StringBuilder();
                    for (String line; (line = in.readLine()) != null;) sb.append(line);
                    JSONObject obj = new JSONObject(sb.toString());
                    JSONObject addr = obj.optJSONObject("address");

                    if (addr != null) {
                        // pick most granular available in EN
                        name = firstNonEmpty(
                                addr.optString("neighbourhood", ""),
                                addr.optString("suburb", ""),
                                addr.optString("village", ""),
                                addr.optString("town", ""),
                                addr.optString("city", ""),
                                addr.optString("county", ""),
                                addr.optString("state", "")
                        );
                        if (name.isEmpty()) name = "Unknown";
                    }
                }
            } catch (Exception ignored) {}

            String finalName = name;
            main.post(() -> tvCity.setText(finalName));
        });
    }

    private String firstNonEmpty(String... xs) {
        for (String s : xs) if (s != null && !s.trim().isEmpty()) return s.trim();
        return "";
    }

    @Override public void onMapReady(@NonNull GoogleMap googleMap) { }
}
