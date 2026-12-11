package com.example.todoapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoapp.R;
import com.example.todoapp.data.CategoryService;
import com.example.todoapp.data.TodoService;
import com.example.todoapp.model.Category;
import com.example.todoapp.model.Todo;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;

import java.util.List;

/** Home screen: list of all todos + navigation drawer (HomeScreen + Drawernavigation in Flutter). */
public class MainActivity extends AppCompatActivity implements TodoAdapter.Listener {

    private DrawerLayout drawer;
    private NavigationView navView;
    private TextView emptyText;
    private TodoAdapter adapter;
    private TodoService todoService;
    private CategoryService categoryService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        todoService = new TodoService(this);
        categoryService = new CategoryService(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.app_name);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.open_drawer, R.string.close_drawer);
        toggle.getDrawerArrowDrawable().setColor(0xFFFFFFFF);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        navView.setNavigationItemSelectedListener(this::onDrawerItem);

        emptyText = findViewById(R.id.empty_text);
        emptyText.setText(R.string.empty_todos);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TodoAdapter(this);
        recycler.setAdapter(adapter);

        findViewById(R.id.fab).setOnClickListener(
                v -> startActivity(new Intent(this, TodoActivity.class)));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodos();
        loadDrawerCategories();
    }

    private void loadTodos() {
        List<Todo> todos = todoService.getTodos();
        adapter.setItems(todos);
        emptyText.setVisibility(todos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadDrawerCategories() {
        Menu menu = navView.getMenu();
        menu.removeGroup(R.id.group_categories);
        List<Category> categories = categoryService.getCategories();
        for (int i = 0; i < categories.size(); i++) {
            menu.add(R.id.group_categories, Menu.NONE, 100 + i, categories.get(i).name)
                    .setIcon(R.drawable.ic_label);
        }
    }

    private boolean onDrawerItem(MenuItem item) {
        drawer.closeDrawer(GravityCompat.START);
        if (item.getItemId() == R.id.nav_home) {
            loadTodos();
        } else if (item.getItemId() == R.id.nav_category) {
            startActivity(new Intent(this, CategoryActivity.class));
        } else if (item.getGroupId() == R.id.group_categories) {
            Intent i = new Intent(this, TodoByCategoryActivity.class);
            i.putExtra(TodoByCategoryActivity.EXTRA_CATEGORY, String.valueOf(item.getTitle()));
            startActivity(i);
        }
        return true;
    }

    @Override
    public void onToggleFinished(Todo todo, boolean finished) {
        todoService.setFinished(todo.id, finished);
    }

    @Override
    public void onDelete(Todo todo) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    todoService.deleteTodo(todo.id);
                    loadTodos();
                })
                .show();
    }
}
