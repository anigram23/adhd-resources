package io.github.anigaut.adhdresources.reviewer;

import io.github.anigaut.adhdresources.core.security.AuthUtil;
import io.github.anigaut.adhdresources.core.exception.HttpException;
import io.github.anigaut.adhdresources.core.security.auth.UserDetailsDTO;
import io.github.anigaut.adhdresources.core.security.jwt.JwtUtil;
import io.github.anigaut.adhdresources.core.utils.Constants;
import io.github.anigaut.adhdresources.core.utils.CookieUtil;
import io.github.anigaut.adhdresources.review.ReviewRepository;
import io.github.anigaut.adhdresources.reviewer.dto.ReviewerLoginDTO;
import io.github.anigaut.adhdresources.reviewer.dto.ReviewerPasswordChangeDTO;
import io.github.anigaut.adhdresources.reviewer.dto.ReviewerRegisterDTO;
import io.github.anigaut.adhdresources.reviewer.dto.ReviewerResponseDTO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewerService {
    private final ReviewerRepository reviewerRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewerMapper reviewerMapper;
    private final PasswordEncoder passwordEncoder;
    private final CookieUtil cookieUtil;
    private final JwtUtil jwtUtil;

    @Transactional
    public void register(ReviewerRegisterDTO dto, HttpServletResponse response) {
        if (reviewerRepository.existsByEmail(dto.getEmail())) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "email", "A User With This Email Already Exists. Please Login or Register With a Different Email.");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "confirmPassword", "Passwords do not match");
        }

        Reviewer reviewer = reviewerMapper.toEntity(dto);
        reviewerRepository.save(reviewer);

        String token = jwtUtil.generateToken(reviewer.getEmail(), "REVIEWER");
        cookieUtil.attachJwtCookie(response, token);
    }

    @Transactional
    public void login(ReviewerLoginDTO dto, HttpServletResponse response) {
        Reviewer reviewer = reviewerRepository.findByEmail(dto.getEmail());
        if (reviewer == null) {
            throw new HttpException(HttpStatus.NOT_FOUND, "email", "A User With This Email ID Does Not Exist. Please Use a Different One or Create a New Account.");
        }

        if (!passwordEncoder.matches(dto.getPassword(), reviewer.getPasswordHash())) {
            throw new HttpException(HttpStatus.UNAUTHORIZED, "password", "Invalid Password. Please Try Again.");
        }

        String token = jwtUtil.generateToken(reviewer.getEmail(), "REVIEWER");
        cookieUtil.attachJwtCookie(response, token);
    }

    public void logout(HttpServletResponse response) {
        cookieUtil.clearJwtCookie(response);
    }

    @Transactional
    public String deleteReviewer(UUID id, String userEmail) {
        Reviewer reviewer = reviewerRepository.findById(id)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "Reviewer Not Found"));

        boolean isOwner = reviewer.getEmail().equals(userEmail);
        boolean isAdmin = AuthUtil.isAdmin();
        if (!isOwner && !isAdmin) {
            throw new HttpException(HttpStatus.FORBIDDEN, "Invalid Request");
        }

        reviewRepository.detachFromReviewer(id);
        reviewerRepository.deleteById(id);
        return "Deleted account successfully";
    }

    public String changePassword(ReviewerPasswordChangeDTO dto, String reviewerEmail) {
        Reviewer reviewer = reviewerRepository.findByEmail(dto.getEmail());
        if (reviewer == null) {
            throw new HttpException(HttpStatus.NOT_FOUND, "User Does Not Exist");
        }

        if (!dto.getEmail().equals(reviewerEmail)) {
            throw new HttpException(HttpStatus.FORBIDDEN, "Unauthorized.");
        }

        if (!passwordEncoder.matches(dto.getOldPassword(), reviewer.getPasswordHash())) {
            throw new HttpException(HttpStatus.UNAUTHORIZED, "oldPassword", "Invalid Password");
        }

        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "confirmNewPassword", "New Passwords Do not Match");
        }

        reviewer.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        reviewerRepository.save(reviewer);

        return "Changed Password Successfully";
    }

    public UserDetailsDTO getCurrentReviewer(String email) {
        Reviewer reviewer = reviewerRepository.findByEmail(email);
        if (reviewer == null) {
            throw new HttpException(HttpStatus.NOT_FOUND, "A User With This Email Does Not Exist");
        }

        return reviewerMapper.toUserDetailsDTO(reviewer);
    }

    public PagedModel<ReviewerResponseDTO> getReviewersForAdmin(String id, String email, int page) {
        boolean idBlank = id == null || id.isBlank();
        boolean emailBlank = email == null || email.isBlank();

        if (idBlank && emailBlank) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "Please Provide At Least One Search Criteria.");
        }

        String idQuery = idBlank ? null : id.trim();
        String emailQuery = emailBlank ? null : email.trim();

        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Constants.PAGE_SIZE);
        return new PagedModel<>(
                reviewerRepository.searchForAdmin(idQuery, emailQuery, pageRequest).map(reviewerMapper::toResponseDTO)
        );
    }
}
