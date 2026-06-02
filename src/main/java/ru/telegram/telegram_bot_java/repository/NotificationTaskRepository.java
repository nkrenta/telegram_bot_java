package ru.telegram.telegram_bot_java.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.telegram.telegram_bot_java.model.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {

    @Query("select nt from NotificationTask nt where nt.notificationDateTime = ?1" )
    List<NotificationTask> findNowNotification(LocalDateTime notification);

}
