package com.designer_bot.TelegramBot.validate;

import com.designer_bot.TelegramBot.config.BotConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;

import java.util.Comparator;
import java.util.List;

@Service
public class ValidateCommandHandler {

	@Autowired
	private BotConfig config;


	public boolean isOwner(long chatId) {
		return config.getOwnerId() == chatId;
	}

	public String validateBroadcastText(String text) {
		if (text == null || text.isBlank()) {
			return "Сообщение пустое. Используйте: /send <текст>";
		}
		return null;
	}

	public String validatePhotos(List<PhotoSize> photos) {
		if (photos == null || photos.isEmpty()) {
			return "Фото не распознано.";
		}
		return null;
	}

	public String cleanCaption(String caption) {
		if (caption == null || caption.trim().isEmpty()) {
			return null;
		}
		return caption.trim().replaceFirst("^/send\\s*", "").trim();
	}

	public String getLargestPhotoFileId(List<PhotoSize> photos) {
		return photos.stream()
			.max(Comparator.comparing(PhotoSize::getFileSize))
			.map(PhotoSize::getFileId)
			.orElseThrow(() -> new IllegalArgumentException("Фото не содержит данных"));
	}
}

