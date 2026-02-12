package com.sakura;

public class Song {
	// フィールドを追加
	private String mvUrl;

	// Getter/Setterを追加（またはLombokの@Dataがあれば自動）
	public String getMvUrl() { return mvUrl; }
	public void setMvUrl(String mvUrl) { this.mvUrl = mvUrl; }
}
