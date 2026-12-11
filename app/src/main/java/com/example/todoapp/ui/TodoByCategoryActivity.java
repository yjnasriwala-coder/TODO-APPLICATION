package com.example.todoapp.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoapp.R;
import com.example.todoapp.data.TodoService;
import com.example.todoapp.model.Todo;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Todos filtered by one category (TodoByCategory in Flutter). */
public class TodoByCategoryActivity extends AppCompatActivity implements TodoAdapter.Listener {

    public static final String EXTRA_CATEGORY = "category";

    private TodoService service;
    private TodoAdapter adapter;
    private TextView emptyText;
    private String category;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.content_list);

        category = getIntent().getStringExtra(EXTRA_CATEGORY);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.todos_by_category);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        TextView header = findViewById(R.id.header_text);
        header.setText(category);
        header.setVisibility(View.VISIBLE);

        findViewById(R.id.fab).setVisibility(View.GONE);
        emptyText = findViewById(R.id.empty_text);
        emptyText.setText(R.string.empty_by_category);

        service = new TodoService(this);
        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TodoAdapter(this);
        recycler.setAdapter(adapter);
        load();
    }

    private void load() {
        List<Todo> todos = service.todoByCategory(category == null ? "" : category);
        adapter.setItems(todos);
        emptyText.setVisibility(todos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onToggleFinished(Todo todo, boolean finished) {
        service.setFinished(todo.id, finished);
    }

    @Override
    public void onDelete(Todo todo) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    service.deleteTodo(todo.id);
                    load();
                })
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
