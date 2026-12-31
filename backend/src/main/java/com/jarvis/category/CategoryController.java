package com.jarvis.category;

import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {
    private final CategoryRepository categories;

    public CategoryController(CategoryRepository categories) {
        this.categories = categories;
    }

    @GetMapping
    public List<Response> list(@AuthenticationPrincipal Jwt jwt) {
        return categories.findAllByUserIdOrderByTypeAscNameAsc(UUID.fromString(
                jwt.getSubject())).stream().map(c -> new Response(c.getId(),
                c.getName(),
                c.getType(),
                c.getIcon(),
                c.getColor(),
                c.isSystem())).toList();
    }

    public record Response(UUID id, String name, String type, String icon, String color, boolean isSystem) {
    }
}
