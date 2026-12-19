package com.example.lab17;

import java.util.List;

// 依照 API Response 的 JSON 結構設計，Gson 以欄位名稱對應
public class MyObject {
    public Result result;

    public static class Result {
        public List<Record> records;

        public static class Record {
            public String SiteName;
            public String Status;
        }
    }
}
