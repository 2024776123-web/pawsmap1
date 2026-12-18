package my.edu.uitm.pawsmap;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Alamat API server. 10.0.2.2 = "localhost laptop" bila dilihat dari dalam emulator
    private static final String REPORTS_URL =
            "http://10.0.2.2/pawsmap1/server/api/get_reports.php";

    private GoogleMap mMap;
    private FusedLocationProviderClient locationClient;
    private RequestQueue requestQueue;

    // Pelancar dialog "Allow location?" dan apa yang berlaku selepas pengguna menjawab
    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    enableMyLocation();
                } else {
                    Toast.makeText(this,
                            "Location permission is needed to show where you are",
                            Toast.LENGTH_LONG).show();
                }
            });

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

        locationClient = LocationServices.getFusedLocationProviderClient(this);
        requestQueue = Volley.newRequestQueue(this);

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Kedudukan awal sementara sebelum lokasi sebenar didapati
        LatLng uitm = new LatLng(3.0698, 101.5037);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(uitm, 14f));

        checkLocationPermission();
        loadReports();
    }

    // ---------- LOKASI SEMASA ----------

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void checkLocationPermission() {
        if (hasLocationPermission()) {
            enableMyLocation();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission")
    private void enableMyLocation() {
        if (mMap == null || !hasLocationPermission()) return;

        mMap.setMyLocationEnabled(true);   // titik biru + butang "lokasi saya"

        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        LatLng here = new LatLng(location.getLatitude(), location.getLongitude());
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(here, 15f));
                    }
                });
    }

    // ---------- MARKER DARI SERVER ----------

    private void loadReports() {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                REPORTS_URL,
                null,
                this::showReports,
                error -> Toast.makeText(this,
                        "Cannot load reports. Please check your internet connection.",
                        Toast.LENGTH_LONG).show()
        );
        requestQueue.add(request);
    }

    private void showReports(JSONArray reports) {
        mMap.clear();   // buang marker lama sebelum lukis yang baru

        for (int i = 0; i < reports.length(); i++) {
            try {
                JSONObject r = reports.getJSONObject(i);
                String category = r.getString("category");
                LatLng position = new LatLng(r.getDouble("latitude"), r.getDouble("longitude"));

                mMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(category)
                        .snippet(r.getString("description") + " - " + r.getString("username"))
                        .icon(BitmapDescriptorFactory.defaultMarker(colourFor(category))));
            } catch (JSONException e) {
                // Satu laporan rosak: langkau, teruskan dengan yang lain
            }
        }
    }

    private float colourFor(String category) {
        switch (category) {
            case "Needs Help":      return BitmapDescriptorFactory.HUE_RED;
            case "Feeding Spot":    return BitmapDescriptorFactory.HUE_ORANGE;
            case "Up for Adoption": return BitmapDescriptorFactory.HUE_GREEN;
            default:                return BitmapDescriptorFactory.HUE_AZURE;
        }
    }
}