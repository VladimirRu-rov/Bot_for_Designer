package com.designer_bot.TelegramBot.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.sql.Timestamp;
import java.time.LocalDate;

@Data
@Entity(name = "applications_table")
public class Applications {

	@Id
	Long chatId;

	@Column
	String UserName;

	@Column
	String phone;
	@Column
	String emailOrTgLogin;
	@Column
	LocalDate endDate;
	@Column
	String description;
	@Column
	Timestamp createdAt;
}
