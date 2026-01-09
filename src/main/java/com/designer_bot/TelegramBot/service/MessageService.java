package com.designer_bot.TelegramBot.service;

import com.designer_bot.TelegramBot.config.BotConfig;
import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.designer_bot.TelegramBot.utils.KeyboardProvided;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChatMember;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class MessageService implements MessageSender {

	private static final String ERROR_TEXT = "Произошла ошибка: ";
	private static final long MY_CHAT_ID = 6048909393L;
	@Autowired
	KeyboardProvided keyboardProvided;
	BotConfig config;
	@Autowired
	private TelegramBot telegramBot;

	// Метод отправки сообщения
	@Override
	public void executeMessage(SendMessage message) {
		try {
			telegramBot.execute(message);
			log.info("Пользователю отправили сообщение: {}", message.getText());
		} catch (TelegramApiException e) {
			log.error(ERROR_TEXT + e.getMessage());
		}
	}

	// Метод отправки документа
	public void executeDocument(SendDocument sendDocument) {
		try {
			telegramBot.execute(sendDocument);
		} catch (TelegramApiException e) {
			log.error(ERROR_TEXT, e);
		}
	}

	// Метод отправляющий фотографию при рассылке
	@Override
	public void executePhoto(SendPhoto sendPhoto) {
		try {
			telegramBot.execute(sendPhoto);
		} catch (TelegramApiException e) {
			log.error(ERROR_TEXT, e);
		}
	}

	// Метод создания сообщения для отправки пользователю
	@Override
	public void sendMessage(long chatId, String textToSend) {
		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(chatId));
		message.setText(textToSend);
		message.setParseMode(ParseMode.HTML);
		executeMessage(message);
	}

	// Оформленные заявки отправляются владельцу бота
	@Override
	public void sendMessageToMe(String text) {
		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(MY_CHAT_ID));
		message.setText(text);
		executeMessage(message);
		log.info("Сообщение отправлено!");
	}

	// Следим за сообщениями пользователя
	@Override
	public void prepareAndSendMessage(long chatId, String textToSend) {
		sendMessage(chatId, textToSend);
		log.info("Пользователь отправил сообщение message={}", textToSend);
	}

	// Получение файла за подписку
	@Override
	public void sendPdfFile(long chatId) {
		try {
			SendDocument sendDocument = new SendDocument();
			sendDocument.setChatId(String.valueOf(chatId));
			sendDocument.setCaption("Спасибо за подписку! Вот ваш файл:");

			InputFile inputFile = new InputFile();
			inputFile.setMedia(new ClassPathResource("files/oar2.jpg").getFile());
			sendDocument.setDocument(inputFile);
			executeDocument(sendDocument);
			keyboardProvided.buttonMainMenu(chatId);
		} catch (Exception e) {
			log.error("Ошибка отправки PDF chatId={}", chatId, e);
			prepareAndSendMessage(chatId, "ошибка отправки файла. Обратитесь к администратору группы.");
		}
	}

	// Проверка статуса подписки на группу
	@Override
	public ChatMember getChatMember(long userId, String channelUsername) {
		GetChatMember getChatMember = GetChatMember.builder()
			.chatId(channelUsername)
			.userId(userId)
			.build();
		try {
			return telegramBot.execute(getChatMember);
		} catch (TelegramApiException e) {
			log.error("Ошибка при вызове getChatMember для пользователя {} и канала {}", userId, channelUsername, e);
			return null;
		}
	}

	// Проверка статуса подписки на группу
	@Override
	public void checkUserSubscription(long chatId) {
		ChatMember response = getChatMember(chatId, config.getChannelUsername());
		if (response == null) {
			prepareAndSendMessage(chatId, "Не удалось проверить подписку. Попробуйте позже.");
			return;
		}

		String status = response.getStatus();
		if (List.of("member", "administrator", "creator").contains(status)) {
			sendPdfFile(chatId);
		} else {
			prepareAndSendMessage(chatId,
				"Вы не подписаны. Подпишитесь, пожалуйста, на канал и попробуйте снова");
		}
	}

	@Override
	public void checkUserSubscriptionWebSite(long chatId) {
		ChatMember response = getChatMember(chatId, config.getChannelUsername());
		if (response == null) {
			prepareAndSendMessage(chatId, "Не удалось проверить подписку. Попробуйте позже.");
			return;
		}

		String status = response.getStatus();
		if (List.of("member", "administrator", "creator").contains(status)) {
			prepareAndSendMessage(chatId, """
				✅ Вы подписаны! Спасибо!
				
				Вот ссылка на облако:
				ССЫЛКА
				""");
		} else {
			prepareAndSendMessage(chatId,
				"Вы не подписаны. Подпишитесь, пожалуйста, на канал и попробуйте снова: " +
					"ссылка");
		}
	}
}
