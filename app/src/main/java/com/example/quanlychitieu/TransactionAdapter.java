package com.example.quanlychitieu;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.List;

public class TransactionAdapter
        extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface OnTransactionClickListener {
        void onEdit(Transaction t);
        void onDelete(Transaction t);
    }

    private final List<Transaction> list;
    private final OnTransactionClickListener listener;
    private static final DecimalFormat formatter = new DecimalFormat("#,###");

    public TransactionAdapter(List<Transaction> list,
                              OnTransactionClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Transaction t = list.get(position);

        h.txtNote.setText(t.getNote().isEmpty() ? "Không có ghi chú" : t.getNote());
        h.txtDate.setText(t.getDate());

        String money = formatter.format(t.getAmount()) + " VND";

        if (t.isIncome()) {
            h.txtAmount.setText("+" + money);
            h.txtAmount.setTextColor(Color.parseColor("#4CAF50"));
            h.imgType.setImageResource(android.R.drawable.ic_input_add);
        } else {
            h.txtAmount.setText("-" + money);
            h.txtAmount.setTextColor(Color.parseColor("#F44336"));
            h.imgType.setImageResource(android.R.drawable.ic_delete);
        }

        h.itemView.setOnClickListener(v -> listener.onEdit(t));
        h.itemView.setOnLongClickListener(v -> {
            listener.onDelete(t);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNote, txtDate, txtAmount;
        ImageView imgType;

        ViewHolder(View v) {
            super(v);
            txtNote = v.findViewById(R.id.txtTransactionNote);
            txtDate = v.findViewById(R.id.txtTransactionDate);
            txtAmount = v.findViewById(R.id.txtTransactionAmount);
            imgType = v.findViewById(R.id.imgTransactionType);
        }
    }
}
