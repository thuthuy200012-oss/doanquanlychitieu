package com.example.quanlychitieu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.DecimalFormat;
import java.util.List;

public class PlanAdapter extends RecyclerView.Adapter<PlanAdapter.PlanViewHolder> {

    public interface OnPlanClickListener {
        void onEdit(Plan plan);
        void onDelete(Plan plan);
    }

    private final List<Plan> plans;
    private final OnPlanClickListener listener;
    private static final DecimalFormat formatter = new DecimalFormat("#,###");

    public PlanAdapter(List<Plan> plans, OnPlanClickListener listener) {
        this.plans = plans;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_plan, parent, false);
        return new PlanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlanViewHolder holder, int position) {
        Plan plan = plans.get(position);
        holder.txtPlanName.setText(plan.getName());
        holder.txtPlanDate.setText("Hạn chót: " + plan.getEndDate());
        holder.txtSavedAmount.setText("Đã có: " + formatter.format(plan.getSavedAmount()) + "đ");
        holder.txtTargetAmount.setText("Mục tiêu: " + formatter.format(plan.getTargetAmount()) + "đ");
        
        int progress = plan.getProgress();
        holder.progressPlan.setProgress(progress);
        holder.txtProgressPercent.setText(progress + "%");

        holder.itemView.setOnClickListener(v -> listener.onEdit(plan));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onDelete(plan);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return plans.size();
    }

    static class PlanViewHolder extends RecyclerView.ViewHolder {
        TextView txtPlanName, txtPlanDate, txtSavedAmount, txtTargetAmount, txtProgressPercent;
        LinearProgressIndicator progressPlan;

        public PlanViewHolder(@NonNull View itemView) {
            super(itemView);
            txtPlanName = itemView.findViewById(R.id.txtPlanName);
            txtPlanDate = itemView.findViewById(R.id.txtPlanDate);
            txtSavedAmount = itemView.findViewById(R.id.txtSavedAmount);
            txtTargetAmount = itemView.findViewById(R.id.txtTargetAmount);
            txtProgressPercent = itemView.findViewById(R.id.txtProgressPercent);
            progressPlan = itemView.findViewById(R.id.progressPlan);
        }
    }
}
