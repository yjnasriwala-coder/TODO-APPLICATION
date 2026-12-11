# TodoApp (native Android, Java)

Native Java port of the Flutter `todo_application`.

## Open & run
1. Android Studio (Koala or newer) → File → Open → select this `TodoApp` folder.
2. Let Gradle sync (it downloads Gradle 8.7 / AGP 8.5.2 automatically).
3. Run on an emulator or device (Android 8.0 / API 26+).

Build an APK from the command line: `./gradlew assembleDebug`
→ `app/build/outputs/apk/debug/app-debug.apk`

## Flutter → Java mapping
| Flutter (lib/)                         | Android (Java)                          |
|----------------------------------------|-----------------------------------------|
| repositories/db_connectikon.dart       | data/DatabaseHelper.java (SQLiteOpenHelper, same `db_eltodo` schema) |
| repositories/repository.dart + services/category_service.dart | data/CategoryService.java |
| repositories/todo.dart                 | data/TodoService.java                   |
| models/cateogry.dart, todomodel.dart   | model/Category.java, model/Todo.java    |
| screen/home_screen.dart + Helpers/drawer_navigation.dart | ui/MainActivity.java (DrawerLayout + NavigationView) |
| screen/todo_screen.dart                | ui/TodoActivity.java                    |
| screen/category.dart                   | ui/CategoryActivity.java                |
| screen/todo_by_categories.dart         | ui/TodoByCategoryActivity.java          |
