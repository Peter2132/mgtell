package com.example.demo.service;

import com.example.demo.dto.ReviewDto;
import com.example.demo.dto.ReviewUpdateDto;
import com.example.demo.model.Phone;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.repository.PhoneRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final PhoneRepository phoneRepository;

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Review getReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Отзыв не найден"));
    }

    @Transactional
    public Review createReview(ReviewDto reviewDto) {
        User user = userRepository.findById(reviewDto.getUserId())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        Phone phone = phoneRepository.findById(reviewDto.getPhoneId())
                .orElseThrow(() -> new RuntimeException("Телефон не найден"));

        Review review = new Review();
        review.setUser(user);
        review.setPhone(phone);
        review.setRating(reviewDto.getRating());
        review.setComment(reviewDto.getComment());

        return reviewRepository.save(review);
    }

    @Transactional
    public Review updateReview(Long id, ReviewUpdateDto reviewDto) {
        Review review = getReviewById(id);

        // Обновляем только рейтинг и комментарий
        review.setRating(reviewDto.getRating());
        review.setComment(reviewDto.getComment());

        return reviewRepository.save(review);
    }

    @Transactional
    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }

    public List<Review> getReviewsByPhone(Long phoneId) {
        return reviewRepository.findByPhoneId(phoneId);
    }

    public List<Review> getReviewsByUser(Long userId) {
        return reviewRepository.findByUserId(userId);
    }


    public long getTotalReviews() {
        return reviewRepository.count();
    }

    public double getAverageRating() {
        List<Review> reviews = getAllReviews();
        if (reviews.isEmpty()) {
            return 0.0;
        }

        double sum = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        return sum / reviews.size();
    }
}