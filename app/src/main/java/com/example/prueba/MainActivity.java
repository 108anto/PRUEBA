package com.example.prueba;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private EditText etEquipoA, etGolesA, etEquipoB, etGolesB;
    private Button btnGrabar;
    private TextView tvResultados;
    private DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Referencia a Firebase (nodo "Partidos")
        dbRef = FirebaseDatabase.getInstance().getReference("Partidos");

        // Vincular vistas
        etEquipoA = findViewById(R.id.etEquipoA);
        etGolesA = findViewById(R.id.etGolesA);
        etEquipoB = findViewById(R.id.etEquipoB);
        etGolesB = findViewById(R.id.etGolesB);
        btnGrabar = findViewById(R.id.btnGrabar);
        tvResultados = findViewById(R.id.tvResultados);

        // BOTÓN GUARDAR
        btnGrabar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarPartido();
            }
        });

        // LISTENER EN TIEMPO REAL
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder sb = new StringBuilder();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Partido p = ds.getValue(Partido.class);
                    if (p != null) {
                        sb.append(" ").append(p.equipoA).append(" (").append(p.golesA).append(")")
                                .append(" vs ").append(p.equipoB).append(" (").append(p.golesB).append(")\n")
                                .append("🏆 ").append(p.resultado).append("\n")
                                .append("--------------------------------------------------\n");
                    }
                }
                tvResultados.setText(sb.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void registrarPartido() {
        String nA = etEquipoA.getText().toString().trim();
        String nB = etEquipoB.getText().toString().trim();
        String gAStr = etGolesA.getText().toString().trim();
        String gBStr = etGolesB.getText().toString().trim();

        // Validación simple
        if (nA.isEmpty() || nB.isEmpty() || gAStr.isEmpty() || gBStr.isEmpty()) {
            Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int gA = Integer.parseInt(gAStr);
        int gB = Integer.parseInt(gBStr);
        String resultadoFinal;

        // Lógica de Ganador/Empate
        if (gA > gB) {
            resultadoFinal = "Ganador: " + nA;
        } else if (gB > gA) {
            resultadoFinal = "Ganador: " + nB;
        } else {
            resultadoFinal = "Empate";
        }

        // Crear objeto y subir a Firebase
        Partido p = new Partido(nA, gA, nB, gB, resultadoFinal);
        dbRef.push().setValue(p);

        // Limpiar para el siguiente ingreso
        etEquipoA.setText("");
        etEquipoB.setText("");
        etGolesA.setText("");
        etGolesB.setText("");
        Toast.makeText(this, "Grabado con éxito", Toast.LENGTH_SHORT).show();
    }
}