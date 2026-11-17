package com.nanova.language.meliya.repository;

import com.nanova.language.meliya.entity.MediaJobEntity;
import com.nanova.language.meliya.entity.MediaJobStatus;
import com.nanova.language.meliya.entity.MediaJobType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface MediaJobRepository extends JpaRepository<MediaJobEntity, UUID> {
    List<MediaJobEntity> findTop20ByJobTypeAndStatusOrderByCreatedAtAsc(MediaJobType jobType, MediaJobStatus status);
}
