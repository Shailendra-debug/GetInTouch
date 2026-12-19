package getintouch.com.GetInTouch.Service.Question;



import getintouch.com.GetInTouch.DTO.Question.QuestionCreateRequestDto;
import getintouch.com.GetInTouch.DTO.Question.QuestionResponseDto;
import getintouch.com.GetInTouch.DTO.Question.QuestionUpdateRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface QuestionService {

    // =========================================================================
    // CORE CRUD
    // =========================================================================

    QuestionResponseDto create(QuestionCreateRequestDto request);

    List<QuestionResponseDto> createListOfQus(List<QuestionCreateRequestDto> request);



    QuestionResponseDto getById(Long id);

    List<QuestionResponseDto> getAll();

    List<QuestionResponseDto> getAllActiveQuestions();

    List<QuestionResponseDto> getAllInactiveQuestions();

    Page<QuestionResponseDto> getAll(Pageable pageable);

    Page<QuestionResponseDto> getAllActiveQuestions(Pageable pageable);

    Page<QuestionResponseDto> getAllInactiveQuestions(Pageable pageable);

    QuestionResponseDto update(Long id, QuestionUpdateRequestDto request);

    /**
     * Soft deletes the question (sets active = false).
     */
    void delete(Long id);

    // =========================================================================
    // ADVANCED FETCHING
    // =========================================================================

    List<QuestionResponseDto> getByChapterId(Long chapterId);

    List<QuestionResponseDto> getByMultipleChapters(Long chapterIds);

    List<QuestionResponseDto> searchByKeyword(String keyword);

    List<QuestionResponseDto> generateRandomQuiz(Long chapterId, int limit);

    Page<QuestionResponseDto> getByChapterId(Long chapterId, Pageable pageable);

    Page<QuestionResponseDto> getByMultipleChapters(Long chapterIds, Pageable pageable);

    Page<QuestionResponseDto> searchByKeyword(String keyword, Pageable pageable);

    Page<QuestionResponseDto> generateRandomQuiz(Long chapterId, Pageable pageable);

    long countByChapter(Long chapterId);

    // =========================================================================
    // ADMIN / TRASH BIN MANAGEMENT
    // =========================================================================

    List<QuestionResponseDto> getDeactivatedQuestionsByChapter(Long chapterId);

    Page<QuestionResponseDto> getDeactivatedQuestionsByChapter(
            Long chapterId,
            Pageable pageable
    );

    void activate(Long id);

    void deactivate(Long id);

    void hardDelete(Long id);
}