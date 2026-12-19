package my.edu.uitm.pawsmap;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.NoConnectionError;
import com.android.volley.Request;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ReportActivity extends AppCompatActivity {

    private static final String PREFS = "pawsmap_prefs";
    private static final String KEY_NAME = "reporter_name";

    private TextInputLayout layoutName, layoutDescription;
    private TextInputEditText inputName, inputDescription;
    private RadioGroup groupCategory;
    private TextView textCategoryError, textLocation, textDevice;
    private Button buttonSubmit;
    private ProgressBar progress;

    private Location currentLocation;
    private String deviceInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_report);

        // Elak kandungan tertutup oleh bar sistem DAN papan kekunci (ime)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.report_root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutName        = findViewById(R.id.layout_name);
        layoutDescription = findViewById(R.id.layout_description);
        inputName         = findViewById(R.id.input_name);
        inputDescription  = findViewById(R.id.input_description);
        groupCategory     = findViewById(R.id.group_category);
        textCategoryError = findViewById(R.id.text_category_error);
        textLocation      = findViewById(R.id.text_location);
        textDevice        = findViewById(R.id.text_device);
        buttonSubmit      = findViewById(R.id.button_submit);
        progress          = findViewById(R.id.progress);

        // Maklumat peranti: diambil automatik
        deviceInfo = Build.MANUFACTURER + " " + Build.MODEL
                + " (Android " + Build.VERSION.RELEASE + ")";
        textDevice.setText(deviceInfo);

        // Isi semula nama yang pernah digunakan
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        inputName.setText(prefs.getString(KEY_NAME, ""));

        // Sorok mesej error kategori bila pengguna memilih
        groupCategory.setOnCheckedChangeListener((group, checkedId) ->
                textCategoryError.setVisibility(View.GONE));

        buttonSubmit.setEnabled(false);   // tunggu sampai lokasi didapati
        buttonSubmit.setOnClickListener(v -> submitReport());

        getLocation();
    }

    // ---------- LOKASI AUTOMATIK ----------

    @SuppressLint("MissingPermission")
    private void getLocation() {
        boolean granted =
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED
                        || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;

        if (!granted) {
            textLocation.setText("Location permission is off. Please allow location for PawsMap in Settings.");
            return;
        }

        textLocation.setText("Getting your location...");
        LocationServices.getFusedLocationProviderClient(this)
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        currentLocation = location;
                        textLocation.setText(String.format(Locale.US, "%.6f, %.6f",
                                location.getLatitude(), location.getLongitude()));
                        buttonSubmit.setEnabled(true);
                    } else {
                        textLocation.setText("Cannot get your location. Please turn on GPS and open this page again.");
                    }
                })
                .addOnFailureListener(e ->
                        textLocation.setText("Cannot get your location. Please turn on GPS and open this page again."));
    }

    // ---------- VALIDASI ----------

    private String getText(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private String selectedCategory() {
        int id = groupCategory.getCheckedRadioButtonId();
        if (id == R.id.radio_needs_help)   return "Needs Help";
        if (id == R.id.radio_feeding_spot) return "Feeding Spot";
        if (id == R.id.radio_adoption)     return "Up for Adoption";
        return "";
    }

    private boolean validate() {
        boolean ok = true;

        layoutName.setError(null);
        layoutDescription.setError(null);
        textCategoryError.setVisibility(View.GONE);

        if (TextUtils.isEmpty(getText(inputName))) {
            layoutName.setError("Please enter your name");
            ok = false;
        }
        if (selectedCategory().isEmpty()) {
            textCategoryError.setVisibility(View.VISIBLE);
            ok = false;
        }
        String description = getText(inputDescription);
        if (description.isEmpty()) {
            layoutDescription.setError("Please describe the animal");
            ok = false;
        } else if (description.length() < 5) {
            layoutDescription.setError("Please add a little more detail (at least 5 characters)");
            ok = false;
        }
        return ok;
    }

    // ---------- HANTAR KE SERVER ----------

    private void submitReport() {
        if (!validate()) return;
        if (currentLocation == null) {
            showError("Still waiting for your location. Please try again in a moment.");
            return;
        }

        final String name        = getText(inputName);
        final String category    = selectedCategory();
        final String description = getText(inputDescription);
        final String latitude    = String.valueOf(currentLocation.getLatitude());
        final String longitude   = String.valueOf(currentLocation.getLongitude());

        setLoading(true);

        StringRequest request = new StringRequest(
                Request.Method.POST,
                ApiConfig.BASE_URL + "add_report.php",
                response -> {
                    setLoading(false);
                    handleResponse(response, name);
                },
                error -> {
                    setLoading(false);
                    showError(friendlyError(error));
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", name);
                params.put("category", category);
                params.put("description", description);
                params.put("latitude", latitude);
                params.put("longitude", longitude);
                params.put("device_info", deviceInfo);
                return params;
            }
        };
        request.setShouldCache(false);
        Volley.newRequestQueue(this).add(request);
    }

    private void handleResponse(String response, String name) {
        try {
            JSONObject json = new JSONObject(response);
            if (json.optBoolean("success")) {
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                        .putString(KEY_NAME, name).apply();
                Toast.makeText(this, "Report sent. Thank you for helping! 🐾",
                        Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);   // beritahu peta: ada laporan baru
                finish();               // tutup borang, kembali ke peta
            } else {
                showError(json.optString("message", "Report was not saved. Please try again."));
            }
        } catch (JSONException e) {
            showError("Unexpected reply from server. Please try again.");
        }
    }

    private String friendlyError(VolleyError error) {
        // Server menjawab dengan ralat (contoh 400): tunjuk mesej dari add_report.php
        if (error.networkResponse != null && error.networkResponse.data != null) {
            try {
                String body = new String(error.networkResponse.data, StandardCharsets.UTF_8);
                return "Report not sent: " + new JSONObject(body).optString("message", "server error");
            } catch (JSONException ignored) { }
        }
        if (error instanceof NoConnectionError) {
            return "Cannot connect to server. Please check your internet connection and try again.";
        }
        if (error instanceof TimeoutError) {
            return "Server is taking too long to respond. Please try again.";
        }
        return "Report not sent. Please try again.";
    }

    private void showError(String message) {
        Snackbar.make(findViewById(R.id.report_root), message, Snackbar.LENGTH_LONG).show();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonSubmit.setEnabled(!loading && currentLocation != null);
        buttonSubmit.setText(loading ? "Sending..." : "Send report");
    }
}