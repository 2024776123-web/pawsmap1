package my.edu.uitm.pawsmap;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.Marker;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Lukis kotak maklumat bila marker diketik
public class ReportInfoWindowAdapter implements GoogleMap.InfoWindowAdapter {

    private final View view;

    public ReportInfoWindowAdapter(LayoutInflater inflater) {
        view = inflater.inflate(R.layout.info_window, null);
    }

    // Kembalikan null = guna bingkai putih default Google (dengan anak panah ke marker)
    @Nullable
    @Override
    public View getInfoWindow(@NonNull Marker marker) {
        return null;
    }

    // Isi dalam bingkai: kategori, deskripsi, pelapor, tarikh
    @Nullable
    @Override
    public View getInfoContents(@NonNull Marker marker) {
        Object tag = marker.getTag();
        if (!(tag instanceof JSONObject)) return null;
        JSONObject report = (JSONObject) tag;

        String category = report.optString("category", "-");

        TextView tvCategory    = view.findViewById(R.id.info_category);
        TextView tvDescription = view.findViewById(R.id.info_description);
        TextView tvReporter    = view.findViewById(R.id.info_reporter);
        TextView tvDate        = view.findViewById(R.id.info_date);

        tvCategory.setText(category);
        tvCategory.setTextColor(colourFor(category));
        tvDescription.setText(report.optString("description", "-"));
        tvReporter.setText("Reported by: " + report.optString("username", "-"));
        tvDate.setText("Date: " + formatDate(report.optString("created_at", "")));

        return view;
    }

    // Warna sama dengan lencana di web listing
    private int colourFor(String category) {
        switch (category) {
            case "Needs Help":      return Color.parseColor("#D32F2F");
            case "Feeding Spot":    return Color.parseColor("#F57C00");
            case "Up for Adoption": return Color.parseColor("#388E3C");
            default:                return Color.DKGRAY;
        }
    }

    // "2026-12-17 14:08:03" -> "17 Dec 2026, 2:08 PM"
    private String formatDate(String raw) {
        SimpleDateFormat input  = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        SimpleDateFormat output = new SimpleDateFormat("d MMM yyyy, h:mm a", Locale.US);
        try {
            Date date = input.parse(raw);
            return date != null ? output.format(date) : raw;
        } catch (ParseException e) {
            return raw;
        }
    }
}