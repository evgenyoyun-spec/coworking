package ru.edu.coworking.server.service;

import org.springframework.dao.DataIntegrityViolationException;
import ru.edu.coworking.common.exception.EntityNotFoundException;
import ru.edu.coworking.common.exception.ReferencedEntityException;

public final class ExceptionTranslator {

    public static final String DELETED_BY_OTHER =
            "Ошибка сохранения: объект был удален другим пользователем!";

    private ExceptionTranslator() {
    }

    public static EntityNotFoundException deletedByOther() {
        return new EntityNotFoundException(DELETED_BY_OTHER);
    }

    public static ReferencedEntityException onDelete(String entityName, DataIntegrityViolationException ex) {
        return new ReferencedEntityException("Невозможно удалить: " + entityName
                + " используется в других записях (бронирования, заявки или оборудование)");
    }
}
