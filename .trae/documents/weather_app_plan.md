# 网络天气应用实现计划

## 调研结论

**项目现状**
- 一个全新的 Android 脚手架工程（My Application8），纯 Java，包名 `cn.edu.sicnu.cs.heyanjun.myapplication8`。
- AGP 9.4.0，`compileSdk=37`、`minSdk=29`、`targetSdk=37`，Java 11，使用版本目录，Kotlin DSL（`build.gradle.kts`）。
- `MainActivity` 仅为默认模板（"Hello World"），暂无天气相关代码。
- 当前只有一个 `MainActivity`，`activity_main.xml` 是默认约束布局。

**辅助文件夹（甯姪 = 辅助）内容**
- `citycode.json`：城市列表，约 2532 行 / 348KB，数组结构，每条字段为 `id, pid, city_code, city_name, post_code, area_code, ctime`。其中 `city_code` 非空的城市有 **2504 个**（即可查询的城市）；省级条目（如"安徽"）`city_code` 为空，不能直接查询，应过滤掉。
- `images/`：6 张天气图标 `cloud / mcloud / rain / snow / sun / thunder`。
- `甯姪.txt` 给出：天气 API `http://t.weather.itboy.net/api/weather/city/{cityCode}`；依赖（Volley 或 Retrofit + Gson）等说明。

**API 响应结构**（已实测抓取 `101030100`）
```
message, status, date, time
cityInfo: { city, citykey, parent, updateTime }
data: {
  shidu, pm25, pm10, quality, wendu, ganmao,
  forecast: [ { date, high, low, ymd, week, sunrise, sunset, aqi, fx, fl, type, notice }, ... ],   // 15 天
  yesterday: { 同 forecast 单项结构 }
}
```
接口为 **HTTP（明文）**，而 `minSdk=29`，必须开启 `usesCleartextTraffic` 才能访问。

**技术选型决策**
- 沿用现有 **Java** 脚手架（不引入 Kotlin 插件）。
- 网络用 **Volley**，JSON 解析用 **Gson**。
- **按反馈：Volley 与 Gson 依赖已配置好、可直接使用，本计划不修改任何 Gradle 构建文件**（不动 `build.gradle.kts` / `settings.gradle.kts` / `libs.versions.toml`，也不添加镜像仓库）。
- 城市列表量大（2504 条），主界面用 **RecyclerView + 搜索框过滤**。

## 涉及文件与模块

### 1. 资源文件
- 新建 `app/src/main/res/raw/citycode.json`：从 `甯姪/citycode.json` 复制（文件名小写，符合 raw 资源命名）。
- 将 `甯姪/images/` 下 6 张 PNG 复制到 `app/src/main/res/drawable/`（保持原名 `cloud.png / mcloud.png / rain.png / snow.png / sun.png / thunder.png`），供 `R.drawable.*` 引用。

### 2. 清单与字符串（运行所需，非依赖）
- `app/src/main/AndroidManifest.xml`：
  - 顶层加 `<uses-permission android:name="android.permission.INTERNET"/>`；
  - `<application>` 加 `android:usesCleartextTraffic="true"`（API 为 HTTP 明文，`minSdk=29` 默认禁止）；
  - 注册 `WeatherActivity`（`android:exported="false"`，由主界面显式启动）。
- `app/src/main/res/values/strings.xml`：将 `app_name` 改为"天气"。

### 3. 数据模型（Java，位于 `cn.edu.sicnu.cs.heyanjun.myapplication8`）
- `City.java`：对应 citycode.json 单条，字段 `id, pid, cityCode, cityName, postCode, areaCode, ctime`，用 `@SerializedName("city_code")` 等映射下划线键。
- `WeatherResponse.java`：API 响应根模型，含嵌套静态类 `CityInfo`、`WeatherData`、`Forecast`、`Yesterday`；用 `@SerializedName` 映射键名。Gson 只解析用到的字段，未声明字段自动忽略。

### 4. 布局
- `activity_main.xml`：顶部搜索 `EditText`，下方 `RecyclerView`（id `rv_city`），一个加载/空态 `TextView`。根布局使用 `ConstraintLayout`，保留 `EdgeToEdge` 窗口 insets 处理。
- `item_city.xml`：城市列表项，显示 `city_name`（右侧显示 `city_code`）。
- `activity_weather.xml`：详情页：顶部城市名 + 更新时间；中部天气图标 + 温度 + 天气类型；湿度/PM2.5/PM10/空气质量/感冒提示；下方 `RecyclerView`（`rv_forecast`）展示未来预报。
- `item_forecast.xml`：预报列表项：日期、星期、天气图标、高温/低温、风向风力。

### 5. 适配器与工具
- `CityAdapter.java`：继承 `RecyclerView.Adapter`，持有 `List<City>`，实现 `Filterable` 按 `cityName` / `cityCode` 过滤；构造接收点击回调 `OnCityClickListener`。
- `ForecastAdapter.java`：展示 `List<WeatherResponse.Forecast>`。
- `WeatherIconUtil.java`：静态方法 `int getIconResId(String type)`，把天气类型（如"晴"→sun、"多云"→cloud、"阴"→mcloud、含"雨"→rain、含"雪"→snow、含"雷"→thunder）映射到 `R.drawable.*`，未知类型默认 `cloud`。

### 6. Activity 逻辑
- `MainActivity.java`：
  1. 启动后台线程读取 `R.raw.citycode`（`resources.openRawResource` + 流式读取为字符串），用 `new Gson().fromJson(json, new TypeToken<List<City>>(){}.getType())` 解析，过滤出 `cityCode` 非空的项。
  2. 通过 `runOnUiThread`（或 `Handler`）切回主线程，填充 `CityAdapter` 并通知更新；隐藏加载提示。
  3. 搜索框 `addTextChangedListener` 调用 `adapter.getFilter().filter(...)`。
  4. 列表项点击 → `Intent` 携带 `city_code`、`city_name` 启动 `WeatherActivity`。
- `WeatherActivity.java`：
  1. 从 `Intent` 取 `city_code`、`city_name`，设置标题。
  2. 用 `Volley` 的 `RequestQueue`（`Volley.newRequestQueue(this)`）发起 `StringRequest` GET `http://t.weather.itboy.net/api/weather/city/{cityCode}`。
  3. 成功响应 → `new Gson().fromJson(response, WeatherResponse.class)` 解析，更新 UI。
  4. 失败 → Toast 提示。
  5. `RequestQueue` 在 `onStop` 取消请求。

## 实现步骤（依赖顺序）
1. 复制资源：`res/raw/citycode.json` 与 `res/drawable/` 下 6 张图。
2. 修改 `AndroidManifest.xml`（INTERNET 权限、cleartext、注册 WeatherActivity）与 `strings.xml`。
3. 编写数据模型类（City、WeatherResponse 含嵌套类）。
4. 编写工具类 `WeatherIconUtil`。
5. 编写布局文件（activity_main、item_city、activity_weather、item_forecast）。
6. 编写适配器（CityAdapter 含过滤、ForecastAdapter）。
7. 编写 `WeatherActivity`（Volley 请求 + Gson 解析 + UI 绑定）。
8. 改写 `MainActivity`（后台线程读 raw + Gson 解析 + 列表展示 + 搜索 + 跳转）。
9. 构建验证：`gradlew :app:assembleDebug`（或 Android Studio Sync），修正编译错误。

## 依赖与注意事项
- **不修改任何 Gradle 构建文件**：Volley 与 Gson 已可直接使用；如编译时仍报找不到类，说明依赖尚未实际生效，届时在 `app/build.gradle.kts` 补 `implementation("com.android.volley:volley:1.2.1")` 与 `implementation("com.google.code.gson:gson:2.13.2")` 即可（本计划默认不做）。
- HTTP 明文：API 是 `http://`，`minSdk=29` 默认禁止明文流量，必须设 `usesCleartextTraffic="true"`，否则请求失败（`CleartextHTTPTrafficNotPermitted`）。
- 线程：raw 文件读取与 Gson 解析放在子线程，UI 更新切回主线程，避免阻塞与 ANR。
- Gson 字段映射：JSON 键含下划线，Java 字段用驼峰 + `@SerializedName`，确保解析正确。
- 城市列表 2504 条，RecyclerView 复用 + 搜索过滤；过滤在 `Filter` 中做。
- Volley 回调在主线程，可直接更新 UI。
- 资源文件名必须小写、无空格；`citycode.json` 符合。
- 不改动 `.idea`、`gradle-wrapper` 等基础设施文件。

## 验证
- `gradlew :app:assembleDebug` 编译通过，无错误（确认 Volley/Gson import 均能解析）。
- 静态检查：`uses-permission INTERNET`、`usesCleartextTraffic`、`WeatherActivity` 已注册、`R.raw.citycode` 与 6 个 drawable 存在。
- 逻辑自检（代码走查）：后台线程读 raw → Gson 解析 → 主线程填列表；点击跳转传参；Volley 请求 → Gson 解析 → UI 展示；天气类型→图标映射覆盖晴/多云/阴/雨/雪/雷。
- （可选）若环境有模拟器/真机，运行验证主列表加载、搜索过滤、详情页展示并截图供实验报告；无设备时至少保证编译通过。

## 风险与处理
- **编译找不到 Volley/Gson**：按反馈依赖应已就绪；若仍失败，由用户在 `app/build.gradle.kts` 添加两行依赖后 Sync（见上），代码本身无需改动。
- **API 不可用/返回历史数据**：实测接口当前返回 2020 年的缓存数据，但结构完整，能正常解析展示；若接口完全不可达，详情页 Toast 失败提示，不崩溃。
- **Kotlin vs Java 预期不符**：若课程要求必须 Kotlin，可告知后切换（需加 Kotlin 插件与 stdlib，把模型/Activity 转 Kotlin，工作量可控）。
- **`forecast` 字段缺失**：Gson 解析后判空，UI 对 null 安全处理（`forecast==null` 则不渲染预报列表）。
