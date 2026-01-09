package com.designer_bot.TelegramBot.config;

import com.designer_bot.TelegramBot.service.TelegramBot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Slf4j
@Component
public class BotInitializer {

	@Autowired
	TelegramBot bot;

	@EventListener({ContextRefreshedEvent.class})
	public void init() throws TelegramApiException {
		TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
		try {
			telegramBotsApi.registerBot(bot);
			log.info("Telegram бот '{}' успешно зарегистрирован и запущен", bot.getBotUsername());
		} catch (TelegramApiException e) {
			log.error("Ошибка при регистрации бота: {}", e.getMessage(), e);
			throw e;
		}
	}
}
