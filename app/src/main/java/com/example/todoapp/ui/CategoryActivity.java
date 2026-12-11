package com.example.todoapp.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todoapp.R;
import com.example.todoapp.data.CategoryService;
import com.example.todoapp.model.Category;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/** Category list with add / edit / delete (CategoryScreen in Flutter). */
public class CategoryActivity extends AppCompatActivity implements CategoryAdapter.Listener {

    private CategoryService service;
    private CategoryAdapter adapter;
    private TextView emptyText;
    private View root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.content_list);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.category);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        service = new CategoryService(this);
        root = findViewById(R.id.root);
        emptyText = findViewById(R.id.empty_text);
        emptyText.setText(R.string.empty_categories);

        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(this);
        recycler.setAdapter(adapter);

        findViewById(R.id.fab).setOnClickListener(v -> showForm(null));
        load();
    }

    private void load() {
        List<Category> list = service.getCategories();
        adapter.setItems(list);
        emptyText.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Shows the add form when existing is null, otherwise the edit form. */
    private void showForm(Category existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_category, null);
        TextInputLayout layoutName = form.findViewById(R.id.layout_name);
        TextInputEditText name = form.findViewById(R.id.edit_name);
        TextInputEditText desc = form.findViewById(R.id.edit_description);

        if (existing != null) {
            Category fresh = service.getCategoryById(existing.id);
            if (fresh != null) existing = fresh;
            name.setText(existing.name);
            desc.setText(existing.description);
        }
        final Category editing = existing;

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.category_form)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(editing == null ? R.string.save : R.string.update, null)
                .show();

        // Override click so the dialog stays open if validation fails.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = name.getText() == null ? "" : name.getText().toString().trim();
            String d = desc.getText() == null ? "" : desc.getText().toString().trim();
            if (TextUtils.isEmpty(n)) {
                layoutName.setError(getString(R.string.name_required));
                return;
            }
            boolean ok;
            if (editing == null) {
                ok = service.saveCategory(new Category(0, n, d)) > 0;
            } else {
                ok = service.updateCategory(new Category(editing.id, n, d)) > 0;
            }
            if (ok) {
                dialog.dismiss();
                load();
                Snackbar.make(root, R.string.success, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEdit(Category category) {
        showForm(category);
    }

    @Override
    public void onDelete(Category category) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dlg, which) -> {
                    if (service.deleteCategory(category.id) > 0) {
                        load();
                        Snackbar.make(root, R.string.deleted, Snackbar.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
