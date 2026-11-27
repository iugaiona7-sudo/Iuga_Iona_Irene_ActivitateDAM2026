package com.example.vremea9;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {

private static final String API_KEY = "PUNE_AICI_API_KEY_UL_TAU";

    private EditText etOras;
    private Spinner spinnerZile;
    private Button btnCautaVremea;
    private TextView tvRezultat;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        etOras = findViewById(R.id.etOras);
        spinnerZile = findViewById(R.id.spinnerZile);
        btnCautaVremea = findViewById(R.id.btnCautaVremea);
        tvRezultat = findViewById(R.id.tvRezultat);

        String[] optiuniZile = {"1 zi", "5 zile"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, optiuniZile);
        spinnerZile.setAdapter(adapter);

        btnCautaVremea.setOnClickListener(v -> {
            String oras = etOras.getText().toString().trim();
            if (oras.isEmpty()) {
                Toast.makeText(this, "Te rog introdu un oraș!", Toast.LENGTH_SHORT).show();
                return;
            }


            String selectie = spinnerZile.getSelectedItem().toString();
            String tipPrognoza = selectie.equals("1 zi") ? "1day" : "5day";

            tvRezultat.setText("Se încarcă datele...");
            obtineVremea(oras, tipPrognoza);
        });
    }

    private void obtineVremea(String oras, String tipPrognoza) {
        executor.execute(() -> {
            try {

                String orasEncodat = URLEncoder.encode(oras, "UTF-8");
                String linkOras = "http://dataservice.accuweather.com/locations/v1/cities/search?apikey="
                        + API_KEY + "&q=" + orasEncodat;

                String raspunsOrasJSON = faceCerereHTTP(linkOras);

                JSONArray vectorOrase = new JSONArray(raspunsOrasJSON);
                if (vectorOrase.length() == 0) {
                    handler.post(() -> tvRezultat.setText("Orașul nu a fost găsit!"));
                    return;
                }

                JSONObject primulOras = vectorOrase.getJSONObject(0);
                String cheieOras = primulOras.getString("Key");
                String numeGasit = primulOras.getString("LocalizedName");


                handler.post(() -> {
                    Toast.makeText(WeatherActivity.this, "Cod oraș (" + numeGasit + "): " + cheieOras, Toast.LENGTH_SHORT).show();
                    tvRezultat.setText("Cod oraș: " + cheieOras + "\nSe preia prognoza...");
                });


                String linkVreme = "http://dataservice.accuweather.com/forecasts/v1/daily/"
                        + tipPrognoza + "/" + cheieOras + "?apikey=" + API_KEY + "&metric=true";

                String raspunsVremeJSON = faceCerereHTTP(linkVreme);

                JSONObject obiectVreme = new JSONObject(raspunsVremeJSON);
                JSONArray dailyForecasts = obiectVreme.getJSONArray("DailyForecasts");

                StringBuilder rezultatFinal = new StringBuilder();
                rezultatFinal.append("Oraș: ").append(numeGasit)
                        .append(" (Cod: ").append(cheieOras).append(")\n\n");

                // Parcurgem toate zilele returnate (1 zi sau 5 zile)
                for (int i = 0; i < dailyForecasts.length(); i++) {
                    JSONObject zi = dailyForecasts.getJSONObject(i);
                    String data = zi.getString("Date").substring(0, 10); // Luăm doar YYYY-MM-DD

                    JSONObject temperature = zi.getJSONObject("Temperature");
                    JSONObject minimum = temperature.getJSONObject("Minimum");
                    JSONObject maximum = temperature.getJSONObject("Maximum");

                    double tempMin = minimum.getDouble("Value");
                    double tempMax = maximum.getDouble("Value");
                    String unitate = minimum.getString("Unit");

                    rezultatFinal.append("Data: ").append(data).append("\n")
                            .append("  • Minima: ").append(tempMin).append(" °").append(unitate).append("\n")
                            .append("  • Maxima: ").append(tempMax).append(" °").append(unitate).append("\n\n");
                }

                // Ne întoarcem pe firul principal pentru a afișa rezultatul final
                handler.post(() -> tvRezultat.setText(rezultatFinal.toString()));

            } catch (Exception e) {
                e.printStackTrace();
                handler.post(() -> tvRezultat.setText("Eroare la preluarea datelor: " + e.getMessage()));
            }
        });
    }

    private String faceCerereHTTP(String link) throws Exception {
        URL url = new URL(link);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder builder = new StringBuilder();
        String linie;
        while ((linie = reader.readLine()) != null) {
            builder.append(linie);
        }
        reader.close();
        conn.disconnect();

        return builder.toString();
    }
}