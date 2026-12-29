package com.aifitness.service.service;

import com.aifitness.service.domain.AvoidArea;
import com.aifitness.service.domain.DietPreference;
import com.aifitness.service.domain.ExperienceLevel;
import com.aifitness.service.domain.FitnessProfile;
import com.aifitness.service.domain.TrainingPlace;
import com.aifitness.service.dto.training.ProfileRequest;
import com.aifitness.service.dto.training.ProfileResponse;
import com.aifitness.service.exception.BadRequestException;
import com.aifitness.service.exception.ResourceNotFoundException;
import com.aifitness.service.repository.FitnessProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class FitnessProfileService {

    private static final int DEFAULT_SESSION_MINUTES = 45;

    private final FitnessProfileRepository fitnessProfileRepository;

    public FitnessProfileService(FitnessProfileRepository fitnessProfileRepository) {
        this.fitnessProfileRepository = fitnessProfileRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(Long userId) {
        FitnessProfile profile = fitnessProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No fitness profile found."));
        return toResponse(profile);
    }

    public ProfileResponse upsert(Long userId, ProfileRequest request) {
        FitnessProfile profile = fitnessProfileRepository.findById(userId).orElseGet(FitnessProfile::new);
        profile.setUserId(userId);
        profile.setHeightCm(request.heightCm());
        profile.setWeightKg(request.weightKg());
        profile.setAge(request.age());
        profile.setSex(request.sex());
        profile.setActivity(request.activity());
        profile.setGoal(request.goal());
        profile.setWeeklyWorkoutGoal(request.weeklyWorkoutGoal());
        profile.setDietPreference(request.dietPreference() == null ? DietPreference.VEG : request.dietPreference());
        profile.setExperienceLevel(request.experienceLevel() == null ? ExperienceLevel.BEGINNER : request.experienceLevel());
        profile.setTrainingPlace(request.trainingPlace() == null ? TrainingPlace.GYM : request.trainingPlace());
        profile.setSessionMinutes(request.sessionMinutes() == null ? DEFAULT_SESSION_MINUTES : request.sessionMinutes());
        profile.setAvoidAreas(validatedAvoidAreas(request.avoidAreas()));
        profile = fitnessProfileRepository.save(profile);
        return toResponse(profile);
    }

    private static List<AvoidArea> validatedAvoidAreas(List<AvoidArea> avoidAreas) {
        if (avoidAreas == null || avoidAreas.isEmpty()) {
            return new ArrayList<>();
        }
        Set<AvoidArea> seen = new HashSet<>();
        for (AvoidArea area : avoidAreas) {
            if (!seen.add(area)) {
                throw new BadRequestException("avoidAreas must not contain duplicate values.");
            }
        }
        return new ArrayList<>(avoidAreas);
    }

    private static ProfileResponse toResponse(FitnessProfile profile) {
        return new ProfileResponse(
                profile.getHeightCm(),
                profile.getWeightKg(),
                profile.getAge(),
                profile.getSex(),
                profile.getActivity(),
                profile.getGoal(),
                profile.getWeeklyWorkoutGoal(),
                profile.getDietPreference(),
                profile.getExperienceLevel(),
                profile.getTrainingPlace(),
                profile.getSessionMinutes(),
                profile.getAvoidAreas());
    }
}





