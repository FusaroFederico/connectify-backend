package com.connectify.backend.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import com.connectify.backend.dto.MessageResponse;
import com.connectify.backend.dto.PostCreateRequest;
import com.connectify.backend.dto.PostResponse;
import com.connectify.backend.dto.PostUpdateRequest;
import com.connectify.backend.exception.ErrorResponse;
import com.connectify.backend.service.PostService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts")
@PreAuthorize("hasAuthority('USER')") // Richiede il ruolo USER
public class PostController {
	
	private final PostService postService;
	
	public PostController(PostService postService) {
		this.postService = postService;
	}
	
	// CREATE
	@PostMapping("/create")
	public ResponseEntity<PostResponse> create(@Valid @RequestBody PostCreateRequest request){
		PostResponse response = postService.createPost(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	// READ ALL - Feed pubblico (tutti i post)
	@GetMapping("/feed")
	public ResponseEntity<Page<PostResponse>> getAllPosts(Pageable pageable){
		Page<PostResponse> posts = postService.getAllPosts(pageable);
        return ResponseEntity.ok(posts);
	}

	// READ - Post dell'utente corrente
	@GetMapping("/me")
	public ResponseEntity<Page<PostResponse>> getMyPosts(Pageable pageable){
		Page<PostResponse> posts = postService.getAllPostsByCurrentUser(pageable);
        return ResponseEntity.ok(posts);
	}
	
	// READ - singolo post per id
	@GetMapping("/{id}")
	public ResponseEntity<PostResponse> getPostById(@PathVariable("id") Long id){
		PostResponse response = postService.getById(id);
		return ResponseEntity.ok(response);
	}
	
	// READ - tutti post di un utente specifico
	@GetMapping("/user/{username}")
	public ResponseEntity<Page<PostResponse>> getPostsByUsername(@PathVariable String username, Pageable pageable){
		Page<PostResponse> response = postService.getAllPostsByUsername(username, pageable);
		return ResponseEntity.ok(response);
	}
	
	// UPDATE - aggiorna singolo post
	@PutMapping("/update/{id}")
	@PreAuthorize("@postService.isPostOwner(#id)")
	public ResponseEntity<PostResponse> update(@PathVariable("id") Long id, @Valid @RequestBody PostUpdateRequest updateRequest){
		PostResponse response = postService.update(id, updateRequest);
		return ResponseEntity.ok(response);
	}
	
	// DELETE - elimina un post 
	@DeleteMapping("/delete/{id}")
	@PreAuthorize("hasAuthority('ADMIN') or @postService.isPostOwner(#id)")      // l'utente deve essere "ADMIN" o proprietario del Post
	public ResponseEntity<MessageResponse> delete(@PathVariable("id") Long id){
		postService.deleteById(id);
		return ResponseEntity.ok(new MessageResponse("Post con ID " + id + " eliminato correttamente"));
	}
	
	// Gestisce in maniera specifica UsernameNotFoundException bypassando il RestControllerAdvice
	@ExceptionHandler(UsernameNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleUserNotFound(WebRequest request){
		HttpStatus status = HttpStatus.NOT_FOUND;
		
		ErrorResponse errorResponse = new ErrorResponse(
        		status.value(),
        		status.getReasonPhrase(),
        		"Nessun utente trovato con questo username",
        		((ServletWebRequest) request).getRequest().getRequestURI()
        		);
        
        return ResponseEntity.status(status).body(errorResponse);
	}
	
}
