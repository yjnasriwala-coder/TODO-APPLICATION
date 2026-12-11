package com.example.todoapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.todoapp.model.Todo;

import java.util.ArrayList;
import java.util.List;

public class TodoService {
    private static final String TABLE = "TODO";
    private final DatabaseHelper helper;

    public TodoService(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public long insertTodo(Todo t) {
        ContentValues v = new ContentValues();
        v.put("title", t.title);
        v.put("description", t.description);
        v.put("category", t.category);
        v.put("todoDate", t.todoDate);
        v.put("isFinished", t.isFinished);
        return helper.getWritableDatabase().insert(TABLE, null, v);
    }

    public List<Todo> getTodos() {
        return query(null, null);
    }

    public List<Todo> todoByCategory(String category) {
        return query("category = ?", new String[]{category});
    }

    public int setFinished(long id, boolean finished) {
        ContentValues v = new ContentValues();
        v.put("isFinished", finished ? 1 : 0);
        return helper.getWritableDatabase().update(TABLE, v, "id = ?",
                new String[]{String.valueOf(id)});
    }

    public int deleteTodo(long id) {
        return helper.getWritableDatabase().delete(TABLE, "id = ?",
                new String[]{String.valueOf(id)});
    }

    private List<Todo> query(String where, String[] args) {
        List<Todo> list = new ArrayList<>();
        try (Cursor cur = helper.getReadableDatabase()
                .query(TABLE, null, where, args, null, null, "id DESC")) {
            while (cur.moveToNext()) {
                Todo t = new Todo();
                t.id = cur.getLong(cur.getColumnIndexOrThrow("id"));
                t.title = cur.getString(cur.getColumnIndexOrThrow("title"));
                t.description = cur.getString(cur.getColumnIndexOrThrow("description"));
                t.category = cur.getString(cur.getColumnIndexOrThrow("category"));
                t.todoDate = cur.getString(cur.getColumnIndexOrThrow("todoDate"));
                t.isFinished = cur.getInt(cur.getColumnIndexOrThrow("isFinished"));
                list.add(t);
            }
        }
        return list;
    }
}
