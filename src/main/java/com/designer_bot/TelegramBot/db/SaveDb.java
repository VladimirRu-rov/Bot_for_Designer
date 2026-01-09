package com.designer_bot.TelegramBot.db;

import com.designer_bot.TelegramBot.model.Applications;
import com.designer_bot.TelegramBot.repository.ApplicationsRepository;
import com.designer_bot.TelegramBot.validate.ValidateApplication;
import com.vdurmont.emoji.EmojiParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SaveDb {

	private final ApplicationsRepository applicationsRepository;
	private final ValidateApplication validateApplication;

	public void saveUserName(long chatId, String name) {

		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);
		Applications app;


		if (appOpt.isPresent()) {
			app = appOpt.get();
		} else {
			app = new Applications();
			app.setCreatedAt(new Timestamp(System.currentTimeMillis()));
			app.setChatId(chatId);
		}

		String validateName = validateApplication.validateName(chatId, name);
		if (validateName == null) {
			throw new IllegalArgumentException("Невалидное имя для chatId: " + chatId);
		}

		app.setUserName(EmojiParser.parseToUnicode(name));
		applicationsRepository.save(app);

		log.info("Сохранили имя: {}", app.getUserName());
	}

	public void savePhoneNumber(long chatId, String phoneNumber) {
		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);
		if (appOpt.isEmpty()) {
			log.info("Заявка для чата {} не найдена", chatId);
			return;
		}
		Applications app = appOpt.get();

		String formattedPhone = validateApplication.validateAndFormatPhone(chatId, phoneNumber);
		if (formattedPhone == null) {
			throw new IllegalArgumentException("Невалидный номер для chatId: " + chatId);
		}

		app.setPhone(EmojiParser.parseToUnicode(formattedPhone));
		applicationsRepository.save(app);

		log.info("Сохранили номер: {}", app.getPhone());
	}

	public void saveEmail(long chatId, String email) {
		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);
		if (appOpt.isEmpty()) {
			log.info("Заявка для чата {} не найдена", chatId);
			return;
		}
		Applications app = appOpt.get();

		String validatedContact = validateApplication.validateEmail(chatId, email);

		if (validatedContact == null) {
			log.warn("Валидация контакта не пройдена для chatId={}", chatId);
			throw new IllegalArgumentException("Невалидный номер для chatId: " + chatId);
		}

		app.setEmailOrTgLogin(EmojiParser.parseToUnicode(validatedContact));
		applicationsRepository.save(app);

		log.info("Сохранили контакт: {}", app.getEmailOrTgLogin());
	}

	public void saveDescription(long chatId, String description) {
		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);
		if (appOpt.isEmpty()) {
			log.info("Заявка для чата {} не найдена", chatId);
			return;
		}
		Applications app = appOpt.get();

		String validatedDescription = validateApplication.validateDescription(chatId, description);

		if (validatedDescription == null) {
			log.warn("Валидация описания не пройдена для chatId={}", chatId);
			throw new IllegalArgumentException("Невалидное описание для chatId: " + chatId);
		}

		app.setDescription(EmojiParser.parseToUnicode(validatedDescription));
		applicationsRepository.save(app);

		log.info("Сохранили: {}", app.getDescription());
	}

	public void saveEndTime(long chatId, String endTime) {
		Optional<Applications> appOpt = applicationsRepository.findByChatId(chatId);
		if (appOpt.isEmpty()) {
			log.info("Заявка для чата {} не найдена", chatId);
			return;
		}
		Applications app = appOpt.get();

		LocalDate validatedEndDate = validateApplication.validateEndTime(chatId, endTime);

		if (validatedEndDate == null) {
			log.warn("Валидация даты окончания не пройдена для chatId={}", chatId);
			throw new IllegalArgumentException("Невалидная дата для chatId: " + chatId);
		}

		app.setEndDate(validatedEndDate);
		applicationsRepository.save(app);

		log.info("Сохранили: {}", app.getEndDate());
	}
}

