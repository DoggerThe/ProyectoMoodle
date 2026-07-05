package com.example.moodleapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class DiscusionAdapter extends RecyclerView.Adapter<DiscusionAdapter.VH> {
    private final org.json.JSONArray discusiones;
    public interface OnClic { void clic(int discussionId, String asunto); }
    private final OnClic onClic;

    public DiscusionAdapter(org.json.JSONArray discusiones, OnClic onClic) {
        this.discusiones = discusiones; this.onClic = onClic;
    }
    static class VH extends RecyclerView.ViewHolder {
        TextView t;
        VH(View v){ super(v); t = v.findViewById(R.id.txtAsuntoDiscusion); }
    }
    @Override public VH onCreateViewHolder(ViewGroup p, int vt){
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_discusion, p, false);
        return new VH(v);
    }
    @Override public void onBindViewHolder(VH h, int i){
        try {
            org.json.JSONObject d = discusiones.getJSONObject(i);
            String asunto = d.optString("subject", d.optString("name", h.itemView.getContext().getString(R.string.discusion_sin_asunto)));
            // Según la versión de Moodle, el id de la discusión viene en "discussion" o en "id".
            int id = d.has("discussion") ? d.getInt("discussion") : d.getInt("id");
            h.t.setText(asunto);
            h.itemView.setOnClickListener(v -> onClic.clic(id, asunto));
        } catch (Exception e) { h.t.setText(R.string.error_item); }
    }
    @Override public int getItemCount(){ return discusiones.length(); }
}
