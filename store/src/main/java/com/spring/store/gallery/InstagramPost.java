package com.spring.store.gallery;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// an Instagram post shown on the Gallery page (table instagram)
@Entity
@Table(name = "instagram")
public class InstagramPost {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	// e.g. https://www.instagram.com/p/ABC123xyz/ (a post or reel link)
	private String link;

	protected InstagramPost() {
		// required by JPA
	}

	public InstagramPost(String link) {
		this.link = link;
	}

	public Integer getId() {
		return id;
	}

	public String getLink() {
		return link;
	}

}
