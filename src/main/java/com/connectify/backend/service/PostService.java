package com.connectify.backend.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.connectify.backend.dto.PostCreateRequest;
import com.connectify.backend.dto.PostResponse;
import com.connectify.backend.dto.PostUpdateRequest;
import com.connectify.backend.entity.Post;
import com.connectify.backend.entity.User;
import com.connectify.backend.exception.PostNotFoundException;
import com.connectify.backend.repository.PostRepository;
import com.connectify.backend.utility.PostMapper;

@Service
public class PostService {
	
	private final PostRepository postRepository;
	private final AuthenticationService authService;
	private final UserService userService;
	private final PostMapper postMapper;
	
	public PostService(PostRepository postRepository, AuthenticationService authService, UserService userService, PostMapper postMapper) {
		this.postRepository = postRepository;
		this.authService = authService;
		this.userService = userService;
		this.postMapper = postMapper;
	}
	
	// metodo per la creazione di un Post
	public PostResponse createPost(PostCreateRequest postRequest) {
		
		User currentUser = authService.getAuthenticatedUser();
		
		Post newPost = new Post();
		newPost.setContent(postRequest.getContent());
		newPost.setImageUrl(postRequest.getImageUrl());
		newPost.setUser(currentUser);
		
		Post savedPost = postRepository.save(newPost);
		
		return postMapper.toPostResponse(savedPost);
	}

	// restituisce un post con id specifico mappato come PostResponse
	public PostResponse getById(Long id) {
		Post post = postRepository.findById(id).orElseThrow(() -> new PostNotFoundException("Post con ID " + id + " non trovato"));
		return postMapper.toPostResponse(post);
	}
	
	// metodo per ottenere tutti i post in forma di Page<> mappati su modello PostResponse
	public Page<PostResponse> getAllPosts(Pageable pageable) {
        Page<Post> posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);
        return posts.map(postMapper::toPostResponse);
    }
	
	// metodo per ottenere tutti i post dell'utente corrente
	public Page<PostResponse> getAllPostsByCurrentUser(Pageable pageable){
		
		User currentUser = authService.getAuthenticatedUser();
				
		Page<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(currentUser, pageable);
		return posts.map(postMapper::toPostResponse);
	}
	
	// recupera tutti i post di un utente specifico
	public Page<PostResponse> getAllPostsByUsername(String username, Pageable pageable){
		
		User user = userService.getByUsername(username);
		
		Page<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(user, pageable);
		return posts.map(postMapper::toPostResponse);
	}
	
	// metodo per modificare un Post
	public PostResponse update(Long id, PostUpdateRequest updateRequest) {
		Post post = postRepository.findById(id)
				.orElseThrow(() -> new PostNotFoundException("Post con ID " + id + " non trovato"));
		
		if (updateRequest.getContent() != null) {
			post.setContent(updateRequest.getContent());
		}
		if(updateRequest.getImageUrl() != null) {
			post.setImageUrl(updateRequest.getImageUrl());
		}
		
		Post updatedPost = postRepository.save(post);
		return postMapper.toPostResponse(updatedPost);
	}

	// elimina un post con id specifico
	public void deleteById(Long id) {
		if (!postRepository.existsById(id)) {
			throw new PostNotFoundException("Post con ID " + id + " non trovato");
		}
		postRepository.deleteById(id);
	}
	
	
	// metodo per verificare l'appartenenza di un Post all'utente corrente
	public boolean isPostOwner(Long postId) {
		
		User currentUser = authService.getAuthenticatedUser();
		
		return postRepository.existsByIdAndUserId(postId, currentUser.getId());
	}

}
