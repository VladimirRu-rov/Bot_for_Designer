package com.designer_bot.TelegramBot.service;

import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.designer_bot.TelegramBot.model.User;
import com.designer_bot.TelegramBot.repository.UserRepository;
import com.vdurmont.emoji.EmojiParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Message;

import java.sql.Timestamp;
import java.time.Instant;

@Slf4j
@Service
public class UserRegistrationService {

	public static final String WELCOME_MESSAGE = EmojiParser.parseToUnicode(
		"Привет.\n\n" +
			"Если ты здесь — значит, либо уже ведёшь бизнес, либо только готовишься его запускать и хочешь сразу сделать всё по‑человечески.\n\n" +
			"Я Вета, бренд‑дизайнер.\n" +
			"Работаю с бизнесом на разных стадиях — от запуска до роста и масштабирования.");
	private static final String GUIDE_MESSAGE = EmojiParser.parseToUnicode("В канале я говорю не про «красиво».\n" +
		"Я разбираю, как бренд либо становится опорой для бизнеса, либо начинает тормозить его ещё до старта.\n\n" +
		"Поэтому здесь полезно и тем, кто только запускается,\n" +
		"и тем, кто уже упёрся в визуальный потолок.\n\n" +
		"Чтобы получить гайд, нужно быть подписанным на канал.\n" +
		"👉 <a href=\"https://t.me/bot_test_vk\">Ссылка на канал</a>\n\n");
	private static final String FOLLOW_UP_MESSAGE = EmojiParser.parseToUnicode(
		"Хотела уточнить:\n" +
			"удалось ли ознакомиться с гайдом?\n\n" +
			"Интересно, какие мысли или вопросы появились в процессе чтения —\n" +
			"откликнулось ли что-то или, наоборот, стало понятнее,\n" +
			"что сейчас нужен другой шаг.\n\n" +
			"Если будет удобно, можно написать мне напрямую:\n" +
			"👉 <a href=\"https://t.me/bot_test_vk\">ссылка на личный Telegram</a>\n\n" +
			"Я читаю сообщения лично и всегда честно говорю,\n" +
			"есть ли сейчас смысл идти в работу\n" +
			"или на этом этапе логичнее другое решение.");

	@Autowired
	UserRepository userRepository;
	@Autowired
	MessageSender messageSender;
	@Autowired
	private TaskScheduler taskScheduler;

	// Приветствие при команде старт
	protected void startCommandReceived(long chatId, String name) {

		String answer1 = WELCOME_MESSAGE;
		String answer2 = GUIDE_MESSAGE;
		log.info("Зашел пользователь " + name);

		messageSender.sendMessage(chatId, answer1);
		messageSender.sendMessage(chatId, answer2);

		scheduleFollowUpMessage(chatId);
	}

	// Регистрация и запись пользователя чата в БД
	public void registerUser(Message msg) {

		if (userRepository.findById(msg.getChatId()).isEmpty()) {

			var chatId = msg.getChatId();
			var chat = msg.getChat();

			User user = new User();

			user.setChatId(chatId);
			user.setFirstName(chat.getFirstName());
			user.setLastName(chat.getLastName());
			user.setUserName(chat.getUserName());
			user.setRegisteredAt(new Timestamp(System.currentTimeMillis()));

			userRepository.save(user);
			log.info("Пользователь сохранен: " + user);
		}
	}

	// Отправка сообщения через 4 минуты после регистрации
	private void scheduleFollowUpMessage(long chatId) {
		Instant fourMinutesLater = Instant.now().plusSeconds(4 * 60);
		taskScheduler.schedule(() -> {
			log.info("Отправка напоминания пользователю: {}", chatId);
			messageSender.sendMessage(chatId, FOLLOW_UP_MESSAGE);
		}, fourMinutesLater);
	}
}
