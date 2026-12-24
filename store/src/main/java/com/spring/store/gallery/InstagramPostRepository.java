package com.spring.store.gallery;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InstagramPostRepository extends JpaRepository<InstagramPost, Integer> {

	List<InstagramPost> findAllByOrderByIdAsc();

}
