package com.eventify.follow;

import com.eventify.event.Artist;
import com.eventify.event.Category;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.regex.Pattern;

@Controller
public class FollowController {

    private static final Pattern UNSAFE_ESCAPE = Pattern.compile("%(2f|5c|0[0-9a-f]|1[0-9a-f]|7f)", Pattern.CASE_INSENSITIVE);

    private final FollowService followService;
    private final WaitlistService waitlistService;

    public FollowController(FollowService followService, WaitlistService waitlistService) {
        this.followService = followService;
        this.waitlistService = waitlistService;
    }

    @GetMapping("/artists/{id}/follow")
    public String followAfterLogin(@PathVariable Long id) {
        return "redirect:/artists/" + id;
    }

    @PostMapping("/follow/artists/{id}")
    public String followArtist(@PathVariable Long id, @RequestParam(required = false) String back,
                               Authentication authentication, RedirectAttributes redirectAttributes) {
        Artist artist = followService.followArtist(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("info",
                artist.getName() + " takip ediliyor. Yeni bir etkinliği açılınca bildirim alacaksın.");
        return redirectTo(back, "/artists/" + id);
    }

    @PostMapping("/follow/artists/{id}/remove")
    public String unfollowArtist(@PathVariable Long id, @RequestParam(required = false) String back,
                                 Authentication authentication, RedirectAttributes redirectAttributes) {
        followService.unfollowArtist(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("info", "Sanatçıyı takip etmeyi bıraktın.");
        return redirectTo(back, "/artists/" + id);
    }

    @PostMapping("/follow/categories/{id}")
    public String followCategory(@PathVariable Long id, @RequestParam(required = false) String back,
                                 Authentication authentication, RedirectAttributes redirectAttributes) {
        Category category = followService.followCategory(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("info",
                category.getName() + " kategorisi takip ediliyor. Yeni etkinlik açılınca bildirim alacaksın.");
        return redirectTo(back, "/following");
    }

    @PostMapping("/follow/categories/{id}/remove")
    public String unfollowCategory(@PathVariable Long id, @RequestParam(required = false) String back,
                                   Authentication authentication, RedirectAttributes redirectAttributes) {
        followService.unfollowCategory(authentication.getName(), id);
        redirectAttributes.addFlashAttribute("info", "Kategoriyi takip etmeyi bıraktın.");
        return redirectTo(back, "/following");
    }

    @PostMapping("/favorites/{eventId}")
    public String toggleFavorite(@PathVariable Long eventId, @RequestParam(required = false) String back,
                                 Authentication authentication, RedirectAttributes redirectAttributes) {
        boolean added = followService.toggleFavorite(authentication.getName(), eventId);
        redirectAttributes.addFlashAttribute("info", added ? "Etkinlik favorilerine eklendi." : "Etkinlik favorilerinden çıkarıldı.");
        return redirectTo(back, "/events/" + eventId);
    }

    @PostMapping("/follow/waitlist/{eventId}")
    public String joinWaitlist(@PathVariable Long eventId, @RequestParam(required = false) String back,
                               Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            waitlistService.join(eventId, authentication.getName());
            redirectAttributes.addFlashAttribute("info", "Bekleme listesine eklendin. Koltuk açılınca bildirim alacaksın.");
        } catch (WaitlistException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return redirectTo(back, "/events/" + eventId);
    }

    @PostMapping("/follow/waitlist/{eventId}/remove")
    public String leaveWaitlist(@PathVariable Long eventId, @RequestParam(required = false) String back,
                                Authentication authentication) {
        waitlistService.leave(eventId, authentication.getName());
        return redirectTo(back, "/events/" + eventId);
    }

    @GetMapping("/following")
    public String following(Authentication authentication, Model model) {
        model.addAttribute("artists", followService.followedArtists(authentication.getName()));
        model.addAttribute("categories", followService.followedCategories(authentication.getName()));
        model.addAttribute("waitlist", waitlistService.mine(authentication.getName()));
        return "follow/following";
    }

    @GetMapping("/favorites")
    public String favorites(Authentication authentication, Model model) {
        model.addAttribute("events", followService.favorites(authentication.getName()));
        return "follow/favorites";
    }

    @GetMapping("/for-you")
    public String forYou(Authentication authentication, Model model) {
        model.addAttribute("events", followService.feed(authentication.getName()));
        return "follow/for-you";
    }

    private static String redirectTo(String back, String fallback) {
        boolean safe = back != null && back.startsWith("/") && !back.startsWith("//")
                && back.chars().noneMatch(c -> c <= ' ' || c == '\\' || c == 127)
                && !UNSAFE_ESCAPE.matcher(back).find();
        return "redirect:" + (safe ? back : fallback);
    }
}
