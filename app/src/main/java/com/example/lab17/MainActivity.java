package com.example.lab17;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class MainActivity extends AppCompatActivity {
    private Button btnQuery;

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

        // 與 XML 中的元件綁定
        btnQuery = findViewById(R.id.btnQuery);
        // 設定按鈕點擊事件
        btnQuery.setOnClickListener(v -> {
            // 關閉按鈕避免重複點擊
            btnQuery.setEnabled(false);
            // 發送請求
            setRequest();
        });
    }

    // 發送請求
    private void setRequest() {
        // 空氣品質指標 API
        String url = "https://api.italkutalk.com/api/air";
        // 建立 Request.Builder 物件，藉由 url() 將網址傳入，再建立 Request 物件
        Request req = new Request.Builder()
                .url(url)
                .build();

        // 建立 OkHttpClient 物件，藉由 newCall() 發送請求，並在 enqueue() 接收回傳
        new OkHttpClient().newCall(req).enqueue(new Callback() {
            // 發送成功執行此方法
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try {
                    // 使用 response.body().string() 取得 JSON 字串
                    ResponseBody body = response.body();
                    String json = (body == null) ? null : body.string();
                    // 建立 Gson 並使用其 fromJson() 方法，將 JSON 字串以 MyObject 格式輸出
                    MyObject myObject = new Gson().fromJson(json, MyObject.class);
                    if (myObject == null || myObject.result == null || myObject.result.records == null)
                        throw new IllegalStateException("資料格式錯誤");
                    // 顯示結果
                    showDialog(myObject);
                } catch (Exception e) {
                    onError(e);
                }
            }

            // 發送失敗執行此方法
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                onError(e);
            }
        });
    }

    // 顯示錯誤訊息並重新開啟按鈕
    private void onError(Exception e) {
        runOnUiThread(() -> {
            // 開啟按鈕可再次查詢
            btnQuery.setEnabled(true);
            // 顯示錯誤訊息
            Toast.makeText(MainActivity.this, "查詢失敗" + e, Toast.LENGTH_SHORT).show();
        });
    }

    // 顯示結果
    private void showDialog(MyObject myObject) {
        // 建立一個字串清單，用於存放 SiteName 與 Status 資訊
        List<String> items = new ArrayList<>();
        // 將 API 資料取出並建立字串，並存放到字串清單
        for (MyObject.Result.Record data : myObject.result.records) {
            items.add("地區：" + data.SiteName + ", 狀態：" + data.Status);
        }
        // 切換到主執行緒將畫面更新
        runOnUiThread(() -> {
            // 開啟按鈕可再次查詢
            btnQuery.setEnabled(true);
            // 建立 AlertDialog 物件並顯示字串陣列
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("臺北市空氣品質")
                    .setItems(items.toArray(new String[0]), null)
                    .show();
        });
    }
}
