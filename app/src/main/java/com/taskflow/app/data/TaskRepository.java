package com.taskflow.app.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.taskflow.app.domain.DateUtils;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;
import com.taskflow.app.reminder.ReminderScheduler;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Single source of truth coordinating SQLite storage, reminders, and UI change listeners.
 */
public class TaskRepository {

    public interface OnTasksChangedListener {
        void onTasksChanged();
    }

    private static volatile TaskRepository instance;

    private final Context appContext;
    private final TaskDatabaseHelper dbHelper;
    private final SettingsManager settingsManager;
    private final Handler mainHandler;
    private final CopyOnWriteArrayList<OnTasksChangedListener> listeners = new CopyOnWriteArrayList<>();

    private TaskRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.dbHelper = new TaskDatabaseHelper(appContext);
        this.settingsManager = new SettingsManager(appContext);
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static TaskRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (TaskRepository.class) {
                if (instance == null) {
                    instance = new TaskRepository(context);
                }
            }
        }
        return instance;
    }

    public SettingsManager getSettingsManager() {
        return settingsManager;
    }

    public void addListener(OnTasksChangedListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnTasksChangedListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        Runnable task = () -> {
            for (OnTasksChangedListener listener : listeners) {
                listener.onTasksChanged();
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            mainHandler.post(task);
        }
    }

    public List<Task> getAllTasks() {
        return dbHelper.getAllTasks();
    }

    public Task getTaskById(long id) {
        return dbHelper.getTaskById(id);
    }

    public long addTask(Task task) {
        long id = dbHelper.insertTask(task);
        if (id != -1L) {
            syncReminder(task);
            notifyListeners();
        }
        return id;
    }

    public long quickAddTask(String title) {
        Task task = new Task();
        task.setTitle(title != null ? title.trim() : "");
        task.setPriority(settingsManager.getDefaultPriority());
        task.setCategory(settingsManager.getDefaultCategory());
        task.setDueDateMillis(DateUtils.todayEndOfDay(System.currentTimeMillis()));
        return addTask(task);
    }

    public boolean updateTask(Task task) {
        int rows = dbHelper.updateTask(task);
        if (rows > 0) {
            syncReminder(task);
            notifyListeners();
            return true;
        }
        return false;
    }

    public boolean setTaskCompleted(long taskId, boolean completed) {
        int rows = dbHelper.setTaskCompleted(taskId, completed);
        if (rows > 0) {
            if (completed) {
                ReminderScheduler.cancelReminder(appContext, taskId);
            } else {
                Task updated = dbHelper.getTaskById(taskId);
                if (updated != null) {
                    syncReminder(updated);
                }
            }
            notifyListeners();
            return true;
        }
        return false;
    }

    public boolean deleteTask(long taskId) {
        int rows = dbHelper.deleteTask(taskId);
        if (rows > 0) {
            ReminderScheduler.cancelReminder(appContext, taskId);
            notifyListeners();
            return true;
        }
        return false;
    }

    public long restoreTask(Task task) {
        // Insert as new or reuse ID if available
        long id = dbHelper.insertTask(task);
        if (id != -1L) {
            syncReminder(task);
            notifyListeners();
        }
        return id;
    }

    public int deleteCompletedTasks() {
        int deleted = dbHelper.deleteCompletedTasks();
        if (deleted > 0) {
            notifyListeners();
        }
        return deleted;
    }

    public int deleteAllTasks() {
        List<Task> all = dbHelper.getAllTasks();
        for (Task t : all) {
            ReminderScheduler.cancelReminder(appContext, t.getId());
        }
        int deleted = dbHelper.deleteAllTasks();
        if (deleted > 0) {
            notifyListeners();
        }
        return deleted;
    }

    public void syncReminder(Task task) {
        if (task == null) {
            return;
        }
        if (settingsManager.isRemindersEnabled()
                && !task.isCompleted()
                && task.isReminderEnabled()
                && task.getReminderTimeMillis() > System.currentTimeMillis()) {
            ReminderScheduler.scheduleReminder(appContext, task);
        } else {
            ReminderScheduler.cancelReminder(appContext, task.getId());
        }
    }

    public void rescheduleAllReminders() {
        List<Task> tasks = dbHelper.getAllTasks();
        for (Task task : tasks) {
            syncReminder(task);
        }
    }

    public void seedDemoTasksIfFirstLaunch() {
        if (settingsManager.isFirstLaunchDone()) {
            return;
        }
        settingsManager.setFirstLaunchDone(true);
        if (dbHelper.getAllTasks().isEmpty()) {
            loadSampleTasks();
        }
    }

    public void loadSampleTasks() {
        long now = System.currentTimeMillis();

        Task t1 = new Task();
        t1.setTitle("Finalize Q3 product roadmap deck");
        t1.setDescription("Review sprint deliverables, KPI targets, and stakeholder slides before leadership sync.");
        t1.setPriority(Priority.HIGH);
        t1.setCategory(Category.WORK);
        t1.setDueDateMillis(DateUtils.addDaysAtHour(now, 0, 17, 30));
        dbHelper.insertTask(t1);

        Task t2 = new Task();
        t2.setTitle("45-minute evening strength & mobility");
        t2.setDescription("Warm-up, kettlebell circuit, and core stretch routine.");
        t2.setPriority(Priority.MEDIUM);
        t2.setCategory(Category.HEALTH);
        t2.setDueDateMillis(DateUtils.addDaysAtHour(now, 0, 19, 30));
        dbHelper.insertTask(t2);

        Task t3 = new Task();
        t3.setTitle("Pay monthly cloud & domain invoices");
        t3.setDescription("Verify billing receipts and archive PDFs for accounting.");
        t3.setPriority(Priority.HIGH);
        t3.setCategory(Category.FINANCE);
        // Intentionally overdue from yesterday to showcase overdue detection
        t3.setDueDateMillis(DateUtils.addDaysAtHour(now, -1, 14, 0));
        dbHelper.insertTask(t3);

        Task t4 = new Task();
        t4.setTitle("Read 2 chapters of Clean Architecture");
        t4.setDescription("Take notes on dependency inversion and repository boundaries.");
        t4.setPriority(Priority.LOW);
        t4.setCategory(Category.STUDY);
        t4.setDueDateMillis(DateUtils.addDaysAtHour(now, 1, 20, 0));
        dbHelper.insertTask(t4);

        Task t5 = new Task();
        t5.setTitle("Pick up fresh coffee beans & groceries");
        t5.setDescription("Oat milk, espresso roast, avocados, and sparkling water.");
        t5.setPriority(Priority.LOW);
        t5.setCategory(Category.SHOPPING);
        t5.setDueDateMillis(DateUtils.addDaysAtHour(now, 2, 18, 0));
        dbHelper.insertTask(t5);

        Task t6 = new Task();
        t6.setTitle("Morning inbox zero & calendar triage");
        t6.setDescription("Cleared priority emails and scheduled design review.");
        t6.setPriority(Priority.MEDIUM);
        t6.setCategory(Category.WORK);
        t6.setDueDateMillis(DateUtils.addDaysAtHour(now, 0, 10, 0));
        t6.setCompleted(true);
        t6.setCompletedAtMillis(now - 3600_000L);
        dbHelper.insertTask(t6);

        notifyListeners();
    }
}
