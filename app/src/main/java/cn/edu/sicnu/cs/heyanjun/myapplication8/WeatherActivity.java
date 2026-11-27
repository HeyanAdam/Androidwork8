package cn.edu.sicnu.cs.heyanjun.myapplication8;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;

/**
 * 天气详情界面：通过 Volley 请求天气 API，用 Gson 解析后展示。
 */
public class WeatherActivity extends AppCompatActivity {

    private static final String BASE_URL = "http://t.weather.itboy.net/api/weather/city/";

    private RequestQueue requestQueue;
    private String cityCode;

    private TextView tvCity;
    private TextView tvUpdate;
    private ImageView ivTodayIcon;
    private TextView tvTodayTemp;
    private TextView tvTodayType;
    private TextView tvShidu;
    private TextView tvPm25;
    private TextView tvPm10;
    private TextView tvQuality;
    private TextView tvGanmao;
    private RecyclerView rvForecast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weather);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cityCode = getIntent().getStringExtra(MainActivity.EXTRA_CITY_CODE);
        String cityName = getIntent().getStringExtra(MainActivity.EXTRA_CITY_NAME);

        bindViews();
        tvCity.setText(cityName == null ? "天气" : cityName);
        tvUpdate.setText("加载中…");
        rvForecast.setLayoutManager(new LinearLayoutManager(this));

        requestQueue = Volley.newRequestQueue(this);
        fetchWeather();
    }

    private void bindViews() {
        tvCity = findViewById(R.id.tv_city);
        tvUpdate = findViewById(R.id.tv_update);
        ivTodayIcon = findViewById(R.id.iv_today_icon);
        tvTodayTemp = findViewById(R.id.tv_today_temp);
        tvTodayType = findViewById(R.id.tv_today_type);
        tvShidu = findViewById(R.id.tv_shidu);
        tvPm25 = findViewById(R.id.tv_pm25);
        tvPm10 = findViewById(R.id.tv_pm10);
        tvQuality = findViewById(R.id.tv_quality);
        tvGanmao = findViewById(R.id.tv_ganmao);
        rvForecast = findViewById(R.id.rv_forecast);
    }

    private void fetchWeather() {
        String url = BASE_URL + cityCode;
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    WeatherResponse result = new Gson().fromJson(response, WeatherResponse.class);
                    bindWeather(result);
                },
                error -> {
                    tvUpdate.setText("获取天气失败");
                    Toast.makeText(WeatherActivity.this,
                            "网络请求失败" + (error.getMessage() == null ? "" : "：" + error.getMessage()),
                            Toast.LENGTH_SHORT).show();
                });
        request.setTag(this);
        requestQueue.add(request);
    }

    private void bindWeather(WeatherResponse response) {
        if (response == null || response.getData() == null) {
            tvUpdate.setText("暂无数据");
            return;
        }

        WeatherResponse.CityInfo info = response.getCityInfo();
        if (info != null) {
            if (info.getCity() != null && !info.getCity().isEmpty()) {
                tvCity.setText(info.getCity());
            }
            tvUpdate.setText("更新时间：" + nvl(info.getUpdateTime()));
        }

        WeatherResponse.WeatherData data = response.getData();
        WeatherResponse.Forecast today = (data.getForecast() != null && !data.getForecast().isEmpty())
                ? data.getForecast().get(0) : null;

        String type = today == null ? null : today.getType();
        ivTodayIcon.setImageResource(WeatherIconUtil.getIconResId(type));
        tvTodayType.setText(nvl(type));
        tvTodayTemp.setText(nvl(data.getWendu()) + "°");
        if (today != null) {
            tvTodayType.append("  " + nvl(today.getHigh()) + " / " + nvl(today.getLow()));
        }

        tvShidu.setText("湿度：" + nvl(data.getShidu()));
        tvPm25.setText("PM2.5：" + (data.getPm25() == null ? "--" : String.valueOf(data.getPm25())));
        tvPm10.setText("PM10：" + (data.getPm10() == null ? "--" : String.valueOf(data.getPm10())));
        tvQuality.setText("空气质量：" + nvl(data.getQuality()));
        tvGanmao.setText("提示：" + nvl(data.getGanmao()));

        if (data.getForecast() != null) {
            rvForecast.setAdapter(new ForecastAdapter(data.getForecast()));
        }
    }

    private static String nvl(String value) {
        return value == null ? "--" : value;
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
    }
}
