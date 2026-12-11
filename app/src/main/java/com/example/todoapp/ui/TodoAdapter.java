package com.example.todoapp.ui;

import android.graphics.Paint;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoapp.R;
import com.example.todoapp.model.Todo;

import java.util.ArrayList;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.Holder> {

    public interface Listener {
        void onToggleFinished(Todo todo, boolean finished);
        void onDelete(Todo todo);
    }

    private final List<Todo> items = new ArrayList<>();
    private final Listener listener;

    public TodoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Todo> todos) {
        items.clear();
        items.addAll(todos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_todo, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Todo t = items.get(position);
        h.title.setText(t.title);

        List<String> meta = new ArrayList<>();
        if (!TextUtils.isEmpty(t.todoDate)) meta.add(t.todoDate);
        if (!TextUtils.isEmpty(t.category)) meta.add(t.category);
        if (!TextUtils.isEmpty(t.description)) meta.add(t.description);
        h.meta.setText(TextUtils.join("  •  ", meta));
        h.meta.setVisibility(meta.isEmpty() ? View.GONE : View.VISIBLE);

        boolean done = t.isFinished == 1;
        h.check.setOnCheckedChangeListener(null);
        h.check.setChecked(done);
        applyStrike(h.title, done);
        h.check.setOnCheckedChangeListener((button, checked) -> {
            t.isFinished = checked ? 1 : 0;
            applyStrike(h.title, checked);
            listener.onToggleFinished(t, checked);
        });
        h.delete.setOnClickListener(v -> listener.onDelete(t));
    }

    private void applyStrike(TextView tv, boolean on) {
        if (on) tv.setPaintFlags(tv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        else tv.setPaintFlags(tv.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final CheckBox check;
        final TextView title, meta;
        final ImageButton delete;

        Holder(View v) {
            super(v);
            check = v.findViewById(R.id.check_finished);
            title = v.findViewById(R.id.todo_title);
            meta = v.findViewById(R.id.todo_meta);
            delete = v.findViewById(R.id.btn_delete);
        }
    }
}
