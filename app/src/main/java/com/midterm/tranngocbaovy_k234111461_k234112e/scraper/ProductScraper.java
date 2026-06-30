package com.midterm.tranngocbaovy_k234111461_k234112e.scraper;

import android.content.Context;

import com.midterm.tranngocbaovy_k234111461_k234112e.R;
import com.midterm.tranngocbaovy_k234111461_k234112e.database.DatabaseHelper;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.Category;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.Product;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class ProductScraper {

  private static final int MIN_PRODUCTS_PER_CATEGORY = 20;

  private final DatabaseHelper dbHelper;
  private final Context context;

  public interface ScrapeCallback {
    void onSuccess(int totalProducts);

    void onError(String message);
  }

  public ProductScraper(Context context) {
    this.context = context.getApplicationContext();
    this.dbHelper = DatabaseHelper.getInstance(context);
  }

  public void scrapeAllCategories(ScrapeCallback callback) {
    new Thread(() -> {
      try {
        List<Category> categories = dbHelper.getAllCategories();
        if (categories.isEmpty()) {
          if (callback != null) {
            callback.onError(context.getString(R.string.err_no_categories));
          }
          return;
        }

        int total = 0;
        for (Category category : categories) {
          total += scrapeCategory(category);
        }

        if (callback != null) {
          callback.onSuccess(total);
        }
      } catch (Exception e) {
        if (callback != null) {
          callback.onError(e.getMessage());
        }
      }
    }).start();
  }

  private int scrapeCategory(Category category) throws Exception {
    int inserted = 0;
    int page = 1;

    while (inserted < MIN_PRODUCTS_PER_CATEGORY) {
      String apiUrl = "https://tiki.vn/api/v2/products?category="
          + category.getTikiId() + "&limit=24&page=" + page;
      String json = TikiApiClient.get(apiUrl);
      JSONObject response = new JSONObject(json);
      JSONArray products = response.getJSONArray("data");

      if (products.length() == 0) break;

      for (int i = 0; i < products.length() && inserted < MIN_PRODUCTS_PER_CATEGORY; i++) {
        JSONObject p = products.getJSONObject(i);
        Product product = new Product();
        product.setCategoryId(category.getId());
        product.setName(p.getString("name"));
        product.setDescription(p.optString("primary_category_name",
            p.optString("brand_name", "")));
        product.setOriginalPrice(p.optDouble("original_price", 0));
        if (product.getOriginalPrice() == 0) {
          product.setOriginalPrice(p.optDouble("list_price", 0));
        }
        product.setSalePrice(p.optDouble("price", 0));
        product.setRating(p.optDouble("rating_average", 0));

        if (p.has("thumbnail_url")) {
          Object thumb = p.get("thumbnail_url");
          if (thumb instanceof String) {
            product.setImageUrl((String) thumb);
          } else if (thumb instanceof JSONObject) {
            product.setImageUrl(((JSONObject) thumb).optString("url", ""));
          }
        }

        dbHelper.insertProduct(product);
        inserted++;
      }
      page++;
      if (page > 5) break;
    }
    return inserted;
  }
}
