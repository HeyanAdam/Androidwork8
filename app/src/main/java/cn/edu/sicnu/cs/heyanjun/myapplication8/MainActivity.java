package cn.edu.sicnu.cs.heyanjun.myapplication8;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 主界面：后台线程读取 res/raw/citycode.json，用 Gson 解析后展示城市列表，支持搜索；
 * 点击城市跳转到 {@link WeatherActivity} 查看天气详情。
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    public static final String EXTRA_CITY_CODE = "city_code";
    public static final String EXTRA_CITY_NAME = "city_name";

    private RecyclerView rvCity;
    private TextView tvHint;
    private CityAdapter cityAdapter;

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

        rvCity = findViewById(R.id.rv_city);
        tvHint = findViewById(R.id.tv_hint);
        EditText etSearch = findViewById(R.id.et_search);

        rvCity.setLayoutManager(new LinearLayoutManager(this));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (cityAdapter != null) {
                    cityAdapter.getFilter().filter(s);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadCitiesInBackground();
    }

    /** 多线程读取本地城市列表 JSON 并用 Gson 解析。 */
    private void loadCitiesInBackground() {
        new Thread(() -> {
            String json = readRaw(R.raw.citycode);
            Type type = new TypeToken<List<City>>() {
            }.getType();
            List<City> all = new Gson().fromJson(json, type);

            List<City> available = new ArrayList<>();
            if (all != null) {
                for (City city : all) {
                    if (city.getCityCode() != null && !city.getCityCode().isEmpty()) {
                        available.add(city);
                    }
                }
            }

            runOnUiThread(() -> {
                cityAdapter = new CityAdapter(available, this::onCityClick);
                rvCity.setAdapter(cityAdapter);
                tvHint.setText(available.isEmpty() ? "暂无数据" : "加载中…");
                tvHint.setVisibility(available.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }).start();
    }

    private void onCityClick(City city) {
        Intent intent = new Intent(this, WeatherActivity.class);
        intent.putExtra(EXTRA_CITY_CODE, city.getCityCode());
        intent.putExtra(EXTRA_CITY_NAME, city.getCityName());
        startActivity(intent);
    }

    /** 读取 res/raw 下的文本资源为字符串。 */
    private String readRaw(int rawId) {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(getResources().openRawResource(rawId)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        } catch (Exception e) {
            Log.e(TAG, "读取城市列表失败", e);
        }
        return builder.toString();
    }
}
