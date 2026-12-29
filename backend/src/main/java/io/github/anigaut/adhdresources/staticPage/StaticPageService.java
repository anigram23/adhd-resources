package io.github.anigaut.adhdresources.staticPage;

import io.github.anigaut.adhdresources.core.exception.HttpException;
import io.github.anigaut.adhdresources.core.utils.Constants;
import io.github.anigaut.adhdresources.staticPage.dto.StaticPageRequestDTO;
import io.github.anigaut.adhdresources.staticPage.dto.StaticPageResponseDTO;
import io.github.anigaut.adhdresources.staticPage.dto.StaticPageSummaryDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class StaticPageService {
    private static final String PRIVACY_POLICY_SLUG = "privacy-policy";

    private final StaticPageRepository staticPageRepository;
    private final StaticPageMapper staticPageMapper;

    @Autowired
    public StaticPageService(StaticPageRepository staticPageRepository, StaticPageMapper staticPageMapper) {
        this.staticPageRepository = staticPageRepository;
        this.staticPageMapper = staticPageMapper;
    }

    @Transactional
    public StaticPageResponseDTO createStaticPage(StaticPageRequestDTO staticPageRequestDTO) {
        if (staticPageRepository.existsBySlug(staticPageRequestDTO.getSlug())) {
            throw new HttpException(
                    HttpStatus.BAD_REQUEST,
                    "slug",
                    "A page with this slug already exists, please enter a different one"
            );
        }

        StaticPage staticPage = staticPageMapper.toEntity(staticPageRequestDTO);
        StaticPage savedStaticPage = staticPageRepository.save(staticPage);
        return staticPageMapper.toDto(savedStaticPage);
    }

    public StaticPageResponseDTO findStaticPageBySlug(String slug) {
        StaticPage staticPage = staticPageRepository.findWithSectionsBySlug(slug)
                .orElseThrow(
                        () -> new HttpException(
                                HttpStatus.NOT_FOUND,
                                "The Page You Are Looking For Does Not Exist. Please Try Again."
                        )
                );

        return staticPageMapper.toDto(staticPage);
    }

    public List<StaticPageSummaryDTO> findAllStaticPages() {
        return staticPageMapper.toSummaryDtoList(staticPageRepository.findAllByOrderByCreatedAtAsc());
    }

    // Every active page is a blog post, except the privacy policy.
    public PagedModel<StaticPageSummaryDTO> findPublishedStaticPages(int page) {
        Sort oldestFirst = Sort.by("createdAt", "id");
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Constants.PAGE_SIZE, oldestFirst);
        return new PagedModel<>(
                staticPageRepository.findByActiveTrueAndSlugNot(PRIVACY_POLICY_SLUG, pageRequest)
                        .map(staticPageMapper::toSummaryDto));
    }

    @Transactional
    public StaticPageResponseDTO updateStaticPage(UUID id,  StaticPageRequestDTO staticPageRequestDTO) {
        StaticPage staticPage = staticPageRepository.findById(id)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "A page with this ID doesn't exist."));

        if (!staticPage.getSlug().equals(staticPageRequestDTO.getSlug()) && staticPageRepository.existsBySlug(staticPageRequestDTO.getSlug())) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "slug", "A page with this slug already exists, please enter a different one");
        }
        staticPageMapper.updateEntity(staticPageRequestDTO, staticPage);
        return staticPageMapper.toDto(staticPage);
    }

    @Transactional
    public String deleteStaticPage(UUID id) {
        StaticPage staticPage = staticPageRepository.findById(id)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "A page with this ID doesn't exist."));

        staticPageRepository.delete(staticPage);
        return ("Deleted page successfully.");
    }

}
