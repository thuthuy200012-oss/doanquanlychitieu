package com.example.quanlychitieu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.List;

public class WalletAdapter extends RecyclerView.Adapter<WalletAdapter.WalletViewHolder> {

    private final List<Wallet> wallets;
    private static final DecimalFormat formatter = new DecimalFormat("#,###");

    public WalletAdapter(List<Wallet> wallets) {
        this.wallets = wallets;
    }

    @NonNull
    @Override
    public WalletViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_wallet, parent, false);
        return new WalletViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WalletViewHolder holder, int position) {
        Wallet wallet = wallets.get(position);
        holder.txtWalletName.setText(wallet.name);
        holder.txtWalletBalance.setText(formatter.format(wallet.balance) + " VND");
    }

    @Override
    public int getItemCount() {
        return wallets.size();
    }

    static class WalletViewHolder extends RecyclerView.ViewHolder {
        TextView txtWalletName, txtWalletBalance;

        public WalletViewHolder(@NonNull View itemView) {
            super(itemView);
            txtWalletName = itemView.findViewById(R.id.txtWalletName);
            txtWalletBalance = itemView.findViewById(R.id.txtWalletBalance);
        }
    }
}
