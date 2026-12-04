package com.example.onlinepermitmanagementsystem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class InspectorAdapter extends RecyclerView.Adapter<InspectorAdapter.InspectorViewHolder> {

    public interface OnInspectorClickListener {
        void onInspectorClick(Inspector inspector);
    }

    private final List<Inspector> inspectorList;
    private final List<Inspector> fullList;
    private final OnInspectorClickListener clickListener;

    public InspectorAdapter(List<Inspector> inspectorList, OnInspectorClickListener clickListener) {
        this.inspectorList = inspectorList;
        this.fullList = new ArrayList<>(inspectorList);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public InspectorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inspector_card, parent, false);
        InspectorViewHolder holder = new InspectorViewHolder(view);
        holder.itemView.setOnClickListener(v -> {
            int position = holder.getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION && clickListener != null) {
                clickListener.onInspectorClick(inspectorList.get(position));
            }
        });
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull InspectorViewHolder holder, int position) {
        Inspector inspector = inspectorList.get(position);
        holder.tvName.setText(inspector.getName());
        holder.tvRole.setText(inspector.getFeeOrRate());
        holder.imgAvatar.setImageResource(inspector.getAvatarResId());
        holder.imgBadge.setVisibility(inspector.hasVerifiedBadge() ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return inspectorList.size();
    }

    public void filter(String query) {
        inspectorList.clear();
        if (query == null || query.trim().isEmpty()) {
            inspectorList.addAll(fullList);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (Inspector item : fullList) {
                if (item.getName().toLowerCase().contains(lowerQuery) ||
                        item.getRole().toLowerCase().contains(lowerQuery) ||
                        item.getFeeOrRate().toLowerCase().contains(lowerQuery)) {
                    inspectorList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public void filterCategory(String categoryKeyword) {
        inspectorList.clear();
        if (categoryKeyword == null || categoryKeyword.equals("All")) {
            inspectorList.addAll(fullList);
        } else {
            String keyword = categoryKeyword.toLowerCase();
            for (Inspector item : fullList) {
                if (item.getRole().toLowerCase().contains(keyword) ||
                        item.getName().toLowerCase().contains(keyword)) {
                    inspectorList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class InspectorViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvRole;
        final ImageView imgAvatar;
        final ImageView imgBadge;

        InspectorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_inspector_name);
            tvRole = itemView.findViewById(R.id.tv_inspector_role);
            imgAvatar = itemView.findViewById(R.id.img_inspector_avatar);
            imgBadge = itemView.findViewById(R.id.img_verified_badge);
        }
    }
}