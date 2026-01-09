package com.designer_bot.TelegramBot.service;

import com.designer_bot.TelegramBot.db.SaveDb;
import com.designer_bot.TelegramBot.enums.UserState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class UserStateService {

	protected final ConcurrentHashMap<Long, UserState> userStates = new ConcurrentHashMap<>();
	@Autowired
	SaveDb saveDb;
	@Autowired
	ApplicationService applicationService;

	public void handleUserInput(long chatId, String text, UserState state) {
		switch (state) {
			case USER_NAME:
				saveDb.saveUserName(chatId, text);
				applicationService.secondQuestion(chatId);
				break;
			case PHONE_NUMBER:
				saveDb.savePhoneNumber(chatId, text);
				applicationService.thirdQuestion(chatId);
				break;
			case EMAIL:
				saveDb.saveEmail(chatId, text);
				applicationService.fourthQuestion(chatId);
				break;
			case DESCRIPTION:
				saveDb.saveDescription(chatId, text);
				applicationService.fifthQuestion(chatId);
				break;
			case ENDTIME:
				saveDb.saveEndTime(chatId, text);
				applicationService.MessageFinishApplication(chatId);
				break;
			default:
				log.warn("Неизвестное состояние: chatId={}, state={}", chatId, state);
				break;
		}
	}
}
