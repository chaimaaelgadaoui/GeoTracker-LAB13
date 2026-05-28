package ma.ensa.mapapplication;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Button btnMap;
    private TextView locationLabel;
    private double latitude, longitude;
    private RequestQueue requestQueue;
    private LocationManager locationManager;
    private final String insertUrl = "http://10.0.2.2/map_project/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnMap = findViewById(R.id.btnMap);
        locationLabel = findViewById(R.id.locationLabel);
        requestQueue = Volley.newRequestQueue(this);

        btnMap.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GoogleMapActivity.class);
            startActivity(intent);
        });

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }, 1);
        } else {
            startLocationUpdates();
        }
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                60000,  // 1 minute
                10,     // 10 mètres
                new LocationListener() {
                    @Override
                    public void onLocationChanged(@NonNull Location location) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();

                        // Mise à jour statut GPS
                        TextView tvGpsStatus = findViewById(R.id.tvGpsStatus);
                        View gpsIndicator = findViewById(R.id.gpsIndicator);
                        if (tvGpsStatus != null) {
                            tvGpsStatus.setText("Position reçue ✓");
                            tvGpsStatus.setTextColor(0xFF4CAF50);
                        }
                        if (gpsIndicator != null) {
                            gpsIndicator.setAlpha(1.0f);
                        }

                        // Affichage des coordonnées
                        if (locationLabel != null) {
                            locationLabel.setText(String.format(Locale.US,
                                    "Lat: %.6f | Lng: %.6f", latitude, longitude));
                        }

                        // Envoi au serveur
                        addPosition(latitude, longitude);
                    }

                    @Override
                    public void onStatusChanged(String provider, int status, Bundle extras) {}
                    @Override
                    public void onProviderEnabled(@NonNull String provider) {}
                    @Override
                    public void onProviderDisabled(@NonNull String provider) {}
                });
    }

    private void addPosition(final double lat, final double lon) {
        StringRequest stringRequest = new StringRequest(Request.Method.POST, insertUrl,
                response -> {
                    // Affiche la vraie réponse du serveur
                    try {
                        org.json.JSONObject json = new org.json.JSONObject(response);
                        boolean success = json.getBoolean("success");
                        if (success) {
                            Toast.makeText(MainActivity.this,
                                    "📍 Position enregistrée avec succès",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            String msg = json.optString("message", "Erreur inconnue");
                            Toast.makeText(MainActivity.this,
                                    "⚠️ " + msg,
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (org.json.JSONException e) {
                        Toast.makeText(MainActivity.this,
                                "⚠️ Réponse inattendue du serveur",
                                Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    String message = error.getMessage() != null
                            ? error.getMessage() : "Erreur de connexion au serveur";
                    Toast.makeText(MainActivity.this, "Erreur: " + message,
                            Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();

                // Coordonnées
                params.put("latitude", String.valueOf(lat));
                params.put("longitude", String.valueOf(lon));

                // Date formatée
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                params.put("date", sdf.format(new Date()));

                // Identifiant unique de l'appareil
                String androidId = Settings.Secure.getString(
                        getContentResolver(),
                        Settings.Secure.ANDROID_ID);
                params.put("imei", androidId);

                return params;
            }
        };
        requestQueue.add(stringRequest);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates();
        } else {
            Toast.makeText(this,
                    "Permission GPS refusée — l'app ne peut pas fonctionner",
                    Toast.LENGTH_LONG).show();
        }
    }
}