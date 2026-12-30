package io.github.anigaut.adhdresources.staticPage;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StaticPageServiceTest {
    private final StaticPageRepository staticPageRepository = mock(StaticPageRepository.class);
    private final StaticPageService staticPageService = new StaticPageService(staticPageRepository, mock(StaticPageMapper.class));

    private static PageRequest oldestFirst(int page) {
        return PageRequest.of(page, 12, Sort.by("createdAt", "id"));
    }

    @Test
    void publishedPagesExcludeNonBlogPagesAndNegativePageBecomesFirst() {
        when(staticPageRepository.findByActiveTrueAndSlugNotIn(any(), any())).thenReturn(Page.empty());

        staticPageService.findPublishedStaticPages(2);
        staticPageService.findPublishedStaticPages(-1);

        verify(staticPageRepository).findByActiveTrueAndSlugNotIn(List.of("privacy-policy", "about"), oldestFirst(2));
        verify(staticPageRepository).findByActiveTrueAndSlugNotIn(List.of("privacy-policy", "about"), oldestFirst(0));
    }
}
