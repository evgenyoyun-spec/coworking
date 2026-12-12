package ru.edu.coworking.client.ui;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ErrorHandler {

    private static final String DELETED_MARK = "был удален другим пользователем";
    private static final Pattern CLASS_PREFIX =
            Pattern.compile("^([a-zA-Z_$][\\w$]*\\.)+[A-Za-z_$][\\w$]*:\\s*");

    private ErrorHandler() {
    }

    public static void show(Component parent, Throwable ex) {
        String title = isDeletedByOther(ex) ? "Ошибка сохранения" : "Ошибка";
        JOptionPane.showMessageDialog(parent, message(ex), title, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean isDeletedByOther(Throwable ex) {
        return message(ex).contains(DELETED_MARK);
    }

    public static String message(Throwable ex) {
        if (isConnectionProblem(ex)) {
            return "Не удалось подключиться к серверу. Проверьте, что сервер запущен.";
        }
        String msg = ex.getMessage();
        if (msg == null || msg.trim().isEmpty()) {
            return "Неизвестная ошибка: " + ex.getClass().getSimpleName();
        }
        msg = msg.trim();
        Matcher m = CLASS_PREFIX.matcher(msg);
        while (m.find()) {
            msg = msg.substring(m.end());
            m = CLASS_PREFIX.matcher(msg);
        }
        return msg;
    }

    private static boolean isConnectionProblem(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof IOException) {
                return true;
            }
        }
        return false;
    }
}
