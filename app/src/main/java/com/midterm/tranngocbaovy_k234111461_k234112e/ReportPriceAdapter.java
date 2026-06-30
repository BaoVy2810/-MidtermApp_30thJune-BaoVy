package com.midterm.tranngocbaovy_k234111461_k234112e;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.midterm.tranngocbaovy_k234111461_k234112e.models.PriceReport;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportPriceAdapter extends RecyclerView.Adapter<ReportPriceAdapter.ViewHolder> {

    private final List<PriceReport> items = new ArrayList<>();
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public void setItems(List<PriceReport> reports) {
        items.clear();
        items.addAll(reports);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_report_price, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PriceReport r = items.get(position);
        holder.txtCategory.setText(r.getCategoryName());
        holder.txtAvg.setText(holder.itemView.getContext().getString(
                R.string.report_avg, currencyFormat.format(r.getAveragePrice())));
        holder.txtLow.setText(holder.itemView.getContext().getString(
                R.string.report_low, currencyFormat.format(r.getLowestPrice())));
        holder.txtHigh.setText(holder.itemView.getContext().getString(
                R.string.report_high, currencyFormat.format(r.getHighestPrice())));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCategory, txtAvg, txtLow, txtHigh;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCategory = itemView.findViewById(R.id.txtCategoryName);
            txtAvg = itemView.findViewById(R.id.txtAvgPrice);
            txtLow = itemView.findViewById(R.id.txtLowPrice);
            txtHigh = itemView.findViewById(R.id.txtHighPrice);
        }
    }
}
