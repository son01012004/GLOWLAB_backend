package com.glowlab.backend.service;

import com.glowlab.backend.dto.request.QuizSubmitRequest;
import com.glowlab.backend.dto.response.QuizQuestionResponse;
import com.glowlab.backend.dto.response.SkinProfileResponse;
import com.glowlab.backend.entity.*;
import com.glowlab.backend.repository.*;
import jakarta.transaction.Transactional; // Import thư viện Transaction
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkinQuizService {

    private final SkinQuizRepository skinQuizRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final UserQuizResultRepository userQuizResultRepository;
    private final SkinProfileRepository skinProfileRepository;
    private final UserRepository userRepository;

    // 👇 THÊM @Transactional VÀO ĐÂY ĐỂ FIX LỖI LAZY LOADING
    @Transactional
    public List<QuizQuestionResponse> getActiveQuiz() {
        SkinQuiz quiz = skinQuizRepository.findByIsActiveTrue()
                .orElseThrow(() -> new RuntimeException("No active quiz found"));

        // Lúc này Session vẫn mở, Hibernate có thể lấy questions thoải mái
        return quiz.getQuestions().stream().map(q -> {
            QuizQuestionResponse dto = new QuizQuestionResponse();
            dto.setId(q.getId());
            dto.setContent(q.getContent());
            dto.setQuestionType(q.getQuestionType());
            
            List<QuizQuestionResponse.QuizAnswerDTO> answerDTOs = q.getAnswers().stream().map(a -> {
                QuizQuestionResponse.QuizAnswerDTO aDto = new QuizQuestionResponse.QuizAnswerDTO();
                aDto.setId(a.getId());
                aDto.setContent(a.getContent());
                return aDto;
            }).collect(Collectors.toList());
            
            dto.setAnswers(answerDTOs);
            return dto;
        }).collect(Collectors.toList());
    }

    // Hàm này đã có @Transactional rồi thì giữ nguyên
    @Transactional
    public SkinProfileResponse submitQuiz(QuizSubmitRequest request) {
        // A. Lấy User hiện tại
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // B. Xóa kết quả cũ
        userQuizResultRepository.deleteByUserId(user.getId());

        // C. Tính điểm
        Map<String, Integer> scoreMap = new HashMap<>();
        scoreMap.put("Oily", 0);
        scoreMap.put("Dry", 0);
        scoreMap.put("Combination", 0);
        scoreMap.put("Normal", 0);

        List<QuizAnswer> selectedAnswers = quizAnswerRepository.findAllById(request.getAnswerIds());

        for (QuizAnswer ans : selectedAnswers) {
            // Lưu lịch sử
            UserQuizResult result = UserQuizResult.builder()
                    .user(user)
                    .question(ans.getQuestion())
                    .answer(ans)
                    .build();
            userQuizResultRepository.save(result);

            // Cộng điểm
            String tag = ans.getScoreTag();
            if (tag != null && scoreMap.containsKey(tag)) {
                scoreMap.put(tag, scoreMap.get(tag) + 1);
            }
        }

        // D. Xác định Skin Type
        // Fix lỗi nếu scoreMap rỗng hoặc bằng nhau (mặc định Normal)
        String finalSkinType = "Normal";
        if (!selectedAnswers.isEmpty()) {
            finalSkinType = Collections.max(scoreMap.entrySet(), Map.Entry.comparingByValue()).getKey();
        }

        // E. Lưu Profile
        SkinProfile profile = skinProfileRepository.findByUserId(user.getId())
                .orElse(SkinProfile.builder().user(user).build());

        profile.setSkinType(finalSkinType);
        profile.setSensitivity("Low");
        profile.setConcern("None");
        
        skinProfileRepository.save(profile);

        return SkinProfileResponse.builder()
                .id(profile.getId())
                .skinType(profile.getSkinType())
                .sensitivity(profile.getSensitivity())
                .concern(profile.getConcern())
                .build();
    }
    
    // Xem Profile cũng cần Transactional nếu bạn muốn load thêm quan hệ lazy sau này
    @Transactional
    public SkinProfileResponse getMyProfile() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        SkinProfile profile = skinProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Skin profile not found. Please take the quiz first."));

        return SkinProfileResponse.builder()
                .id(profile.getId())
                .skinType(profile.getSkinType())
                .sensitivity(profile.getSensitivity())
                .concern(profile.getConcern())
                .build();
    }
}