package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.midterm.tranngocbaovy_k234111461_k234112e.models.TopProduct;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportTopProductAdapter extends RecyclerView.Adapter<ReportTopProductAdapter.ViewHolder> {

    private final List<TopProduct> items = new ArrayList<>();
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public void setItems(List<TopProduct> products) {
        items.clear();
        items.addAll(products);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_top_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TopProduct p = items.get(position);
        holder.txtRankName.setText((position + 1) + ". " + p.getProductName());
        holder.txtOld.setText(holder.itemView.getContext().getString(
                R.string.report_old_price, currencyFormat.format(p.getOldPrice())));
        holder.txtNew.setText(holder.itemView.getContext().getString(
                R.string.report_new_price, currencyFormat.format(p.getNewPrice())));
        holder.txtSaved.setText(holder.itemView.getContext().getString(
                R.string.report_saved, currencyFormat.format(p.getAmountSaved())));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtRankName, txtOld, txtNew, txtSaved;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtRankName = itemView.findViewById(R.id.txtRankName);
            txtOld = itemView.findViewById(R.id.txtOldPrice);
            txtNew = itemView.findViewById(R.id.txtNewPrice);
            txtSaved = itemView.findViewById(R.id.txtSaved);
        }
    }
}
