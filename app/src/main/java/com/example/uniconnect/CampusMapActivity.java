package com.example.uniconnect;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class CampusMapActivity extends AppCompatActivity {

    private TextView tvActiveBuilding;
    private double currentLat = 31.5204;
    private double currentLng = 74.3587;
    private String selectedBuildingName = "Main Academic Block";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus_map);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvActiveBuilding = findViewById(R.id.tvActiveBuilding);

        findViewById(R.id.btnMainAcademic).setOnClickListener(v -> selectBuilding("Main Academic Block (CS & AI)", 31.5204, 74.3587));
        findViewById(R.id.btnCentralLibrary).setOnClickListener(v -> selectBuilding("Central Library", 31.5218, 74.3592));
        findViewById(R.id.btnStudentHostel).setOnClickListener(v -> selectBuilding("Student Hostels", 31.5190, 74.3570));
        findViewById(R.id.btnSportsComplex).setOnClickListener(v -> selectBuilding("Sports Complex", 31.5225, 74.3601));

        findViewById(R.id.btnOpenExternalMap).setOnClickListener(v -> openGoogleMapsIntent());

        selectBuilding("Main Academic Block", 31.5204, 74.3587);
    }

    private void selectBuilding(String name, double lat, double lng) {
        selectedBuildingName = name;
        currentLat = lat;
        currentLng = lng;
        tvActiveBuilding.setText("Selected: " + name + " (" + lat + ", " + lng + ")");
    }

    private void openGoogleMapsIntent() {
        String uriString = "geo:" + currentLat + "," + currentLng + "?q=" + Uri.encode(selectedBuildingName);
        Uri gmmIntentUri = Uri.parse(uriString);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Intent genericIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=" + currentLat + "," + currentLng));
            startActivity(genericIntent);
        }
    }
}
