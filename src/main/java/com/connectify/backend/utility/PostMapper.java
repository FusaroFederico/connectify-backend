package com.connectify.backend.utility;

import org.springframework.stereotype.Component;

import com.connectify.backend.dto.PostResponse;
import com.connectify.backend.entity.Post;

@Component
public class PostMapper {
	
	public PostResponse toPostResponse(Post post) {
		if(post == null) {
			return null;
		}
		
		PostResponse response = new PostResponse();
		response.setId(post.getId());
		response.setAuthorUsername(post.getUser().getUsername());
		response.setContent(post.getContent());
		response.setImageUrl(post.getImageUrl());
		response.setCreatedAt(post.getCreatedAt());
		return response;
	}

}
