package com.example.moodleapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.VH> {
    private final org.json.JSONArray posts;

    public PostAdapter(org.json.JSONArray posts) {
        this.posts = posts;
    }
    static class VH extends RecyclerView.ViewHolder {
        TextView tAutor, tMensaje;
        VH(View v){ super(v); tAutor = v.findViewById(R.id.txtAutorPost); tMensaje = v.findViewById(R.id.txtMensajePost); }
    }
    @Override public VH onCreateViewHolder(ViewGroup p, int vt){
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_post, p, false);
        return new VH(v);
    }
    @Override public void onBindViewHolder(VH h, int i){
        try {
            org.json.JSONObject post = posts.getJSONObject(i);
            String autor = post.has("author")
                    ? post.getJSONObject("author").optString("fullname", "")
                    : post.optString("userfullname", "");
            String mensaje = android.text.Html.fromHtml(
                    post.optString("message", ""), android.text.Html.FROM_HTML_MODE_LEGACY).toString();
            h.tAutor.setText(autor);
            h.tMensaje.setText(mensaje);
        } catch (Exception e) { h.tMensaje.setText(R.string.error_item); }
    }
    @Override public int getItemCount(){ return posts.length(); }
}
