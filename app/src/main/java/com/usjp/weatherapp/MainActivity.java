package com.usjp.weatherapp;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Xml;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import org.xmlpull.v1.XmlPullParser;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    EditText etCity;
    Button btnSearch;
    TextView txtCity, txtTemp, txtWeather, txtHumidity, txtPressure, txtWind;

    String API_KEY = "92718511622cc776c0fbfd56612eccca";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCity = findViewById(R.id.etCity);
        btnSearch = findViewById(R.id.btnSearch);
        txtCity = findViewById(R.id.txtCity);
        txtTemp = findViewById(R.id.txtTemp);
        txtWeather = findViewById(R.id.txtWeather);
        txtHumidity = findViewById(R.id.txtHumidity);
        txtPressure = findViewById(R.id.txtPressure);
        txtWind = findViewById(R.id.txtWind);

        btnSearch.setOnClickListener(v -> {

            String city = etCity.getText().toString().trim();

            if(!city.isEmpty()){
                getWeather(city);
            }

        });

    }

    private void getWeather(String city){

        new Thread(() -> {

            try{

                String urlString =
                        "https://api.openweathermap.org/data/2.5/weather?q="
                                + city.replace(" ", "%20")
                                + "&mode=xml&units=metric&appid="
                                + API_KEY;

                URL url = new URL(urlString);

                HttpURLConnection connection =
                        (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                connection.connect();

                int response = connection.getResponseCode();

                if (response != 200) {

                    runOnUiThread(() -> {

                        txtCity.setText("City not found");
                        txtTemp.setText("--");
                        txtWeather.setText("Invalid API Key");
                        txtHumidity.setText("--");
                        txtPressure.setText("--");
                        txtWind.setText("--");

                    });

                    return;
                }

                InputStream inputStream =
                        connection.getInputStream();

                XmlPullParser parser = Xml.newPullParser();

                parser.setFeature(
                        XmlPullParser.FEATURE_PROCESS_NAMESPACES,
                        false);

                parser.setInput(inputStream,null);

                parser.nextTag();

                String cityName="";
                String temp="";
                String humidity="";
                String pressure="";
                String weather="";
                String wind="";

                while(parser.next()!=XmlPullParser.END_DOCUMENT){

                    if(parser.getEventType()!=XmlPullParser.START_TAG)
                        continue;

                    String tag = parser.getName();

                    switch(tag){

                        case "city":
                            cityName=parser.getAttributeValue(null,"name");
                            break;

                        case "temperature":
                            temp=parser.getAttributeValue(null,"value");
                            break;

                        case "humidity":
                            humidity=parser.getAttributeValue(null,"value");
                            break;

                        case "pressure":
                            pressure=parser.getAttributeValue(null,"value");
                            break;

                        case "weather":
                            weather=parser.getAttributeValue(null,"value");
                            break;

                        case "speed":
                            wind=parser.getAttributeValue(null,"value");
                            break;
                    }

                }

                if (response != 200) {

                    runOnUiThread(() -> {

                        txtCity.setText("City not found");
                        txtTemp.setText("--");
                        txtWeather.setText("Invalid API Key");
                        txtHumidity.setText("--");
                        txtPressure.setText("--");
                        txtWind.setText("--");

                    });

                    return;
                }

                inputStream.close();
                connection.disconnect();

            }
            catch(Exception e){

                runOnUiThread(() -> {

                    txtCity.setText("Error");
                    txtTemp.setText("--");
                    txtWeather.setText(e.getMessage());
                    txtHumidity.setText("--");
                    txtPressure.setText("--");
                    txtWind.setText("--");

                });

            }

        }).start();

    }

}