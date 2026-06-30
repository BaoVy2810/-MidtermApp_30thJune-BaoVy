package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.midterm.tranngocbaovy_k234111461_k234112e.models.Product;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

  public interface OnAddToCartListener {
    void onAddToCart(Product product);
  }

  private final List<Product> products = new ArrayList<>();
  private final NumberFormat currencyFormat =
      NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
  private OnAddToCartListener addToCartListener;

  public void setOnAddToCartListener(OnAddToCartListener listener) {
    this.addToCartListener = listener;
  }

  public void setProducts(List<Product> newProducts) {
    products.clear();
    products.addAll(newProducts);
    notifyDataSetChanged();
  }

  public void addProducts(List<Product> more) {
    int start = products.size();
    products.addAll(more);
    notifyItemRangeInserted(start, more.size());
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(parent.getContext())
        .inflate(R.layout.item_product, parent, false);
    return new ViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    Product p = products.get(position);
    holder.txtName.setText(p.getName());
    holder.txtPrice.setText(currencyFormat.format(p.getSalePrice()));
    if (p.getOriginalPrice() > p.getSalePrice()) {
      holder.txtOriginalPrice.setVisibility(View.VISIBLE);
      holder.txtOriginalPrice.setText(currencyFormat.format(p.getOriginalPrice()));
    } else {
      holder.txtOriginalPrice.setVisibility(View.GONE);
    }
    holder.btnAddToCart.setOnClickListener(v -> {
      if (addToCartListener != null) addToCartListener.onAddToCart(p);
    });
  }

  @Override
  public int getItemCount() {
    return products.size();
  }

  public Product getProduct(int position) {
    return products.get(position);
  }

  static class ViewHolder extends RecyclerView.ViewHolder {
    TextView txtName, txtPrice, txtOriginalPrice;
    Button btnAddToCart;

    ViewHolder(@NonNull View itemView) {
      super(itemView);
      txtName = itemView.findViewById(R.id.txtProductName);
      txtPrice = itemView.findViewById(R.id.txtSalePrice);
      txtOriginalPrice = itemView.findViewById(R.id.txtOriginalPrice);
      btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
    }
  }
}
