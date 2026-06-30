package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.midterm.tranngocbaovy_k234111461_k234112e.database.DatabaseHelper;
import com.midterm.tranngocbaovy_k234111461_k234112e.scraper.CategoryScraper;
import com.midterm.tranngocbaovy_k234111461_k234112e.scraper.ProductScraper;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView txtDbStatus;
    private TextView txtHomeSubtitle;
    private ProgressBar progressSync;
    private LinearLayout layoutAdminSection;
    private LinearLayout layoutCustomerSection;
    private int userId;
    private boolean isAdmin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        dbHelper = DatabaseHelper.getInstance(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        String username = getIntent().getStringExtra("USERNAME");
        String role = getIntent().getStringExtra("ROLE");
        isAdmin = "admin".equalsIgnoreCase(role);

        TextView txtWelcome = findViewById(R.id.txtWelcome);
        txtHomeSubtitle = findViewById(R.id.txtHomeSubtitle);
        txtDbStatus = findViewById(R.id.txtDbStatus);
        progressSync = findViewById(R.id.progressSync);
        layoutAdminSection = findViewById(R.id.layoutAdminSection);
        layoutCustomerSection = findViewById(R.id.layoutCustomerSection);

        Button btnSyncCategories = findViewById(R.id.btnSyncCategories);
        Button btnSyncProducts = findViewById(R.id.btnSyncProducts);
        Button btnViewProducts = findViewById(R.id.btnViewProducts);
        Button btnCart = findViewById(R.id.btnCart);
        Button btnAdmin = findViewById(R.id.btnAdmin);
        Button btnLogout = findViewById(R.id.btnLogout);

        setupRoleUi(username, role);

        updateDbStatus();

        btnSyncCategories.setOnClickListener(v -> syncCategories());
        btnSyncProducts.setOnClickListener(v -> syncProducts());
        btnViewProducts.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProductListActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
        btnCart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CartActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });
        btnAdmin.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AdminActivity.class)));

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setupRoleUi(String username, String role) {
        TextView txtWelcome = findViewById(R.id.txtWelcome);
        String displayRole = isAdmin
                ? getString(R.string.role_admin)
                : getString(R.string.role_customer);

        if (username != null) {
            txtWelcome.setText(getString(R.string.welcome_user, username, displayRole));
        }

        if (isAdmin) {
            txtHomeSubtitle.setText(R.string.subtitle_admin_home);
            layoutAdminSection.setVisibility(View.VISIBLE);
            layoutCustomerSection.setVisibility(View.GONE);
        } else {
            txtHomeSubtitle.setText(R.string.subtitle_customer_home);
            layoutAdminSection.setVisibility(View.GONE);
            layoutCustomerSection.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDbStatus();
    }

    private void updateDbStatus() {
        int catCount = dbHelper.getCategoryCount();
        int prodCount = dbHelper.getProductCount();
        txtDbStatus.setText(getString(R.string.db_status, catCount, prodCount));
    }

    private void syncCategories() {
        progressSync.setVisibility(View.VISIBLE);
        CategoryScraper scraper = new CategoryScraper(this);
        scraper.scrapeAndSave(new CategoryScraper.ScrapeCallback() {
            @Override
            public void onSuccess(int count) {
                runOnUiThread(() -> {
                    progressSync.setVisibility(View.GONE);
                    updateDbStatus();
                    Toast.makeText(MainActivity.this,
                            getString(R.string.toast_sync_categories_ok, count),
                            Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    progressSync.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this,
                            getString(R.string.toast_sync_categories_err, message),
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void syncProducts() {
        if (dbHelper.getCategoryCount() == 0) {
            Toast.makeText(this, R.string.toast_sync_categories_first, Toast.LENGTH_SHORT).show();
            return;
        }
        progressSync.setVisibility(View.VISIBLE);
        ProductScraper scraper = new ProductScraper(this);
        scraper.scrapeAllCategories(new ProductScraper.ScrapeCallback() {
            @Override
            public void onSuccess(int totalProducts) {
                runOnUiThread(() -> {
                    progressSync.setVisibility(View.GONE);
                    updateDbStatus();
                    Toast.makeText(MainActivity.this,
                            getString(R.string.toast_sync_products_ok, totalProducts),
                            Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    progressSync.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this,
                            getString(R.string.toast_sync_products_err, message),
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
