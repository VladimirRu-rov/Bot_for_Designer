package com.designer_bot.TelegramBot.service;


import com.designer_bot.TelegramBot.enums.UserState;
import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.designer_bot.TelegramBot.model.Applications;
import com.designer_bot.TelegramBot.repository.ApplicationsRepository;
import com.designer_bot.TelegramBot.utils.KeyboardProvided;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

	private static final String FIRST_QUESTION = "Напишите Ваше ФИО";
	private static final String SECOND_QUESTION = "Напишите ваш номер телефона";
	private static final String THIRD_QUESTION = "Напишите ваш email или логин ТГ";
	private static final String FOURTH_QUESTION = "Опишите заявку";
	private static final String FIFTH_QUESTION = "Напишите окончание работы в формате День.Месяц.Год";
	@Autowired
	ApplicationsRepository applicationsRepository;
	@Autowired
	KeyboardProvided keyboardProvided;
	@Autowired
	MessageSender messageSender;
	@Autowired
	UserStateService userStateService;

	// Приватный метод для отправки вопроса
	private void sendQuestion(long chatId, String text, UserState state) {
		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(chatId));
		message.setText(text);
		message.setReplyMarkup(keyboardProvided.createBackCancelKeyboard());

		messageSender.executeMessage(message);
		userStateService.userStates.put(chatId, state);
		log.debug("Отправлено вопрос для chatId={}, состояние установлено: {}", chatId, state);

	}

	public void firstQuestion(long chatId) {
		log.info("Запущен firstQuestion для chatId={}", chatId);
		sendQuestion(chatId, FIRST_QUESTION, UserState.USER_NAME);
	}

	public void secondQuestion(long chatId) {
		sendQuestion(chatId, SECOND_QUESTION, UserState.PHONE_NUMBER);
	}

	public void thirdQuestion(long chatId) {
		sendQuestion(chatId, THIRD_QUESTION, UserState.EMAIL);
	}

	public void fourthQuestion(long chatId) {
		sendQuestion(chatId, FOURTH_QUESTION, UserState.DESCRIPTION);
	}

	public void fifthQuestion(long chatId) {
		sendQuestion(chatId, FIFTH_QUESTION, UserState.ENDTIME);
	}

	public void MessageFinishApplication(long chatId) {
		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);

		if (appOpt.isEmpty()) {
			log.info("Заявка для чата {} не найдена", chatId);
			return;
		}

		Applications app = appOpt.get();
		String textFinish = "✅ Анкета заполнена:\n\n" +
			"Ваше ФИО: " + (app.getUserName() != null ? app.getUserName() : "не указано") + "\n" +
			"Ваш номер телефона: " + (app.getPhone() != null ? app.getPhone() : "не указано") + "\n" +
			"Ваш Email или логин ТГ: " + (app.getEmailOrTgLogin() != null ? app.getEmailOrTgLogin() : "не указано") +
			"\n" +
			"Описание заявки: " + (app.getDescription() != null ? app.getDescription() : "не указано") + "\n" +
			"Дата окончания работы: " +
			(app.getEndDate() != null
				? app.getEndDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
				: "не указано") + ".";

		messageSender.sendMessage(chatId, textFinish);
		messageSender.sendMessageToMe(textFinish);
		userStateService.userStates.remove(chatId);
		keyboardProvided.buttonMainMenu(chatId);

	}

	public void cancelApplication(long chatId) {
		userStateService.userStates.remove(chatId);
		messageSender.sendMessage(chatId, "Заполнение заявки отменено.");
		keyboardProvided.buttonMainMenu(chatId);
	}

	public void showAllApplications(long chatId) {
		List<Applications> applicationList = applicationsRepository.findAll();

		LocalDate now = LocalDate.now();
		applicationList.stream()
			.filter(app -> app.getEndDate() != null && app.getEndDate().isAfter(now.minusDays(1)))
			.forEach(app -> {
				String textFinish = "✅ Заявка:\n\n" +
					"Ваше ФИО: " + (app.getUserName() != null ? app.getUserName() : "не указано") + "\n" +
					"Ваш номер телефона: " + (app.getPhone() != null ? app.getPhone() : "не указано") + "\n" +
					"Ваш Email или логин ТГ: " +
					(app.getEmailOrTgLogin() != null ? app.getEmailOrTgLogin() : "не указано") +
					"\n" +
					"Описание заявки: " + (app.getDescription() != null ? app.getDescription() : "не указано") + "\n" +
					"Дата окончания работы: " + app.getEndDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

				messageSender.sendMessage(chatId, textFinish);
			});
	}

	public void showMyApplications(long chatId) {
		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);

		if (appOpt.isEmpty()) {
			log.info("Заявка для чата {} не найдена", chatId);
			return;
		}

		Applications app = appOpt.get();
		String textFinish = "✅ Заявка:\n\n" +
			"Ваше ФИО: " + (app.getUserName() != null ? app.getUserName() : "не указано") + "\n" +
			"Ваш номер телефона: " + (app.getPhone() != null ? app.getPhone() : "не указано") + "\n" +
			"Ваш Email или логин ТГ: " +
			(app.getEmailOrTgLogin() != null ? app.getEmailOrTgLogin() : "не указано") +
			"\n" +
			"Описание заявки: " + (app.getDescription() != null ? app.getDescription() : "не указано") + "\n" +
			"Дата окончания работы: " + app.getEndDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

		messageSender.sendMessage(chatId, textFinish);
	}

	public void previousQuestion(long chatId) {
		UserState currentState = userStateService.userStates.get(chatId);

		if (currentState == null) {
			return;
		}

		switch (currentState) {
			case PHONE_NUMBER:
				firstQuestion(chatId);
				userStateService.userStates.put(chatId, UserState.USER_NAME);
				break;

			case EMAIL:
				secondQuestion(chatId);
				userStateService.userStates.put(chatId, UserState.PHONE_NUMBER);
				break;

			case DESCRIPTION:
				thirdQuestion(chatId);
				userStateService.userStates.put(chatId, UserState.EMAIL);
				break;

			case ENDTIME:
				fourthQuestion(chatId);
				userStateService.userStates.put(chatId, UserState.DESCRIPTION);
				break;

			default:
				messageSender.sendMessage(chatId, "Вы уже в начале формы.");
				break;
		}
	}

}

