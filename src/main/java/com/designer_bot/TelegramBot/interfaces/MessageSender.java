package com.designer_bot.TelegramBot.interfaces;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.chatmember.ChatMember;

public interface MessageSender {
	void executeMessage(SendMessage message);

	void sendMessage(long chatId, String textToSend);

	void sendMessageToMe(String text);

	void prepareAndSendMessage(long chatId, String textToSend);

	void sendPdfFile(long chatId);

	ChatMember getChatMember(long userId, String channelUsername);

	void checkUserSubscription(long chatId);

	void executePhoto(SendPhoto sendPhoto);

	void checkUserSubscriptionWebSite(long chatId);
}
