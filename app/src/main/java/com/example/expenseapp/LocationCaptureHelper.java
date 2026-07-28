package com.example.expenseapp;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/** Captures a single GPS/network position and writes it into a transaction location field. */
public final class LocationCaptureHelper {

    public static final int PERMISSION_REQUEST = 410;
    private static final long TIMEOUT_MS = 12000;

    private LocationCaptureHelper() {
    }

    public static void capture(Activity activity, EditText destination) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(activity,
                Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    PERMISSION_REQUEST);
            return;
        }

        LocationManager manager =
                (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) {
            showUnavailable(activity);
            return;
        }

        Toast.makeText(activity, R.string.getting_location, Toast.LENGTH_SHORT).show();
        Location bestLastKnown = bestLastKnown(manager);
        if (bestLastKnown != null && System.currentTimeMillis() - bestLastKnown.getTime()
                < 10 * 60 * 1000) {
            setLocation(activity, destination, bestLastKnown);
            return;
        }

        Criteria criteria = new Criteria();
        criteria.setAccuracy(Criteria.ACCURACY_FINE);
        String provider = manager.getBestProvider(criteria, true);
        if (provider == null) {
            criteria.setAccuracy(Criteria.ACCURACY_COARSE);
            provider = manager.getBestProvider(criteria, true);
        }
        if (provider == null) {
            if (bestLastKnown != null) {
                setLocation(activity, destination, bestLastKnown);
            } else {
                showUnavailable(activity);
            }
            return;
        }

        final String chosenProvider = provider;
        final Handler handler = new Handler(Looper.getMainLooper());
        android.location.LocationListener listener = new android.location.LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                manager.removeUpdates(this);
                handler.removeCallbacksAndMessages(this);
                setLocation(activity, destination, location);
            }
        };

        try {
            manager.requestSingleUpdate(chosenProvider, listener, Looper.getMainLooper());
            handler.postAtTime(() -> {
                manager.removeUpdates(listener);
                if (bestLastKnown != null) {
                    setLocation(activity, destination, bestLastKnown);
                } else {
                    showUnavailable(activity);
                }
            }, listener, SystemClock.uptimeMillis() + TIMEOUT_MS);
        } catch (SecurityException exception) {
            Toast.makeText(activity, R.string.location_permission_needed, Toast.LENGTH_SHORT).show();
        }
    }

    private static Location bestLastKnown(LocationManager manager) {
        Location best = null;
        try {
            for (String provider : manager.getProviders(true)) {
                Location candidate = manager.getLastKnownLocation(provider);
                if (candidate != null && (best == null
                        || candidate.getAccuracy() < best.getAccuracy())) {
                    best = candidate;
                }
            }
        } catch (SecurityException ignored) {
            return null;
        }
        return best;
    }

    private static void setLocation(Activity activity, EditText destination, Location location) {
        destination.setText(activity.getString(R.string.location_coordinates,
                location.getLatitude(), location.getLongitude()));
    }

    private static void showUnavailable(Activity activity) {
        Toast.makeText(activity, R.string.location_unavailable, Toast.LENGTH_LONG).show();
    }
}
