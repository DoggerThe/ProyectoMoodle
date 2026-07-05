package com.example.moodleapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class ActividadAdapter extends RecyclerView.Adapter<ActividadAdapter.VH> {
    private final org.json.JSONArray actividades;
    public interface OnClic { void clic(String modname, int instanceId, String nombre); }
    private final OnClic onClic;

    public ActividadAdapter(org.json.JSONArray actividades, OnClic onClic) {
        this.actividades = actividades; this.onClic = onClic;
    }
    static class VH extends RecyclerView.ViewHolder {
        TextView tNombre, tTipo;
        VH(View v){ super(v); tNombre = v.findViewById(R.id.txtNombreActividad); tTipo = v.findViewById(R.id.txtTipoActividad); }
    }
    @Override public VH onCreateViewHolder(ViewGroup p, int vt){
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_actividad, p, false);
        return new VH(v);
    }
    @Override public void onBindViewHolder(VH h, int i){
        try {
            org.json.JSONObject m = actividades.getJSONObject(i);
            String nombre = m.getString("name");
            String modname = m.getString("modname");
            int instanceId = m.optInt("instance", 0);
            h.tNombre.setText(nombre);
            h.tTipo.setText(tipoLegible(modname, h.itemView.getContext()));
            h.itemView.setOnClickListener(v -> onClic.clic(modname, instanceId, nombre));
        } catch (Exception e) { h.tNombre.setText(R.string.error_item); }
    }
    @Override public int getItemCount(){ return actividades.length(); }

    private String tipoLegible(String modname, android.content.Context ctx) {
        switch (modname) {
            case "assign": return ctx.getString(R.string.actividad_tipo_tarea);
            case "forum": return ctx.getString(R.string.actividad_tipo_foro);
            case "resource": return ctx.getString(R.string.actividad_tipo_recurso);
            case "url": return ctx.getString(R.string.actividad_tipo_enlace);
            case "page": return ctx.getString(R.string.actividad_tipo_pagina);
            default: return modname;
        }
    }
}
