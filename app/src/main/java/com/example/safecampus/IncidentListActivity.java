package com.example.safecampus;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class IncidentListActivity extends AppCompatActivity {

    private IncidentDbHelper db;
    private IncidentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incident_list);

        db = new IncidentDbHelper(this);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvIncidents);
        rv.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<Incident> list = db.getAllIncidentsNewestFirst();
        adapter = new IncidentAdapter(list);
        rv.setAdapter(adapter);

        if (list.isEmpty()) {
            Toast.makeText(this, "No incidents yet. Please report one.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.setData(db.getAllIncidentsNewestFirst());
    }
}
