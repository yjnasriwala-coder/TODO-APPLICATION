package com.example.todoapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.todoapp.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryService {
    private static final String TABLE = "categories";
    private final DatabaseHelper helper;

    public CategoryService(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public long saveCategory(Category c) {
        ContentValues v = new ContentValues();
        v.put("name", c.name);
        v.put("description", c.description);
        return helper.getWritableDatabase().insert(TABLE, null, v);
    }

    public List<Category> getCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cur = db.query(TABLE, null, null, null, null, null, "id ASC")) {
            while (cur.moveToNext()) {
                list.add(fromCursor(cur));
            }
        }
        return list;
    }

    public Category getCategoryById(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cur = db.query(TABLE, null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return cur.moveToFirst() ? fromCursor(cur) : null;
        }
    }

    public int updateCategory(Category c) {
        ContentValues v = new ContentValues();
        v.put("name", c.name);
        v.put("description", c.description);
        return helper.getWritableDatabase().update(TABLE, v, "id = ?",
                new String[]{String.valueOf(c.id)});
    }

    public int deleteCategory(long id) {
        return helper.getWritableDatabase().delete(TABLE, "id = ?",
                new String[]{String.valueOf(id)});
    }

    private Category fromCursor(Cursor cur) {
        return new Category(
                cur.getLong(cur.getColumnIndexOrThrow("id")),
                cur.getString(cur.getColumnIndexOrThrow("name")),
                cur.getString(cur.getColumnIndexOrThrow("description")));
    }
}
