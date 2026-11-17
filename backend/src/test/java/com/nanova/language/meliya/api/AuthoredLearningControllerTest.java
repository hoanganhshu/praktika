package com.nanova.language.meliya.api;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthoredLearningControllerTest {
    @Test
    void courseListQueriesOnlyPublishedCourses() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString())).thenReturn(List.of(Map.of("id", "course-1")));
        AuthoredLearningController controller = new AuthoredLearningController(jdbc);

        List<Map<String, Object>> courses = controller.courses();

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(jdbc).queryForList(sql.capture());
        assertTrue(sql.getValue().contains("WHERE is_published=true"));
        assertEquals("course-1", courses.get(0).get("id"));
    }

    @Test
    void lessonQueryRequiresPublishedStatus() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(anyString(), org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(List.of(Map.of("id", "lesson-1")));
        AuthoredLearningController controller = new AuthoredLearningController(jdbc);

        controller.lesson("lesson-1");

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(jdbc, atLeastOnce()).queryForList(sql.capture(), org.mockito.ArgumentMatchers.anyString());
        assertTrue(sql.getAllValues().stream().anyMatch(query -> query.contains("publish_status='PUBLISHED'")));
    }
}
