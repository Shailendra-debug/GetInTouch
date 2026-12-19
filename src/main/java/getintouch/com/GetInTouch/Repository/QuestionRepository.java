
package getintouch.com.GetInTouch.Repository;

import getintouch.com.GetInTouch.Entity.Question.Difficulty;
import getintouch.com.GetInTouch.Entity.Question.Question;
import getintouch.com.GetInTouch.Entity.Question.QuestionType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    // =========================================================
    // SINGLE ENTITY FETCHES
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    @Query("SELECT q FROM Question q WHERE q.id = :id AND q.chapter.active = true")
    Optional<Question> findByIdWithChapter(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT q FROM Question q
        LEFT JOIN FETCH q.chapter c
        LEFT JOIN FETCH q.options
        LEFT JOIN FETCH q.correct
        WHERE q.id = :id AND c.active = true
        """)
    Optional<Question> findCompleteQuestionById(@Param("id") Long id);


    // =========================================================
    // QUESTIONS BY CHAPTER
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByChapterIdAndChapterActiveTrue(Long chapterId);

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByChapterIdAndChapterActiveTrue(
            Long chapterId,
            Pageable pageable
    );


    // =========================================================
    // RANDOM QUESTIONS
    // =========================================================

    @Query(
            value = """
            SELECT q FROM Question q
            WHERE q.chapter.id = :chapterId
            AND q.active = true
            AND q.chapter.active = true
            ORDER BY FUNCTION('RANDOM')
            """,
            countQuery = """
            SELECT COUNT(q) FROM Question q
            WHERE q.chapter.id = :chapterId
            AND q.active = true
            AND q.chapter.active = true
            """
    )
    Page<Question> findRandomQuestionsByChapter(
            @Param("chapterId") Long chapterId,
            Pageable pageable
    );


    // =========================================================
    // ACTIVE / INACTIVE QUESTIONS
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByActiveTrue();

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByActiveIsFalse();

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByActiveIsFalse(Pageable pageable);


    // =========================================================
    // FILTER BY DIFFICULTY
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByDifficultyAndChapterActiveTrue(
            Difficulty difficulty
    );

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByDifficultyAndChapterActiveTrue(
            Difficulty difficulty,
            Pageable pageable
    );


    // =========================================================
    // FILTER BY QUESTION TYPE
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByTypeAndChapterActiveTrue(
            QuestionType type
    );

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByTypeAndChapterActiveTrue(
            QuestionType type,
            Pageable pageable
    );


    // =========================================================
    // FILTER BY CHAPTER, DIFFICULTY AND TYPE
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByChapterIdAndDifficultyAndTypeAndChapterActiveTrue(
            Long chapterId,
            Difficulty difficulty,
            QuestionType type
    );

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByChapterIdAndDifficultyAndTypeAndChapterActiveTrue(
            Long chapterId,
            Difficulty difficulty,
            QuestionType type,
            Pageable pageable
    );


    // =========================================================
    // MULTIPLE CHAPTER FETCHES
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByChapterIdInAndChapterActiveTrue(
            List<Long> chapterIds
    );

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByChapterIdInAndChapterActiveTrue(
            List<Long> chapterIds,
            Pageable pageable
    );


    // =========================================================
    // MULTIPLE CHAPTERS WITH DIFFICULTY
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByChapterIdInAndDifficultyAndChapterActiveTrue(
            List<Long> chapterIds,
            Difficulty difficulty
    );

    @EntityGraph(attributePaths = {"chapter"})
    Page<Question> findByChapterIdInAndDifficultyAndChapterActiveTrue(
            List<Long> chapterIds,
            Difficulty difficulty,
            Pageable pageable
    );


    // =========================================================
    // SEARCH QUESTIONS WITH PAGINATION
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    @Query(
            value = """
            SELECT q FROM Question q
            WHERE LOWER(q.question) LIKE LOWER(CONCAT('%', :keyword, '%'))
            AND q.chapter.active = true
            """,
            countQuery = """
            SELECT COUNT(q) FROM Question q
            WHERE LOWER(q.question) LIKE LOWER(CONCAT('%', :keyword, '%'))
            AND q.chapter.active = true
            """
    )
    Page<Question> findByQuestionContainingIgnoreCase(
            @Param("keyword") String keyword,
            Pageable pageable
    );


    // =========================================================
    // RANDOM QUESTION IDS (POSTGRESQL)
    // =========================================================

    /*
     * Native query explicitly checks active questions
     * and active chapters.
     */

    @Query(
            value = """
            SELECT q.id
            FROM questions q
            JOIN chapters c ON q.chapter_id = c.id
            WHERE q.chapter_id = :chapterId
            AND q.active = true
            AND c.active = true
            ORDER BY RANDOM()
            LIMIT :limit
            """,
            nativeQuery = true
    )
    List<Long> getRandomQuestionIds(
            @Param("chapterId") Long chapterId,
            @Param("limit") int limit
    );


    // =========================================================
    // COUNT QUERIES
    // =========================================================

    long countByChapterIdAndChapterActiveTrue(Long chapterId);

    long countByDifficultyAndChapterActiveTrue(
            Difficulty difficulty
    );

    long countByTypeAndChapterActiveTrue(
            QuestionType type
    );

    long countByChapterIdAndDifficultyAndChapterActiveTrue(
            Long chapterId,
            Difficulty difficulty
    );


    // =========================================================
    // INACTIVE QUESTIONS - TRASH BIN
    // =========================================================

    @Query(
            value = """
            SELECT * FROM questions
            WHERE chapter_id = :chapterId
            AND active = false
            """,
            nativeQuery = true
    )
    List<Question> findDeactivatedQuestionsByChapterId(
            @Param("chapterId") Long chapterId
    );

    @Query(
            value = "SELECT * FROM questions WHERE active = false",
            nativeQuery = true
    )
    List<Question> findAllDeactivatedQuestions();

    @Query(
            value = """
            SELECT * FROM questions
            WHERE active = false
            """,
            countQuery = """
            SELECT COUNT(*) FROM questions
            WHERE active = false
            """,
            nativeQuery = true
    )
    Page<Question> findAllDeactivatedQuestions(
            Pageable pageable
    );

    @Query(
            value = """
            SELECT * FROM questions
            WHERE chapter_id = :chapterId
            AND active = false
            """,
            countQuery = """
            SELECT COUNT(*) FROM questions
            WHERE chapter_id = :chapterId
            AND active = false
            """,
            nativeQuery = true
    )
    Page<Question> findDeactivatedQuestionsByChapterId(
            @Param("chapterId") Long chapterId,
            Pageable pageable
    );


    // =========================================================
    // ACTIVATE / DELETE QUESTIONS
    // =========================================================

    @Modifying
    @Query(
            value = "UPDATE questions SET active = true WHERE id = :id",
            nativeQuery = true
    )
    void activateById(@Param("id") Long id);

    @Modifying
    @Query(
            value = "DELETE FROM questions WHERE id = :id",
            nativeQuery = true
    )
    void hardDeleteById(@Param("id") Long id);


    // =========================================================
    // CHECK DUPLICATE QUESTIONS
    // =========================================================

    boolean existsByQuestion(String question);

    boolean existsByQuestionAndChapterId(
            String question,
            Long chapterId
    );


    // =========================================================
    // FETCH BY IDS
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    List<Question> findByIdIn(List<Long> ids);


    // =========================================================
    // FETCH ALL WITH CHAPTER
    // =========================================================

    @EntityGraph(attributePaths = {"chapter"})
    @Query("SELECT q FROM Question q")
    List<Question> findAllWithChapter();

    @EntityGraph(attributePaths = {"chapter"})
    @Query(
            value = "SELECT q FROM Question q",
            countQuery = "SELECT COUNT(q) FROM Question q"
    )
    Page<Question> findAllWithChapter(Pageable pageable);

}