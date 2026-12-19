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

import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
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
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.content.Intent;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Alamat API server. 10.0.2.2 = "localhost laptop" bila dilihat dari dalam emulator
    private static final String REPORTS_URL = ApiConfig.BASE_URL + "get_reports.php";

    private GoogleMap mMap;
    private FusedLocationProviderClient locationClient;
    private RequestQueue requestQueue;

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


    // Buka borang laporan; bila kembali dengan RESULT_OK, refresh peta
    private final ActivityResultLauncher<Intent> reportLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadReports(true);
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

        // Bar tajuk dengan nama app + menu About
        MaterialToolbar toolbar = findViewById(R.id.toolbar_main);
        toolbar.inflateMenu(R.menu.main_menu);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_about) {
                startActivity(new Intent(this, AboutActivity.class));
                return true;
            }
            return false;
        });

        locationClient = LocationServices.getFusedLocationProviderClient(this);
        requestQueue = Volley.newRequestQueue(this);

        // Butang refresh: muat turun semula semua laporan dari server
        FloatingActionButton fabRefresh = findViewById(R.id.fab_refresh);
        fabRefresh.setOnClickListener(v -> loadReports(true));

        // Butang "Report a stray": buka skrin borang
        ExtendedFloatingActionButton fabReport = findViewById(R.id.fab_report);
        fabReport.setOnClickListener(v ->
                reportLauncher.launch(new Intent(this, ReportActivity.class)));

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
        mMap.setInfoWindowAdapter(new ReportInfoWindowAdapter(getLayoutInflater()));

        // Kedudukan awal sementara sebelum lokasi sebenar didapati
        LatLng start = new LatLng(3.0698, 101.5037);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(start, 14f));

        checkLocationPermission();
        loadReports(false);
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

        mMap.setMyLocationEnabled(true);

        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        LatLng here = new LatLng(location.getLatitude(), location.getLongitude());
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(here, 15f));
                    }
                });
    }

    // ---------- MARKER DARI SERVER ----------

    private void loadReports(boolean showFeedback) {
        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                REPORTS_URL,
                null,
                response -> {
                    showReports(response);
                    if (showFeedback) {
                        Toast.makeText(this,
                                "Map refreshed: " + response.length() + " reports",
                                Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Snackbar.make(findViewById(R.id.main), friendlyError(error),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction("Retry", v -> loadReports(true))
                        .show()
        );
        request.setShouldCache(false);   // sentiasa ambil data terkini, bukan salinan lama
        requestQueue.add(request);
    }

    private void showReports(JSONArray reports) {
        mMap.clear();

        for (int i = 0; i < reports.length(); i++) {
            try {
                JSONObject r = reports.getJSONObject(i);
                String category = r.getString("category");
                LatLng position = new LatLng(r.getDouble("latitude"), r.getDouble("longitude"));

                Marker marker = mMap.addMarker(new MarkerOptions()
                        .position(position)
                        .title(category)
                        .icon(BitmapDescriptorFactory.defaultMarker(colourFor(category))));

                if (marker != null) {
                    marker.setTag(r);   // lekatkan data laporan pada marker untuk info window
                }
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

    // Tukar ralat teknikal kepada mesej yang pengguna faham
    private String friendlyError(VolleyError error) {
        if (error instanceof NoConnectionError) {
            return "Cannot connect to server. Please check your internet connection.";
        } else if (error instanceof TimeoutError) {
            return "Server is taking too long to respond. Please try again.";
        } else if (error instanceof ServerError) {
            return "Server error. Please try again later.";
        }
        return "Cannot load reports. Please try again.";
    }
}