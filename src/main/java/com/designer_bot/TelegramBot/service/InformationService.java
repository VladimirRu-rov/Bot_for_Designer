package com.designer_bot.TelegramBot.service;


import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.designer_bot.TelegramBot.utils.KeyboardProvided;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class InformationService {

	private static final String CONSULTATING = "Стоимость услуги: Бесплатно.\n\n" +
		"Мы работаем с вами как партнёры: изучаем проект, ставим цели, подбираем формат и оцениваем бюджет. " +
		"После нашей встречи вы будете уверены в том, какие решения принесут результат и куда стоит вкладывать ресурсы.\n\n" +
		"Для проведения консультации оставьте заявку в моем боте, и я вам обязательно напишу.";

	private static final String LOGO = "Стоимость услуги: от 12000 руб. / до 10 дней\n\n" +
		"Создадим логотип, который:\n\n" +
		"• выделит ваш бизнес среди конкурентов;\n" +
		"• запомнится клиентам;\n" +
		"• будет работать на ваш имидж 24/7.\n\n" +
		"Подходит для:\n" +
		"• стартапов и компаний;\n" +
		"• продвижения продукта;\n" +
		"• анонса событий;\n" +
		"• визиток и фирменных материалов.\n\n" +
		"Для проведения консультации оставьте заявку в моем боте, и я вам обязательно напишу.";

	private static final String CORPORATE_IDENTITY = "Стоимость услуги: от 65000 руб. / до 4х недель.\n\n" +
		"Создадим полную визуальную систему вашего бренда:\n\n" +
		"• логотип;\n" +
		"• цветовую палитру;\n" +
		"• шрифты;\n" +
		"• графические элементы и паттерны;\n" +
		"• оформление упаковки;\n" +
		"• дизайн для соцсетей;\n" +
		"• базовый брендбук.\n\n" +
		"Всё — в едином стиле, который выделит вас на рынке!\n\n" +
		"Для проведения консультации оставьте заявку в моем боте, и я вам обязательно напишу.";

	private static final String SOCIAL_NETWORK = "Стоимость услуги: от 15000 руб. / до 2х недель.\n\n" +
		"Оформим ваш профиль в едином стиле:\n\n" +
		"• стильные обложки;\n" +
		"• универсальные шаблоны постов;\n" +
		"• гармоничная лента;\n" +
		"• креативные сторис.\n\n" +
		"Результат — профессиональный вид, который привлекает внимание и укрепляет имидж!\n\n" +
		"Для проведения консультации оставьте заявку в моем боте, и я вам обязательно напишу.";

	private static final String PRESENTATION = "Стоимость услуги: от 700 руб. / 1 слайд\n\n" +
		"Создадим структурированный документ в фирменном стиле:\n\n" +
		"• чёткая логика изложения;\n" +
		"• единый дизайн-код бренда;\n" +
		"• наглядная подача информации;\n" +
		"• профессиональная верстка.\n\n" +
		"Ваш продукт или услуга будут представлены максимально понятно и выгодно!\n\n" +
		"Для проведения консультации оставьте заявку в моем боте, и я вам обязательно напишу.";

	@Autowired
	KeyboardProvided keyboardProvided;
	@Autowired
	MessageSender messageSender;

	public void consultationMessage(long chatId) {
		log.info("Пользователь chatId={} зашел в метод consultationMessage", chatId);

		messageSender.sendMessage(chatId, CONSULTATING);
		keyboardProvided.serviceButton(chatId);
	}

	public void informationAboutLogo(long chatId) {
		log.info("Пользователь chatId={} зашел в метод informationAboutLogo", chatId);
		messageSender.sendMessage(chatId, LOGO);

		keyboardProvided.serviceButton(chatId);
	}

	public void informationAboutCorporateIdentity(long chatId) {
		log.info("Пользователь chatId={} зашел в метод informationAboutCorporateIdentity", chatId);
		messageSender.sendMessage(chatId, CORPORATE_IDENTITY);

		keyboardProvided.serviceButton(chatId);
	}

	public void informationAboutSocialNetwork(long chatId) {
		log.info("Пользователь chatId={} зашел в метод informationAboutSocialNetwork", chatId);
		messageSender.sendMessage(chatId, SOCIAL_NETWORK);

		keyboardProvided.serviceButton(chatId);
	}

	public void informationAboutPresentations(long chatId) {
		log.info("Пользователь chatId={} зашел в метод informationAboutPresentations", chatId);
		messageSender.sendMessage(chatId, PRESENTATION);

		keyboardProvided.serviceButton(chatId);
	}
}

