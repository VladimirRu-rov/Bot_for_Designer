package com.designer_bot.TelegramBot.utils;

import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.designer_bot.TelegramBot.model.Applications;
import com.designer_bot.TelegramBot.repository.ApplicationsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Slf4j
@Component
public class KeyboardProvided {

	@Autowired
	ApplicationsRepository applicationsRepository;

	@Autowired
	MessageSender messageSender;

	// Метод клавиатуры в главном меню
	public void buttonMainMenu(long chatId) {
		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);
		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(chatId));
		message.setText("Выберите действие:");

		InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
		List<List<InlineKeyboardButton>> rows = new ArrayList<>();

		List<InlineKeyboardButton> row1 = List.of(
			createButton("Посмотреть сайт", "open_website") // вместо URL
		);
		rows.add(row1);

		List<InlineKeyboardButton> row2 = List.of(
			createButton("Услуги", "services"),
			createButton(appOpt.isEmpty() ? "Создать заявку" : "Редактировать заявку",
				appOpt.isEmpty() ? "create_application" : "edit_application")
		);
		rows.add(row2);

		if (appOpt.isPresent()) {
			rows.add(List.of(createButton("Моя заявка", "show_my_application")));
		}

		rows.add(List.of(
			createButton("Мои работы", "about_me"),
			createButton("Получить PDF", "get_pdf")
		));

		markup.setKeyboard(rows);
		message.setReplyMarkup(markup);
		messageSender.executeMessage(message);
	}

	public void serviceButton(long chatId) {
		log.info("Пользователь chatId={} зашел в метод sendServiceMessage", chatId);
		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(chatId));
		message.setText("Выберите услугу для ознакомления");

		InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
		List<List<InlineKeyboardButton>> rows = new ArrayList<>();

		List<InlineKeyboardButton> row1 = List.of(
			createButton("Консультация", "service_consultation"),
			createButton("Логотип", "service_logo"),
			createButton("Фирменный стиль", "service_corporate_identity")
		);
		rows.add(row1);

		List<InlineKeyboardButton> row2 = List.of(
			createButton("Оформление социальных сетей", "service_social_networks")
		);
		rows.add(row2);

		List<InlineKeyboardButton> row3 = List.of(
			createButton("Презентации / Коммерческие предложения", "service_presentations")
		);
		rows.add(row3);

		List<InlineKeyboardButton> row4 = List.of(
			createButton("Главное меню", "back_to_main_menu")
		);
		rows.add(row4);

		markup.setKeyboard(rows);
		message.setReplyMarkup(markup);
		messageSender.executeMessage(message);

	}

	public InlineKeyboardMarkup createBackCancelKeyboard() {
		InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
		List<List<InlineKeyboardButton>> rows = new ArrayList<>();

		List<InlineKeyboardButton> row = new ArrayList<>();
		row.add(createButton("Назад", "back_question"));
		row.add(createButton("Отмена", "cancel_application"));
		rows.add(row);

		markup.setKeyboard(rows);
		return markup;
	}

	public void sendSubscriptionInfo(long chatId) {
		String text = "Чтобы получить PDF, подпишитесь на нашу группу в TG:" + "\n" +
			"https://t.me/bot_test_vk" + "\n" +
			"(нажмите, чтобы перейти)" + "\n\n" +
			"После подписки нажмите кнопку нижу.";

		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(chatId));
		message.setText(text);
		InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
		InlineKeyboardButton button = new InlineKeyboardButton("✅ Проверить подписку");
		InlineKeyboardButton button1 = new InlineKeyboardButton("Назад");
		button.setCallbackData("check_subscription");
		button1.setCallbackData("back_to_main_menu");
		markup.setKeyboard(List.of(List.of(button, button1)));
		message.setReplyMarkup(markup);

		messageSender.executeMessage(message);
	}

	public void AboutMe(long chatId) {
		SendMessage message = new SendMessage();
		message.setChatId(String.valueOf(chatId));
		message.setText("Перейдите на мой сайт:");

		InlineKeyboardButton urlButton = new InlineKeyboardButton("Открыть сайт");
		urlButton.setUrl("https://t.me/bot_test_vk");
		InlineKeyboardButton backButton = new InlineKeyboardButton("Назад");
		backButton.setCallbackData("back_to_main_menu");

		List<InlineKeyboardButton> row1 = List.of(urlButton);
		List<InlineKeyboardButton> row2 = List.of(backButton);

		List<List<InlineKeyboardButton>> keyboard = List.of(row1, row2);

		InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
		markup.setKeyboard(keyboard);

		message.setReplyMarkup(markup);
		messageSender.executeMessage(message);
	}

	private InlineKeyboardButton createButton(String text, String callbackData) {
		InlineKeyboardButton button = new InlineKeyboardButton(text);
		button.setCallbackData(callbackData);
		return button;
	}

}
