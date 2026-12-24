package com.spring.store.gallery;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// a YouTube video shown on the Gallery page (table youtube)
@Entity
@Table(name = "youtube")
public class YoutubeVideo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// e.g. https://www.youtube.com/watch?v=..., https://youtu.be/... or a /shorts/ link
	private String link;

	protected YoutubeVideo() {
		// required by JPA
	}

	public YoutubeVideo(String link) {
		this.link = link;
	}

	public Integer getId() {
		return id;
	}

	public String getLink() {
		return link;
	}

}
