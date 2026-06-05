package com.a.sukatmoto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BuildAdapter extends RecyclerView.Adapter<BuildAdapter.BuildViewHolder> {

    private List<EngineBuild> builds = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(EngineBuild build);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setBuilds(List<EngineBuild> builds) {
        this.builds = builds;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BuildViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_engine_build, parent, false);
        return new BuildViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BuildViewHolder holder, int position) {
        EngineBuild build = builds.get(position);
        holder.tvName.setText(build.name);
        holder.tvSpecs.setText(String.format(Locale.US, "%.1f mm x %.1f mm | %.1f CC", build.bore, build.stroke, build.displacement));
        holder.tvCr.setText(String.format(Locale.US, "%.1f:1", build.staticCR));
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(build);
            }
        });
    }

    @Override
    public int getItemCount() {
        return builds.size();
    }

    static class BuildViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvSpecs, tvCr;

        public BuildViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_build_name);
            tvSpecs = itemView.findViewById(R.id.tv_build_specs);
            tvCr = itemView.findViewById(R.id.tv_build_cr);
        }
    }
}
