package com.spring.store.gallery;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Instagram and YouTube links for the Gallery page, in id order (read-only: add rows with SQL)
@RestController
public class GalleryLinksResource {

	private final InstagramPostRepository instagramRepository;
	private final YoutubeVideoRepository youtubeRepository;

	public GalleryLinksResource(InstagramPostRepository instagramRepository, YoutubeVideoRepository youtubeRepository) {
		this.instagramRepository = instagramRepository;
		this.youtubeRepository = youtubeRepository;
	}

	@GetMapping("/instagram")
	public List<InstagramPost> getInstagramPosts() {
		return instagramRepository.findAllByOrderByIdAsc();
	}

	@GetMapping("/youtube")
	public List<YoutubeVideo> getYoutubeVideos() {
		return youtubeRepository.findAllByOrderByIdAsc();
	}

}
