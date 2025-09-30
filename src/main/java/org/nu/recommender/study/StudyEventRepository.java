package org.nu.recommender.study;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface StudyEventRepository extends JpaRepository<StudyEvent, Long>, JpaSpecificationExecutor<StudyEvent> {

    @Query(value = """
            SELECT * 
            FROM study_events
            WHERE task_id = ?1
            """,
            nativeQuery = true)
    Set<StudyEvent> findByTaskId(String taskId);

    //    StudyEvent findTopByTaskIdOrderByUpdatedAtDesc(String taskId);
    @Query("SELECT e FROM StudyEvent e WHERE e.taskId = :taskId ORDER BY e.id DESC")
    StudyEvent findTopByTaskIdOrderByIdDesc(@Param("taskId") String taskId);

    @Query("SELECT e FROM StudyEvent e WHERE e.taskId = :taskId ORDER BY e.id DESC")
    List<StudyEvent> findByTaskIdOrderByIdDesc(@Param("taskId") String taskId);

}
