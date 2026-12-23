package com.aifitness.service.seed;

import com.aifitness.service.domain.DietPlan;
import com.aifitness.service.repository.DietPlanRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds the three diet plans on startup if they don't already exist.
 * The "beginner-diet" content is ported as-is from the original UI; the
 * "intermediate-diet" and "professional-diet" plans are reasonable
 * placeholders (higher protein/calories) pending real content.
 */
@Component
public class DietPlanSeeder implements CommandLineRunner {

    private final DietPlanRepository dietPlanRepository;

    public DietPlanSeeder(DietPlanRepository dietPlanRepository) {
        this.dietPlanRepository = dietPlanRepository;
    }

    @Override
    public void run(String... args) {
        seedIfMissing("beginner-diet", "Beginner Diet Plan", List.of(
                "Oatmeal with fruits, Boiled eggs, Green tea",
                "Greek yogurt with honey, Handful of nuts",
                "Grilled chicken breast, Quinoa or brown rice, Steamed vegetables",
                "Protein shake, Apple slices",
                "Baked salmon, Sweet potato, Mixed salad"));

        seedIfMissing("intermediate-diet", "Intermediate Diet Plan", List.of(
                "Scrambled eggs (3 whites + 1 whole), Whole grain toast, Avocado, Black coffee",
                "Cottage cheese with berries, Almonds",
                "Grilled turkey or lean beef, Brown rice, Broccoli and bell peppers",
                "Protein shake, Banana, Peanut butter",
                "Grilled chicken thighs, Roasted sweet potato, Spinach salad with olive oil"));

        seedIfMissing("professional-diet", "Professional Diet Plan", List.of(
                "4-egg omelet with vegetables, Steel-cut oats, Green tea",
                "Protein shake, Rice cakes, Almond butter",
                "Grilled steak or salmon, Quinoa, Mixed vegetables, Olive oil dressing",
                "Greek yogurt, Mixed berries, Granola, Chia seeds",
                "Grilled chicken breast, Sweet potato, Asparagus",
                "Casein protein shake or cottage cheese before bed"));
    }

    private void seedIfMissing(String planCode, String title, List<String> meals) {
        if (!dietPlanRepository.existsByPlanCode(planCode)) {
            dietPlanRepository.save(new DietPlan(planCode, title, meals));
        }
    }
}

