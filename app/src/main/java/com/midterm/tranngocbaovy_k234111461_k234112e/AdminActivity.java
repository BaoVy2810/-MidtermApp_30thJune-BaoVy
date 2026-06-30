package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.midterm.tranngocbaovy_k234111461_k234112e.database.DatabaseHelper;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.OrderInfo;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.PriceReport;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.TopProduct;

import java.util.List;

public class AdminActivity extends BaseActivity {

    private static final int PAGE_SIZE = 10;

    private DatabaseHelper dbHelper;
    private OrderAdapter orderAdapter;
    private ReportPriceAdapter priceAdapter;
    private ReportTopProductAdapter topProductAdapter;
    private TextView txtPageInfo, txtReportTitle, txtReportSubtitle, txtReportEmpty;
    private RecyclerView recyclerOrders, recyclerReport;
    private View layoutOrders, layoutReport;
    private AppCompatButton btnTabOrders, btnTabPriceReport, btnTabTopProducts;
    private int currentPage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        setupBackButton(R.string.title_admin);

        dbHelper = DatabaseHelper.getInstance(this);

        layoutOrders = findViewById(R.id.layoutOrders);
        layoutReport = findViewById(R.id.layoutReport);
        recyclerOrders = findViewById(R.id.recyclerOrders);
        recyclerReport = findViewById(R.id.recyclerReport);
        txtPageInfo = findViewById(R.id.txtPageInfo);
        txtReportTitle = findViewById(R.id.txtReportTitle);
        txtReportSubtitle = findViewById(R.id.txtReportSubtitle);
        txtReportEmpty = findViewById(R.id.txtReportEmpty);

        btnTabOrders = findViewById(R.id.btnTabOrders);
        btnTabPriceReport = findViewById(R.id.btnTabPriceReport);
        btnTabTopProducts = findViewById(R.id.btnTabTopProducts);
        Button btnPrevPage = findViewById(R.id.btnPrevPage);
        Button btnNextPage = findViewById(R.id.btnNextPage);

        orderAdapter = new OrderAdapter();
        priceAdapter = new ReportPriceAdapter();
        topProductAdapter = new ReportTopProductAdapter();

        recyclerOrders.setLayoutManager(new LinearLayoutManager(this));
        recyclerOrders.setAdapter(orderAdapter);
        recyclerReport.setLayoutManager(new LinearLayoutManager(this));

        btnTabOrders.setOnClickListener(v -> showOrdersTab());
        btnTabPriceReport.setOnClickListener(v -> showPriceReport());
        btnTabTopProducts.setOnClickListener(v -> showTopProducts());

        btnPrevPage.setOnClickListener(v -> {
            if (currentPage > 0) {
                currentPage--;
                loadOrders();
            }
        });

        btnNextPage.setOnClickListener(v -> {
            currentPage++;
            loadOrders();
        });

        showOrdersTab();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void setActiveTab(AppCompatButton active) {
        AppCompatButton[] tabs = {btnTabOrders, btnTabPriceReport, btnTabTopProducts};
        for (AppCompatButton tab : tabs) {
            if (tab == active) {
                tab.setBackgroundResource(R.drawable.bg_button_login);
                tab.setTextColor(getColor(R.color.text_on_pink));
            } else {
                tab.setBackgroundResource(R.drawable.bg_button_exit);
                tab.setTextColor(getColor(R.color.text_on_slime));
            }
        }
    }

    private void showOrdersTab() {
        setActiveTab(btnTabOrders);
        layoutOrders.setVisibility(View.VISIBLE);
        layoutReport.setVisibility(View.GONE);
        currentPage = 0;
        loadOrders();
    }

    private void loadOrders() {
        int offset = currentPage * PAGE_SIZE;
        List<OrderInfo> orders = dbHelper.getPaidOrders(PAGE_SIZE, offset);
        orderAdapter.setOrders(orders);
        txtPageInfo.setText(getString(R.string.page_info, currentPage + 1, PAGE_SIZE, offset));
    }

    private void showPriceReport() {
        setActiveTab(btnTabPriceReport);
        layoutOrders.setVisibility(View.GONE);
        layoutReport.setVisibility(View.VISIBLE);

        txtReportTitle.setText(R.string.report_title_price);
        txtReportSubtitle.setVisibility(View.GONE);

        List<PriceReport> reports = dbHelper.getPriceReportList();
        if (reports.isEmpty()) {
            recyclerReport.setVisibility(View.GONE);
            txtReportEmpty.setVisibility(View.VISIBLE);
            txtReportEmpty.setText(R.string.report_q8_empty);
        } else {
            recyclerReport.setVisibility(View.VISIBLE);
            txtReportEmpty.setVisibility(View.GONE);
            recyclerReport.setAdapter(priceAdapter);
            priceAdapter.setItems(reports);
        }
    }

    private void showTopProducts() {
        setActiveTab(btnTabTopProducts);
        layoutOrders.setVisibility(View.GONE);
        layoutReport.setVisibility(View.VISIBLE);

        txtReportTitle.setText(R.string.report_title_top);
        txtReportSubtitle.setVisibility(View.VISIBLE);
        txtReportSubtitle.setText(R.string.report_q9_subtitle);

        List<TopProduct> products = dbHelper.getTop10PotentialList();
        if (products.isEmpty()) {
            recyclerReport.setVisibility(View.GONE);
            txtReportEmpty.setVisibility(View.VISIBLE);
            txtReportEmpty.setText(R.string.report_q9_empty);
        } else {
            recyclerReport.setVisibility(View.VISIBLE);
            txtReportEmpty.setVisibility(View.GONE);
            recyclerReport.setAdapter(topProductAdapter);
            topProductAdapter.setItems(products);
        }
    }
}
