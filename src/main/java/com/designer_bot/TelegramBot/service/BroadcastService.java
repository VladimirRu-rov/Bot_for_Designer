package com.designer_bot.TelegramBot.service;

import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.designer_bot.TelegramBot.model.User;
import com.designer_bot.TelegramBot.repository.UserRepository;
import com.vdurmont.emoji.EmojiParser;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;

@Slf4j
@Service
public class BroadcastService {
	@Autowired
	MessageSender messageSender;

	@Autowired
	UserRepository userRepository;

	// Метод рассылки сообщений из чата
	public void sendMessageToAll(String text) {
		String textToSend = EmojiParser.parseToUnicode(text.trim());
		if (textToSend.isEmpty()) {
			log.warn("Попытка рассылки пустого сообщения");
			return;
		}

		var users = userRepository.findAll();
		int success = 0, failed = 0;

		for (User user : users) {
			try {
				SendMessage message = new SendMessage();
				message.setChatId(String.valueOf(user.getChatId()));
				message.setText(textToSend);
				messageSender.executeMessage(message);
				success++;
			} catch (Exception e) {
				log.error("Неизвестная ошибка при отправке пользователю {}", user.getChatId(), e);
				failed++;
			}
		}

		log.info("Рассылка завершена: успешно={}, с ошибками={}", success, failed);
	}

	// Метод рассылки фото + сообщение из чата
	public void sendPhotoToAll(String fileId, String caption) {
		Iterable<User> users = userRepository.findAll();
		int success = 0, failed = 0;

		for (User user : users) {
			try {
				SendPhoto sendPhoto = new SendPhoto();
				sendPhoto.setChatId(String.valueOf(user.getChatId()));
				sendPhoto.setPhoto(new InputFile(fileId));
				if (caption != null && !caption.isBlank()) {
					sendPhoto.setCaption(EmojiParser.parseToUnicode(caption));
				}

				messageSender.executePhoto(sendPhoto);
				success++;
			} catch (Exception e) {
				log.error("Ошибка при отправке фото пользователю {}", user.getChatId(), e);
				failed++;
			}
		}

		log.info("Рассылка фото завершена: успешно={}, с ошибками={}", success, failed);
	}
}

