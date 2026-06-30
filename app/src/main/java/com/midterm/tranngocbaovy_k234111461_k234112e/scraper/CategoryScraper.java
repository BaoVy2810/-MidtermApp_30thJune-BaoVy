package com.midterm.tranngocbaovy_k234111461_k234112e.scraper;

import android.content.Context;

import com.midterm.tranngocbaovy_k234111461_k234112e.database.DatabaseHelper;

import org.json.JSONArray;
import org.json.JSONObject;

public class CategoryScraper {

  // API danh mục chính Tiki (parent_id=2 = các danh mục gốc trên menu)
  private static final String CATEGORY_API =
      "https://tiki.vn/api/v2/categories?parent_id=2";

  private final DatabaseHelper dbHelper;

  public interface ScrapeCallback {
    void onSuccess(int count);

    void onError(String message);
  }

  public CategoryScraper(Context context) {
    this.dbHelper = DatabaseHelper.getInstance(context);
  }

  public void scrapeAndSave(ScrapeCallback callback) {
    new Thread(() -> {
      try {
        String json = TikiApiClient.get(CATEGORY_API);
        JSONObject response = new JSONObject(json);
        JSONArray categories = response.getJSONArray("data");
        int inserted = 0;

        for (int i = 0; i < categories.length(); i++) {
          JSONObject cat = categories.getJSONObject(i);
          String name = cat.getString("name");
          int tikiId = cat.getInt("id");
          long result = dbHelper.insertCategory(name, tikiId);
          if (result != -1) inserted++;
        }

        if (callback != null) {
          callback.onSuccess(inserted);
        }
      } catch (Exception e) {
        if (callback != null) {
          callback.onError(e.getMessage());
        }
      }
    }).start();
  }
}
