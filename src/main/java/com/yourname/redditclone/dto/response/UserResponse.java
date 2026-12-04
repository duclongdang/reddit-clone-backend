package com.yourname.redditclone.dto.response;

import com.yourname.redditclone.domain.user.User;
import com.yourname.redditclone.domain.user.UserProfile;
import java.util.List;

public record UserResponse(
    Long id,
    String username,
    String email,
    String displayName,
    String avatarUrl,
    List<String> providers) {

  public static UserResponse from(User user, UserProfile profile) {
    return new UserResponse(
        user.getId(),
        user.getUsername(),
        user.getEmail(),
        profile.getDisplayName(),
        profile.getAvatarUrl(),
        List.of());
  }
}
