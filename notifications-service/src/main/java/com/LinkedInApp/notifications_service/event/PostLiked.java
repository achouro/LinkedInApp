package com.LinkedInApp.notifications_service.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostLiked {
    private Long postId;
    private Long ownerId;
    private Long likedByUserId;
}


