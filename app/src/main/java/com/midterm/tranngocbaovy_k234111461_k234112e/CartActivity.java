package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.midterm.tranngocbaovy_k234111461_k234112e.database.DatabaseHelper;
import com.midterm.tranngocbaovy_k234111461_k234112e.models.CartItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartActivity extends BaseActivity implements CartAdapter.CartActionListener {

    private DatabaseHelper dbHelper;
    private CartAdapter adapter;
    private TextView txtTotal;
    private int userId;
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);
        setupBackButton(R.string.title_cart);

        userId = getIntent().getIntExtra("USER_ID", -1);
        dbHelper = DatabaseHelper.getInstance(this);

        txtTotal = findViewById(R.id.txtCartTotal);
        RecyclerView recyclerView = findViewById(R.id.recyclerCart);
        Button btnCheckout = findViewById(R.id.btnCheckout);

        adapter = new CartAdapter();
        adapter.setListener(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnCheckout.setOnClickListener(v -> checkout());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        List<CartItem> items = dbHelper.getCartItems(userId);
        adapter.setItems(items);
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        txtTotal.setText(getString(R.string.cart_total, currencyFormat.format(total)));
    }

    @Override
    public void onIncrease(CartItem item) {
        dbHelper.updateCartQuantity(item.getId(), item.getQuantity() + 1);
        loadCart();
    }

    @Override
    public void onDecrease(CartItem item) {
        dbHelper.updateCartQuantity(item.getId(), item.getQuantity() - 1);
        loadCart();
    }

    @Override
    public void onRemove(CartItem item) {
        dbHelper.removeFromCart(item.getId());
        loadCart();
    }

    private void checkout() {
        long orderId = dbHelper.checkout(userId);
        if (orderId > 0) {
            Toast.makeText(this, getString(R.string.toast_checkout_ok, orderId),
                    Toast.LENGTH_LONG).show();
            loadCart();
        } else {
            Toast.makeText(this, R.string.toast_cart_empty, Toast.LENGTH_SHORT).show();
        }
    }
}
