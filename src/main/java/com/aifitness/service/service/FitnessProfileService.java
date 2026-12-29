package com.aifitness.service.service;

import com.aifitness.service.domain.DietPreference;
import com.aifitness.service.domain.FitnessProfile;
import com.aifitness.service.dto.training.ProfileRequest;
import com.aifitness.service.dto.training.ProfileResponse;
import com.aifitness.service.exception.ResourceNotFoundException;
import com.aifitness.service.repository.FitnessProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FitnessProfileService {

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
        profile = fitnessProfileRepository.save(profile);
        return toResponse(profile);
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
                profile.getDietPreference());
    }
}



