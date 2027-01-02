package com.fitai.fitai.service;

import com.fitai.fitai.dto.OnboardingRequest;
import com.fitai.fitai.model.FitnessProfile;
import com.fitai.fitai.model.User;
import com.fitai.fitai.repository.FitnessProfileRepository;
import com.fitai.fitai.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OnboardingService {
    private final FitnessProfileRepository fitnessProfileRepository;
    private final UserRepository userRepository;
    public boolean isOnboardingCompleted(String username){
        return fitnessProfileRepository.findByUserUsername(username).map(
                p->p.getGender()!=null &&
                        p.getAge()!=null &&
                        p.getHeightCm()!=null &&
                        p.getWeightKg()!=null &&
                        p.getFitnessGoal()!=null &&
                        p.getActivityLevel()!=null &&
                        p.getExperienceLevel() != null &&
                        !p.getExperienceLevel().isBlank() &&
                        p.getTrainingDays()!=null
        ).orElse(false);
    }
    @Transactional
    public void saveOnboarding(String username, OnboardingRequest request){
        User user=userRepository.findByUsername(username)
                .orElseThrow(()-> new IllegalArgumentException("User not found: "+ username));
        FitnessProfile profile=fitnessProfileRepository.findByUserId(user.getId())
                .orElseGet(FitnessProfile::new);
        profile.setUser(user);
        profile.setGender(request.gender());
        profile.setAge(request.age());
        profile.setHeightCm(request.heightCm());
        profile.setWeightKg(request.weightKg());
        profile.setFitnessGoal(request.fitnessGoal());
        profile.setActivityLevel(request.activityLevel());
        profile.setExperienceLevel(request.experienceLevel());
        profile.setTrainingDays(request.trainingDays());
        fitnessProfileRepository.save(profile);
    }

}
