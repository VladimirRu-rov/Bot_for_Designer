package com.designer_bot.TelegramBot.enums;

import java.util.Arrays;

public enum BotCommands {
	START("/start", "start"),
	SERVICES("Услуги", "services"),
	LOGO("Логотип", "service_logo"),
	CORPORATE_IDENTITY("Фирменный стиль", "service_corporate_identity"),
	CONSULTATION("Консультация", "service_consultation"),
	SOCIAL_NETWORKS("Оформление социальных сетей", "service_social_networks"),
	PRESENTATIONS("Презентации / Коммерческие предложения", "service_presentations"),
	APPLY("Создать заявку", "create_application"),
	EDIT_APPLICATION("Редактировать заявку", "edit_application"),
	SHOW_APPLICATION("Показать все заявки", "show_all_applications"),
	SHOW_MY_APPLICATION("Моя заявка", "show_my_application"),
	ABOUT_ME("Ознакомиться с моими работами", "about_me"),
	GET_PDF("Получить PDF", "get_pdf"),
	CHECK_SUBSCRIPTION("Проверить подписку", "check_subscription"),
	BACK_QUESTION("Назад", "back_question"),
	CANCEL_APPLICATION("Отмена", "cancel_application"),
	WEBSITE("Проверить подписку", "open_website"),
	MAIN_MENU("Главное меню", "back_to_main_menu");

	private final String commandText;
	private final String callbackData;

	BotCommands(String commandText, String callbackData) {
		this.commandText = commandText;
		this.callbackData = callbackData;
	}

	public static BotCommands fromText(String text) {
		return Arrays.stream(values())
			.filter(cmd -> cmd.commandText.equals(text))
			.findFirst()
			.orElse(null);
	}

	public static BotCommands fromCallbackData(String data) {
		return Arrays.stream(values())
			.filter(cmd -> cmd.callbackData != null && cmd.callbackData.equals(data))
			.findFirst()
			.orElse(null);
	}

}
