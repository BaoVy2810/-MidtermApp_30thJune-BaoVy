package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.midterm.tranngocbaovy_k234111461_k234112e.database.DatabaseHelper;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.Product;

import java.util.List;

public class ProductListActivity extends BaseActivity {

  private DatabaseHelper dbHelper;
  private ProductAdapter adapter;
  private int offset = 0;
  private boolean isLoading = false;
  private boolean hasMore = true;
  private int userId;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    EdgeToEdge.enable(this);
    setContentView(R.layout.activity_product_list);
    setupBackButton(R.string.title_search_products);

    userId = getIntent().getIntExtra("USER_ID", -1);
    dbHelper = DatabaseHelper.getInstance(this);

    RecyclerView recyclerView = findViewById(R.id.recyclerProducts);
    EditText edtKeyword = findViewById(R.id.edtKeyword);
    EditText edtMinPrice = findViewById(R.id.edtMinPrice);
    EditText edtMaxPrice = findViewById(R.id.edtMaxPrice);
    Button btnSearch = findViewById(R.id.btnSearch);
    Button btnGoCart = findViewById(R.id.btnGoCart);

    adapter = new ProductAdapter();
    adapter.setOnAddToCartListener(product -> {
      dbHelper.addToCart(userId, product.getId());
      Toast.makeText(this, getString(R.string.toast_added_to_cart, product.getName()),
          Toast.LENGTH_SHORT).show();
    });

    LinearLayoutManager layoutManager = new LinearLayoutManager(this);
    recyclerView.setLayoutManager(layoutManager);
    recyclerView.setAdapter(adapter);

    loadNextPage();

    recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
      @Override
      public void onScrolled(RecyclerView rv, int dx, int dy) {
        if (dy <= 0) return;
        int lastVisible = layoutManager.findLastVisibleItemPosition();
        if (!isLoading && hasMore && lastVisible >= adapter.getItemCount() - 2) {
          loadNextPage();
        }
      }
    });

    btnSearch.setOnClickListener(v -> {
      String keyword = edtKeyword.getText().toString().trim();
      double minPrice = parsePrice(edtMinPrice.getText().toString(), 0);
      double maxPrice = parsePrice(edtMaxPrice.getText().toString(), Double.MAX_VALUE);
      List<Product> results = dbHelper.searchProducts(keyword, minPrice, maxPrice);
      adapter.setProducts(results);
      hasMore = false;
    });

    btnGoCart.setOnClickListener(v -> {
      Intent intent = new Intent(this, CartActivity.class);
      intent.putExtra("USER_ID", userId);
      startActivity(intent);
    });

    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
      Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
      v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
      return insets;
    });
  }

  private void loadNextPage() {
    isLoading = true;
    List<Product> page = dbHelper.getProductsPage(offset);
    if (page.isEmpty()) {
      hasMore = false;
    } else {
      if (offset == 0) {
        adapter.setProducts(page);
      } else {
        adapter.addProducts(page);
      }
      offset += page.size();
      if (page.size() < 10) hasMore = false;
    }
    isLoading = false;
  }

  private double parsePrice(String text, double defaultValue) {
    try {
      return Double.parseDouble(text.trim());
    } catch (NumberFormatException e) {
      return defaultValue;
    }
  }
}
