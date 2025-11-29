package com.mailfinder;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.mailfinder.data.EmailFilter;
import com.mailfinder.databinding.FilterItemBinding;
import java.util.List;

public class FilterAdapter extends RecyclerView.Adapter<FilterAdapter.FilterViewHolder> {

    private List<EmailFilter> filters;
    private final OnFilterInteractionListener listener;

    public interface OnFilterInteractionListener {
        void onEditFilter(EmailFilter filter);
        void onDeleteFilter(EmailFilter filter);
    }

    public FilterAdapter(List<EmailFilter> filters, OnFilterInteractionListener listener) {
        this.filters = filters;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FilterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        FilterItemBinding binding = FilterItemBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new FilterViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FilterViewHolder holder, int position) {
        EmailFilter currentFilter = filters.get(position);
        holder.bind(currentFilter, listener);
    }

    @Override
    public int getItemCount() {
        return filters.size();
    }

    public void updateFilters(List<EmailFilter> newFilters) {
        this.filters = newFilters;
        notifyDataSetChanged();
    }

    public static class FilterViewHolder extends RecyclerView.ViewHolder {
        private final FilterItemBinding binding;

        public FilterViewHolder(@NonNull FilterItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(final EmailFilter filter, final OnFilterInteractionListener listener) {
            // THE FIX: Use the ACTUAL IDs from your XML
            binding.tvTokenName.setText(filter.getTokenName());
            binding.tvSenderEmail.setText(filter.getSenderEmail());

            binding.btnEditFilter.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditFilter(filter);
                }
            });

            binding.btnDeleteFilter.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteFilter(filter);
                }
            });
        }
    }
}
