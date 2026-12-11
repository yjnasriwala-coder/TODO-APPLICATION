package com.example.todoapp.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.todoapp.R;
import com.example.todoapp.data.CategoryService;
import com.example.todoapp.data.TodoService;
import com.example.todoapp.model.Category;
import com.example.todoapp.model.Todo;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Create-todo form (TodoScreen in Flutter). */
public class TodoActivity extends AppCompatActivity {

    private TextInputEditText editTitle, editDescription, editDate;
    private TextInputLayout layoutTitle;
    private AutoCompleteTextView dropdown;
    private String selectedCategory;
    private long selectedDateMillis = MaterialDatePicker.todayInUtcMilliseconds();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_todo);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.create_todo);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        layoutTitle = findViewById(R.id.layout_title);
        editTitle = findViewById(R.id.edit_title);
        editDescription = findViewById(R.id.edit_description);
        editDate = findViewById(R.id.edit_date);
        dropdown = findViewById(R.id.dropdown_category);

        editDate.setOnClickListener(v -> pickDate());

        List<String> names = new ArrayList<>();
        for (Category c : new CategoryService(this).getCategories()) names.add(c.name);
        dropdown.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names));
        dropdown.setOnItemClickListener((parent, view, pos, id) -> selectedCategory = names.get(pos));

        findViewById(R.id.btn_save).setOnClickListener(v -> save());
    }

    private void pickDate() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(selectedDateMillis)
                .build();
        picker.addOnPositiveButtonClickListener(millis -> {
            selectedDateMillis = millis;
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("UTC")); // picker returns UTC midnight
            editDate.setText(fmt.format(new Date(millis)));
        });
        picker.show(getSupportFragmentManager(), "date");
    }

    private void save() {
        String title = text(editTitle);
        if (TextUtils.isEmpty(title)) {
            layoutTitle.setError(getString(R.string.title_required));
            return;
        }
        layoutTitle.setError(null);

        Todo t = new Todo();
        t.title = title;
        t.description = text(editDescription);
        t.category = selectedCategory;
        t.todoDate = text(editDate);
        t.isFinished = 0;

        long result = new TodoService(this).insertTodo(t);
        if (result > 0) {
            Toast.makeText(this, R.string.success, Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private static String text(TextInputEditText e) {
        return e.getText() == null ? "" : e.getText().toString().trim();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
