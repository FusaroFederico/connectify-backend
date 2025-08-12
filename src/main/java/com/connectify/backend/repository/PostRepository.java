package com.connectify.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.connectify.backend.entity.Post;
import com.connectify.backend.entity.User;

public interface PostRepository extends JpaRepository<Post, Long> {
	
	// trova tutti i post di un utente specifico con paginazione
	Page<Post> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
	
	// trova tutti i post con paginazione
	Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);

	// verifica l'esistenza di un post con id e userId specifici
	boolean existsByIdAndUserId(Long postId, Long userId);
}
