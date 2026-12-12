package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface AnnouncementRepository extends MongoRepository<Announcement, String> {
    List<Announcement> findByScopeOrderByCreatedAtDesc(AnnouncementScope s);
    List<Announcement> findByScopeAndScopeIdInOrderByCreatedAtDesc(AnnouncementScope s, Collection<String> ids);
}
