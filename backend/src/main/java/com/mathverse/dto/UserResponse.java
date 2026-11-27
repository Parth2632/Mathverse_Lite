package com.mathverse.dto;

import com.mathverse.entity.User;
import com.mathverse.model.Badge;
import com.mathverse.model.Rank;

import java.util.ArrayList;
import java.util.List;

/**
 * What we send back about a user (after login and after each round). It has NO password field,
 * so the password never leaves the server. It also includes game progress: XP, rank and badges.
 * Concepts: DTO, encapsulation, constructor, collections.
 */
public class UserResponse {

    private final Long id;
    private final String username;
    private final String role;
    private final Long linkedStudentId;
    private final int xp;
    private final String rank;
    private final int rankMinXp;      // XP where the current rank starts
    private final Integer nextRankXp; // XP needed for the next rank (null = top rank)
    private final List<BadgeInfo> badges = new ArrayList<>();
    private final SettingsDto settings;     // the parent's settings (for a parent: their child's are loaded separately)

    public UserResponse(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.role = user.getRole().name();
        this.linkedStudentId = user.getLinkedStudentId();
        this.xp = user.getXp();
        this.settings = new SettingsDto(user);

        Rank current = Rank.fromXp(xp);
        this.rank = current.getTitle();
        this.rankMinXp = current.getMinXp();
        Rank next = current.next();
        this.nextRankXp = (next == null) ? null : next.getMinXp();

        // Every badge is listed, with a flag that says if this user has unlocked it.
        for (Badge badge : Badge.values()) {
            badges.add(new BadgeInfo(badge.getTitle(), badge.getDescription(), user.getBadges().contains(badge)));
        }
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public Long getLinkedStudentId() { return linkedStudentId; }
    public int getXp() { return xp; }
    public String getRank() { return rank; }
    public int getRankMinXp() { return rankMinXp; }
    public Integer getNextRankXp() { return nextRankXp; }
    public List<BadgeInfo> getBadges() { return badges; }
    public SettingsDto getSettings() { return settings; }
}
