package com.designer_bot.TelegramBot.validate;

import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Slf4j
@Service
public class ValidateApplication {

	private static final DateTimeFormatter FORMatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
	private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
	@Autowired
	MessageSender messageSender;

	public String validateName(long chatId, String name) {
		String cleanedName = name != null ? name.trim() : "";

		if (cleanedName.isEmpty()) {
			messageSender.sendMessage(chatId, "Имя не может быть пустым. " +
				"Пожалуйста, укажите ваше полное имя.");
			return null;
		}

		if (cleanedName.length() < 2) {
			messageSender.sendMessage(chatId, "Имя слишком короткое. " +
				"Пожалуйста, введите минимум 2 символа.");
			return null;
		}

		if (!cleanedName.matches(".*[a-zA-Za-яА-Я].*")) {
			messageSender.sendMessage(chatId, "Имя должно содержать хотя бы одну букву. " +
				"Пожалуйста, проверьте ввод.");

			return null;
		}

		return cleanedName;
	}

	public String validateAndFormatPhone(long chatId, String phoneNumber) {
		String cleanedNumber = (phoneNumber != null)
			? phoneNumber.trim().replaceAll("\\s+", "")
			: "";

		// Проверка на пустоту
		if (cleanedNumber.isEmpty()) {
			messageSender.sendMessage(chatId,
				"Номер телефона не может быть пустым. Пожалуйста, введите номер.");
			return null;
		}

		// Минимальная длина
		if (cleanedNumber.length() < 10) {
			messageSender.sendMessage(chatId,
				"Номер слишком короткий. Введите минимум 10 цифр " +
					"(например, 89991234567 или +79991234567).");
			return null;
		}

		try {
			Phonenumber.PhoneNumber parsedNumber;
			if (cleanedNumber.startsWith("+")) {
				parsedNumber = phoneUtil.parse(cleanedNumber, "");
			} else {
				parsedNumber = phoneUtil.parse(cleanedNumber, "RU");
			}

			// Проверка валидности номера
			if (!phoneUtil.isValidNumber(parsedNumber)) {
				messageSender.sendMessage(chatId,
					"Некорректный номер телефона. Проверьте:\n" +
						"- Наличие только цифр и знака '+'\n" +
						"- Правильный формат (например, +79991234567 или 89991234567)");
				return null;
			}

			// Форматирование в международный формат
			return phoneUtil.format(parsedNumber, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL);

		} catch (NumberParseException e) {
			messageSender.sendMessage(chatId,
				"Не удалось распознать номер. Пожалуйста, введите в формате:\n" +
					"- С кодом страны: +79991234567\n" +
					"- Или без: 89991234567");
			return null;
		} catch (Exception e) {
			messageSender.sendMessage(chatId,
				"Произошла ошибка при обработке номера. Попробуйте ещё раз.");
			return null;
		}
	}

	public String validateEmail(long chatId, String input) {
		if (input == null || input.trim().isEmpty()) {
			messageSender.sendMessage(chatId,
				"Поле не может быть пустым. Пожалуйста, введите email или Telegram‑логин.");
			return null;
		}

		String cleanedInput = input.trim();

		// Проверка на Telegram‑логин (@username)
		if (cleanedInput.startsWith("@")) {
			String tgLogin = cleanedInput.substring(1);

			if (tgLogin.length() >= 5 && tgLogin.length() <= 32 &&
				tgLogin.matches("^[a-zA-Z0-9_]+$")) {
				return "@" + tgLogin; // корректный TG‑логин
			} else {
				messageSender.sendMessage(chatId,
					"Некорректный Telegram‑логин. Требования:\n" +
						"• Длина: 5–32 символа\n" +
						"• Допустимы: латинские буквы, цифры, символ _\n" +
						"Пример: @vknnsv_vv");
				return null;
			}
		}

		// Проверка на email
		String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" +
			"(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";

		if (cleanedInput.matches(emailRegex)) {
			return cleanedInput; // корректный email
		}

		// Если ни email, ни TG‑логин не подошли
		messageSender.sendMessage(chatId,
			"Некорректный формат данных. Ожидалось:\n" +
				"• Telegram‑логин (начинается с @, например: @username)\n" +
				"• Email (например: user@example.com)\n\n" +
				"Пожалуйста, введите заново.");
		return null;
	}

	public String validateDescription(long chatId, String description) {
		String cleanedDescription = (description != null) ? description.trim() : "";

		// Проверка на пустоту
		if (cleanedDescription.isEmpty()) {
			messageSender.sendMessage(chatId,
				"Описание заявки не может быть пустым.\n" +
					"Пожалуйста, расскажите подробнее о вашей задаче.");
			return null;
		}

		// Минимальная длина
		if (cleanedDescription.length() < 4) {
			messageSender.sendMessage(chatId,
				"Описание слишком короткое. Пожалуйста, напишите подробнее (минимум 4 символа).\n" +
					"Расскажите:\n" +
					"- Что нужно сделать\n" +
					"- Какие есть пожелания\n" +
					"- Сроки выполнения");
			return null;
		}

		return cleanedDescription;
	}

	public LocalDate validateEndTime(long chatId, String endTime) {
		String cleanedInput = (endTime != null) ? endTime.trim() : "";

		// Проверка на пустоту
		if (cleanedInput.isEmpty()) {
			messageSender.sendMessage(chatId,
				"Дата окончания работы не может быть пустой. " +
					"Пожалуйста, укажите дату в формате: День.Месяц.Год (например, 25.12.2025)");
			return null;
		}

		// Проверка формата через regex
		if (!cleanedInput.matches("\\d{1,2}\\.\\d{1,2}\\.\\d{4}")) {
			messageSender.sendMessage(chatId,
				"Неверный формат даты. " +
					"Используйте формат: День.Месяц.Год\n" +
					"Пример: 25.12.2025\n" +
					"Убедитесь, что:\n" +
					"- День: 1–31\n" +
					"- Месяц: 1–12\n" +
					"- Год: 4 цифры");
			return null;
		}

		try {
			LocalDate endDate = LocalDate.parse(cleanedInput, FORMatter);

			// Проверка, что дата не в прошлом
			if (endDate.isBefore(LocalDate.now())) {
				messageSender.sendMessage(chatId,
					"Дата окончания не может быть в прошлом. " +
						"Пожалуйста, укажите будущую дату.");
				return null;
			}

			return endDate;

		} catch (DateTimeParseException e) {
			messageSender.sendMessage(chatId,
				"Невозможно распознать дату. " +
					"Проверьте формат: День.Месяц.Год\n" +
					"Пример правильного ввода: 25.12.2025");
			return null;
		} catch (Exception e) {
			messageSender.sendMessage(chatId,
				"Произошла ошибка при обработке даты. Пожалуйста, попробуйте ещё раз.");
			return null;
		}
	}
}


