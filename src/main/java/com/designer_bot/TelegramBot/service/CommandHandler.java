package com.designer_bot.TelegramBot.service;


import com.designer_bot.TelegramBot.enums.BotCommands;
import com.designer_bot.TelegramBot.interfaces.MessageSender;
import com.designer_bot.TelegramBot.utils.KeyboardProvided;
import com.designer_bot.TelegramBot.validate.ValidateCommandHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommandHandler {

	@Autowired
	private final ApplicationService applicationService;
	private final InformationService informationService;
	private final KeyboardProvided keyboardProvided;

	@Autowired
	MessageSender messageSender;

	@Autowired
	ValidateCommandHandler validateCommandHandler;

	@Autowired
	BroadcastService broadcastService;

	@Autowired
	UserRegistrationService userRegistrationService;

	protected void handleTextCommand(long chatId, BotCommands command, Update update) {

		switch (command) {
			case START -> handleStartCommand(chatId, update);
			case SERVICES -> keyboardProvided.serviceButton(chatId);
			case LOGO -> informationService.informationAboutLogo(chatId);
			case APPLY, EDIT_APPLICATION -> handleApplyCommand(chatId);
			case SHOW_APPLICATION -> handleShowAllApplications(chatId);
			case SHOW_MY_APPLICATION -> applicationService.showMyApplications(chatId);
			case ABOUT_ME -> keyboardProvided.AboutMe(chatId);
			case CORPORATE_IDENTITY -> informationService.informationAboutCorporateIdentity(chatId);
			case CONSULTATION -> informationService.consultationMessage(chatId);
			case SOCIAL_NETWORKS -> informationService.informationAboutSocialNetwork(chatId);
			case PRESENTATIONS -> informationService.informationAboutPresentations(chatId);
			case GET_PDF -> keyboardProvided.sendSubscriptionInfo(chatId);
			case CHECK_SUBSCRIPTION -> messageSender.checkUserSubscription(chatId);
			case WEBSITE -> messageSender.checkUserSubscriptionWebSite(chatId);
			case MAIN_MENU -> keyboardProvided.buttonMainMenu(chatId);
			case CANCEL_APPLICATION -> applicationService.cancelApplication(chatId);
			case BACK_QUESTION -> applicationService.previousQuestion(chatId);
			default ->
				messageSender.prepareAndSendMessage(chatId, "Прости, я пока что не умею работать с такой командой");
		}
	}

	private void handleStartCommand(long chatId, Update update) {
		userRegistrationService.registerUser(update.getMessage());
		userRegistrationService.startCommandReceived(chatId, update.getMessage().getChat().getFirstName());
		keyboardProvided.buttonMainMenu(chatId);
	}

	private void handleApplyCommand(long chatId) {
		applicationService.firstQuestion(chatId);
		log.info("Пользователь начал создавать заявку");
	}

	private void handleShowAllApplications(long chatId) {
		applicationService.showAllApplications(chatId);
		log.info("Пользователь просмотрел свою заявку");
	}

	protected void handleSendMessageToAll(long chatId, String text) {
		if (!validateCommandHandler.isOwner(chatId)) {
			messageSender.prepareAndSendMessage(chatId, "У вас нет прав на рассылку.");
			return;
		}

		String error = validateCommandHandler.validateBroadcastText(text);
		if (error != null) {
			messageSender.prepareAndSendMessage(chatId, error);
			return;
		}

		log.info("Запуск рассылки от chatId={}: '{}'", chatId, text);
		broadcastService.sendMessageToAll(text);
		messageSender.prepareAndSendMessage(chatId, "✅ Рассылка завершена. Сообщение отправлено всем пользователям.");
		keyboardProvided.buttonMainMenu(chatId);
	}

	public void handleSendPhotoCommand(Message message) {
		long chatId = message.getChatId();
		List<PhotoSize> photos = message.getPhoto();
		String caption = message.getCaption();

		String photoError = validateCommandHandler.validatePhotos(photos);
		if (photoError != null) {
			messageSender.prepareAndSendMessage(chatId, photoError);
			return;
		}

		try {
			String fileId = validateCommandHandler.getLargestPhotoFileId(photos);
			String cleanCaption = validateCommandHandler.cleanCaption(caption);

			broadcastService.sendPhotoToAll(fileId, cleanCaption);
			messageSender.prepareAndSendMessage(chatId, "✅ Рассылка фото завершена.");
			keyboardProvided.buttonMainMenu(chatId);
		} catch (IllegalArgumentException e) {
			messageSender.prepareAndSendMessage(chatId, "Ошибка при обработке фото: " + e.getMessage());
		}
	}
}
