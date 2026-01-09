package com.designer_bot.TelegramBot.service;

import com.designer_bot.TelegramBot.config.BotConfig;
import com.designer_bot.TelegramBot.enums.BotCommands;
import com.designer_bot.TelegramBot.enums.UserState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class TelegramBot extends TelegramLongPollingBot {

	@Autowired
	final BotConfig config;
	@Autowired
	UserStateService userStateService;
	@Autowired
	private CommandHandler commandHandler;

	public TelegramBot(BotConfig config) {
		this.config = config;

		List<BotCommand> listOfCommands = new ArrayList<>();
		listOfCommands.add(new BotCommand("/start", "Запуск бота"));
		try {
			this.execute(new SetMyCommands(listOfCommands, new BotCommandScopeDefault(), null));
		} catch (TelegramApiException e) {
			log.error("Я не знаю таких кнопок: " + e.getMessage());
		}
	}

	@Override
	public void onUpdateReceived(Update update) {
		if (update.hasCallbackQuery()) {
			String data = update.getCallbackQuery().getData();
			long chatId = update.getCallbackQuery().getMessage().getChatId();


			BotCommands command = BotCommands.fromCallbackData(data);
			if (command != null) {
				commandHandler.handleTextCommand(chatId, command, update);
			}
			return;
		}


		if (update.hasMessage()) {
			Message message = update.getMessage();
			long chatId = message.getChatId();

			if (message.hasText()) {
				String text = message.getText().trim();
				if (text.startsWith("/send ") && chatId == config.getOwnerId()) {
					String messageToSend = text.substring(6);
					commandHandler.handleSendMessageToAll(chatId, messageToSend);
					return;
				}

				BotCommands command = BotCommands.fromText(text);
				if (command != null) {
					commandHandler.handleTextCommand(chatId, command, update);
					return;
				}
			}

			if (message.hasPhoto() && chatId == config.getOwnerId()) {
				commandHandler.handleSendPhotoCommand(message);
				return;
			}

			if (message.hasText()) {
				String text = message.getText().trim();
				UserState state = userStateService.userStates.get(chatId);
				if (state != null) {
					userStateService.handleUserInput(chatId, text, state);
					return;
				}

				prepareAndSendMessage(chatId, "Я не понимаю этот ввод. Используйте меню.");
			}
		}
	}


	public void prepareAndSendMessage(long chatId, String textToSend) {
		sendMessage(chatId, textToSend);
		log.info("Пользователь отправил сообщение message={}", textToSend);
	}

	public void sendMessage(long chatId, String textToSend) {
		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(chatId));
		message.setText(textToSend);
		try {
			execute(message);
		} catch (TelegramApiException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public String getBotUsername() {
		return config.getBotName();
	}

	@Override
	public String getBotToken() {
		return config.getToken();
	}
}
