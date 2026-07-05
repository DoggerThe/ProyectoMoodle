package com.example.moodleapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class CursoAdapter extends RecyclerView.Adapter<CursoAdapter.VH> {
    private final org.json.JSONArray cursos;
    public interface OnClic { void clic(int courseId, String nombre); }
    private final OnClic onClic;

    public CursoAdapter(org.json.JSONArray cursos, OnClic onClic) {
        this.cursos = cursos; this.onClic = onClic;
    }
    static class VH extends RecyclerView.ViewHolder {
        TextView t;
        VH(View v){ super(v); t = v.findViewById(R.id.txtNombreCurso); }
    }
    @Override public VH onCreateViewHolder(ViewGroup p, int vt){
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_curso, p, false);
        return new VH(v);
    }
    @Override public void onBindViewHolder(VH h, int i){
        try {
            org.json.JSONObject c = cursos.getJSONObject(i);
            String nombre = c.getString("fullname");
            int id = c.getInt("id");
            h.t.setText(nombre);
            h.itemView.setOnClickListener(v -> onClic.clic(id, nombre));
        } catch (Exception e) { h.t.setText(R.string.error_item); }
    }
    @Override public int getItemCount(){ return cursos.length(); }
}