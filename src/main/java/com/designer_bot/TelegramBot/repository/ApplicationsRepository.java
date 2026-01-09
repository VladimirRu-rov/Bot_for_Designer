package com.designer_bot.TelegramBot.repository;

import com.designer_bot.TelegramBot.model.Applications;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApplicationsRepository extends JpaRepository<Applications, Long> {
	Optional<Applications> findByChatId(Long chatId);
}
