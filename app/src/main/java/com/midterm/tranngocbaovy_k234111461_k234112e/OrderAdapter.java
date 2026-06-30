package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.midterm.tranngocbaovy_k234111461_k234112e.models.OrderInfo;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final List<OrderInfo> orders = new ArrayList<>();
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public void setOrders(List<OrderInfo> list) {
        orders.clear();
        orders.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderInfo order = orders.get(position);
        holder.txtOrderId.setText(
                holder.itemView.getContext().getString(R.string.order_id, order.getOrderId()));
        holder.txtUser.setText(order.getFullName() + " (" + order.getUsername() + ")");
        holder.txtDate.setText(order.getOrderDate());
        holder.txtAmount.setText(currencyFormat.format(order.getTotalAmount()));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtOrderId, txtUser, txtDate, txtAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtOrderId = itemView.findViewById(R.id.txtOrderId);
            txtUser = itemView.findViewById(R.id.txtOrderUser);
            txtDate = itemView.findViewById(R.id.txtOrderDate);
            txtAmount = itemView.findViewById(R.id.txtOrderAmount);
        }
    }
}
